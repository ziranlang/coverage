"""Measure assigned Rust programs on rustc, generated host C and ZX."""
import argparse
from contextlib import ExitStack
from hashlib import sha256
import os
import shutil
from collections import Counter
from concurrent.futures import ThreadPoolExecutor
from datetime import datetime, timezone
import json
from pathlib import Path
import runpy
from numbers_probes import probes
from library_probes import library_probes
from public_paths import probes as path_probes
from collections_probes import probes as collection_probes
import subprocess
import sys
import tempfile

HERE = Path(__file__).resolve().parent
SDK = HERE.parents[2]
sys.path.insert(0, str(SDK / 'scripts'))
import coverage_validation as validation
from site_coverage import capture

frontend = runpy.run_path(str(SDK / 'src/compiler/frontends/rust/tests/programs.py'))
run = frontend['run']
RUSTC = frontend['RUSTC']
ROOT = frontend['ROOT']

# Assign only constructs whose behavior contributes to the observable result.
GRAMMAR = {
    '02-arithmetic': 'Crate Function BlockExpression LetStatement ArithmeticOrLogicalExpression '
                     'LiteralExpression INTEGER_LITERAL DEC_LITERAL UnsafeBlockExpression CallExpression '
                     'CallParams ExternBlock ExternalItem Abi ExpressionStatement',
    '03-loop': 'FunctionParameters FunctionParam FunctionParamPattern FunctionReturnType '
               'LoopExpression PredicateLoopExpression Conditions ComparisonExpression '
               'CompoundAssignmentExpression IdentifierPattern Statements',
    '04-const': 'ConstantItem FunctionQualifiers GroupedExpression TypeCastExpression SUFFIX',
    '05-generic': 'GenericParams GenericParam TypeParam Struct StructStruct StructFields StructField '
                  'StructExpression StructExprFields StructExprField FieldExpression GenericArgs',
    '08-exit': 'NeverType',
    '22-match': 'Enumeration EnumVariants EnumVariant EnumVariantTuple EnumVariantDiscriminant '
                'MatchExpression MatchArms MatchArm MatchArmGuard RangeInclusivePattern '
                'TupleStructPattern WildcardPattern PathExpression',
    '23-slices': 'ReferenceType SliceType IndexExpression BorrowExpression ArrayExpression ArrayElements',
    '28-layout-core': 'TupleStruct TupleFields TupleField LifetimeParam Lifetime OuterAttribute Attr',
    '30-float': 'IfExpression NegationExpression FLOAT_LITERAL',
    '31-bits-core': 'MethodCallExpression',
}
LIBRARY = {
    '28-layout-core': 'mem::size_of mem::align_of',
    '31-bits-core': 'u128::count_ones u128::leading_zeros u128::trailing_zeros',
    '32-memory-core': 'ptr::read ptr::write',
    '47-arithmetic-core': 'mem::swap ptr::read_volatile ptr::write_volatile u8::saturating_add '
                          'i8::saturating_sub i8::saturating_add u128::saturating_sub',
    '48-float-core': 'f64::abs f32::copysign',
}


def programs():
    for stem in sorted(GRAMMAR.keys() | LIBRARY.keys()):
        ids = ['grammar/' + name for name in GRAMMAR.get(stem, '').split()]
        ids += ['api/core::' + name for name in LIBRARY.get(stem, '').split()]
        yield frontend['PROGRAMS'] / (stem + '.rs'), ids, None
    for name, keys, body in (*probes(), *library_probes(), *path_probes(), *collection_probes()):
        yield Path(name), keys, body


