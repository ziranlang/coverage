"""Generate the Rust coverage inventory from one checksum-pinned docs release.

Run python3 refresh.py [--check] [--archive PATH] with Python 3.11+ and
lxml (verified with 5.4.0). Scope is the documented stable paths reachable
from each crate in this distribution, including target-specific entries,
deprecated items and named or wildcard reexports. Trait implementation and
deref copies belong to the declaring type or trait. Keywords are language
syntax. Hidden items and paths absent from this rustdoc build are out of scope.
"""

import argparse
from collections import Counter
from functools import cache
import hashlib
import json
from pathlib import Path
import posixpath
import shutil
import tarfile
from tempfile import TemporaryDirectory
from urllib.request import urlopen

from lxml import html

import grammar
from members import members

VERSION = '1.95.0'
PACKAGE = f'rust-docs-{VERSION}-x86_64-unknown-linux-gnu'
URL = f'https://static.rust-lang.org/dist/2026-04-16/{PACKAGE}.tar.xz'
SHA256 = '0f472fe2a1f8195610dd587ac7ce507d33a4b64eaed06e7b92d3bd12ba13745f'
CRATES = ('core', 'alloc', 'std')
TYPES = {'struct', 'enum', 'union', 'trait', 'primitive', 'type'}
OUTPUT = Path(__file__).with_name('inventory.json')


def unpack(archive, root):
    with archive.open('rb') as stream:
        if hashlib.file_digest(stream, 'sha256').hexdigest() != SHA256:
            raise ValueError('Rust documentation archive checksum mismatch')
    prefix = f'{PACKAGE}/rust-docs/share/doc/rust/html/'
    with tarfile.open(archive, 'r|xz') as docs:
        for entry in docs:
            if not entry.isfile() or not entry.name.startswith(prefix):
                continue
            path = Path(entry.name.removeprefix(prefix))
            alias_data = path.parts[0] == 'type.impl' and path.suffix == '.js'
            if not alias_data and path != Path('reference/grammar.html') and not (
                path.parts[0] in CRATES and path.suffix == '.html'
                and (path.name == 'index.html' or path.name.split('.')[0] in TYPES)
            ):
                continue
            target = root / path
            target.parent.mkdir(parents=True, exist_ok=True)
            with docs.extractfile(entry) as src, target.open('wb') as dst:
                shutil.copyfileobj(src, dst)


def library(root):
    paths = {}

    @cache
    def alias_impls(script):
        # Rustdoc loads applicable inherent impls for aliases separately.
        # Read the embedded JSON, without executing JavaScript.
        text = (root / script).read_text(encoding='utf-8')
        data, _ = json.JSONDecoder().raw_decode(text.split('Object.fromEntries(', 1)[1])
        return [(fragment, aliases) for _, entries in data
                for fragment, trait, *aliases in entries if not trait]

    @cache
    def associated(page):
        text = (root / page).read_text(encoding='utf-8')
        if posixpath.basename(page).startswith('type.'):
            for script in html.fromstring(text).xpath('//script[@data-self-path]'):
                src = posixpath.normpath(posixpath.join(posixpath.dirname(page), script.attrib['src']))
                fragments = [body for body, aliases in alias_impls(src)
                             if script.attrib['data-self-path'] in aliases]
                offset = text.index('<script src="' + script.attrib['src'] + '"')
                text = (text[:offset] + '<div id="implementations-list">'
                        + ''.join(fragments) + '</div>' + text[offset:])
        return tuple(members(text))

    def visit(prefix, page):
        document = html.fromstring((root / page).read_text(encoding='utf-8'))
        rows = document.xpath('//main//dl[starts-with(@class,"item-table")]/dt')
        if not rows and not document.xpath('//main'):
            raise ValueError(f'Missing module table in {page}')
        for row in rows:
            if row.xpath('.//span[contains(@class,"unstable")]'):
                continue
            link, = row.xpath('.//a')
            kind = link.get('class')
            if kind == 'keyword':
                continue
            target = posixpath.normpath(posixpath.join(posixpath.dirname(page), link.attrib['href']))
            if row.text_content().endswith('::*;'):
                visit(prefix, target)
                continue
            name = link.text_content()
            path = f'{prefix}::{name}'
            # Different namespaces can share a spelling. Traverse both, retaining
            # one row per path even when several preludes export the same item.
            paths.setdefault(path, target)
            if kind == 'mod':
                visit(path, target)
            elif kind in TYPES and '#' not in target:
                for member, anchor in associated(target):
                    paths.setdefault(f'{path}::{member}', f'{target}#{anchor}')

    for crate in CRATES:
        visit(crate, f'{crate}/index.html')
    return [dict(id=f'api/{path}', name=path, category=path.split('::')[0],
                 url=f'https://doc.rust-lang.org/{VERSION}/{paths[path]}')
            for path in sorted(paths)]


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--archive', type=Path, help='Use a previously downloaded release archive')
    parser.add_argument('--check', action='store_true', help='Compare with the committed inventory')
    args = parser.parse_args()
    with TemporaryDirectory() as tmp:
        root = Path(tmp)
        archive = args.archive
        if archive is None:
            archive = root / 'docs.tar.xz'
            with urlopen(URL, timeout=90) as src, archive.open('wb') as dst:
                shutil.copyfileobj(src, dst)
        unpack(archive, root)
        features = grammar.features(root) + library(root)
    counts = Counter(f['category'] for f in features)
    if counts != dict(grammar=343, core=24302, alloc=861, std=27346):
        raise ValueError(f'Unexpected inventory for Rust {VERSION}: {counts}')
    source = dict(name='Rust Reference and core, alloc, std rustdoc', version=VERSION,
                  url=URL, sha256=SHA256, license='MIT OR Apache-2.0 (identifiers and links)')
    inventory = {'$schema': '../inventory.schema.json', 'suite': 'rust', 'sources': [source],
                 'features': features, 'excluded': []}
    data = (json.dumps(inventory, indent=2) + '\n').encode()
    if args.check:
        if OUTPUT.read_bytes() != data:
            raise SystemExit('Rust inventory is out of date')
    else:
        OUTPUT.write_bytes(data)
    print(len(features), 'features', dict(counts))


if __name__ == '__main__':
    main()