def compare(source, folder, tools=None):
    tools = tools or {key: SDK / path for key, path in validation.RUST_TOOLS.items()}
    flags = ['--edition', '2021']
    args = []
    env = None
    if source.stem.endswith('-std'):
        flags = ['--edition', '2024']
        args, env = frontend['standard_library'](libc=True)
    elif source.stem.endswith('-core'):
        flags = ['--edition', '2024']
        args = ['--extern', 'core=build/library/core/src/lib.rs', *frontend['target_cfg']()]
    reference, generated, host = [folder / name for name in ('reference', 'out.c', 'host')]
    run(RUSTC, source, '--crate-name', 'probe', *flags, '-o', reference)
    expected = run(reference, program=True)
    if not expected[1]:
        raise ValueError(f'{source.name}: missing reference output')
    stages = {'rustc': 'pass'}
    errors = []
    try:
        run(tools['compiler'], source, *flags, *args, '-o', generated, timeout=90, env=env)
        stages['compile'] = 'pass'
    except (RuntimeError, subprocess.TimeoutExpired) as error:
        stages['compile'] = 'fail'
        errors.append(str(error))
    if stages['compile'] == 'pass':
        for target in ('host', 'zx'):
            try:
                if target == 'host':
                    run('cc', '-std=c99', generated, '-lm', '-o', host)
                    actual = run(host, program=True)
                else:
                    image = folder / 'program.zx'
                    sdk_env = dict(os.environ, ZIRAN_ROOT=str(SDK))
                    run(tools['zx'], 'build', generated, '-o', image, cwd=SDK, env=sdk_env)
                    actual = run(tools['runner'], image, cwd=SDK, env=sdk_env, program=True)
                if actual != expected:
                    raise RuntimeError(f'{target} returned {actual!r}')
                stages[target] = 'pass'
            except (RuntimeError, subprocess.TimeoutExpired) as error:
                stages[target] = 'fail'
                errors.append(str(error))
    print(source.name, stages, *errors, flush=True)
    return dict(status='fail' if errors else 'pass', expected=repr(expected), backends=stages,
                detail='\n'.join(errors).replace(str(folder), '<scratch>'))


def digest(path):
    result = sha256()
    with path.open('rb') as stream:
        for block in iter(lambda: stream.read(1024 * 1024), b''):
            result.update(block)
    return result.hexdigest()


def artifacts(tools):
    library = sha256()
    root = frontend['LIBRARY']
    for path in sorted(root.rglob('*.rs')):
        library.update(str(path.relative_to(root)).encode() + b'\0' + digest(path).encode())
    return dict(reference=digest(RUSTC), host=digest(Path(shutil.which('cc'))), library=library.hexdigest(),
                **{key: digest(path) for key, path in tools.items()})


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument('--output', type=Path, required=True)
    parser.add_argument('--jobs', type=int, default=1)
    args = parser.parse_args()
    if run(RUSTC, '--version').split()[1] != b'1.95.0':
        raise ValueError('Rust 1.95.0 required')
    inventory = validation.score_inventory('rust')
    known = {f['id'] for f in inventory['features']}
    missing = {key for _, keys, _ in programs() for key in keys} - known
    if missing:
        raise ValueError(missing)
    baseline = capture('rust')

    def measure(assignment):
        source, keys, body = assignment
        with tempfile.TemporaryDirectory() as tmp:
            if body:
                source = Path(tmp) / source
                source.write_text(body)
            outcome = compare(source, Path(tmp), tools)
        return [dict(id=source.name + '/' + key, feature=key, **outcome) for key in keys]

    # Retain the measured executable inodes even when a concurrent build renames
    # a new binary over the same path. Do not mix results across compiler builds.
    with ExitStack() as stack:
        tools = {}
        inputs = {row['path']: row['sha256'] for row in baseline['inputs']}
        for key, path in validation.RUST_TOOLS.items():
            stream = stack.enter_context((SDK / path).open('rb'))
            tools[key] = Path(f'/proc/{os.getpid()}/fd/{stream.fileno()}')
        before = artifacts(tools)
        if any(before[key] != inputs[path] for key, path in validation.RUST_TOOLS.items()):
            raise ValueError('Rust build changed while opening tools')
        with ThreadPoolExecutor(max_workers=args.jobs) as pool:
            rows = [row for group in pool.map(measure, programs()) for row in group]
        if before != artifacts(tools):
            raise ValueError('Rust library or executable changed during measurement')
    capture_bytes = json.dumps(baseline, separators=(',', ':'), ensure_ascii=False).encode()
    measurement = dict(capture=baseline, capture_sha256=sha256(capture_bytes).hexdigest(),
                       artifacts=before, validated_before_and_after_freeze=True,
                       artifacts_stable=True, imports_stable=True)
    counts = Counter(r['status'] for r in rows)
    summary = dict(cases=len(rows), passed=counts['pass'], failed=counts['fail'], unresolved=0,
                   case_pass_percent=round(100 * counts['pass'] / len(rows), 2))
    suite = dict(name='rust', inventory_version='1.95.0', sources=inventory['sources'],
                 results=rows, features=[], summary=summary, measurement=measurement)
    validation.expand_inventory(suite)
    validation.validate_scores(suite)
    report = dict(format=1, commit=baseline['commit'], generated_at=datetime.now(timezone.utc).isoformat(), suites=[suite])
    args.output.write_text(json.dumps(report) + '\n')
    args.output.with_suffix('.inputs.json').write_text(json.dumps(baseline) + '\n')
    print(summary)


if __name__ == '__main__':
    main()
