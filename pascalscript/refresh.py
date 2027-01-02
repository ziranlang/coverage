"""Extract the complete token vocabulary and built-in library across conditional builds."""
import hashlib
import json
import re
from pathlib import Path
import urllib.request

REVISION = '20c4c18f8b73f9b27cd912751ee3e01070158101'
FILE = f'{REVISION}/Source/uPSUtils.pas'
URL = 'https://github.com/remobjects/pascalscript/blob/' + FILE
with urllib.request.urlopen('https://raw.githubusercontent.com/remobjects/pascalscript/' + FILE,
                            timeout=30) as response:
    data = response.read()
digest = hashlib.sha256(data).hexdigest()
if digest != 'f334450e2336302d514ec78bae5498fc9a7f17c7c664d13edf81660d38a9ee92':
    raise ValueError('Unexpected Pascal Script token source')
lines = data.decode('latin1').splitlines()
start = lines.index('  TPSPasToken = (') + 1
features = []
for index in range(start, lines.index('    );', start)):
    token = lines[index].split('//')[0].strip().rstrip(',')
    if not token or token == 'CSTI_EOF':
        continue
    prefix, name = token.split('_')
    category = {'CSTII': 'Keywords', 'CSTIINT': 'Trivia', 'CSTI': 'Symbols'}[prefix]
    if name in ('Identifier', 'Integer', 'Real', 'String', 'Char', 'HexInt'):
        category = 'Identifiers and literals'
    features.append(dict(id=name.lower(), name=name, category=category, url=f'{URL}#L{index + 1}'))
if not features or len(set(item['id'] for item in features)) != len(features):
    raise ValueError('Invalid token inventory')
source = dict(name='RemObjects Pascal Script TPSPasToken', version=REVISION, url=URL,
              sha256=digest, license='RemObjects Pascal Script, token identifiers only')
sources = [source]


def unit(name, expected):
    path = f'{REVISION}/Source/{name}.pas'
    url = 'https://github.com/remobjects/pascalscript/blob/' + path
    with urllib.request.urlopen('https://raw.githubusercontent.com/remobjects/pascalscript/' + path,
                                timeout=30) as response:
        raw = response.read()
    if hashlib.sha256(raw).hexdigest() != expected:
        raise ValueError(f'Unexpected {name} source')
    sources.append(dict(source, name=name, url=url, sha256=expected,
                        license='RemObjects Pascal Script, registration names only'))
    return raw.decode('latin1').splitlines(), url


compiler, declaration = unit('uPSCompiler', '9f5e753c5941806b19969c78dcd8fffd1966f4d002b173337d7e95bd3af9df9e')
runtime, registration = unit('uPSRuntime', '96434bdccd83a6035d7c55b4383c28cee3ee9ae4091f6e7eb7f80f871c834cf0')
api = {}


def body(lines, method):
    start = lines.index(f'procedure {method};') + 1
    for index in range(start, lines.index('end;', start)):
        yield index + 1, lines[index].split('//')[0]


def add(kind, name, line):
    key = 'stdlib-' + name.lower()
    api.setdefault(key, dict(id=key, name=name, category=kind, url=f'{declaration}#L{line}'))


for method in ('DefineStandardTypes', 'DefineStandardProcedures'):
    for number, line in body(compiler, 'TPSPascalCompiler.' + method):
        if match := re.search(r"Add(?:Delphi)?Function\('(function|procedure) (\w+)", line, re.I):
            if match[2] != '_T':  # internal notification variant dispatch
                add(match[1].title() + 's', match[2], number)
        if re.search(r'AddType(?:S|CopyN)?\(', line, re.I):
            for name in re.findall(r"'(\w+)'", line.split(',')[0]):
                if name != '___Pointer':
                    add('Types', name, number)
        if 'AddInterface(' in line:
            add('Types', re.findall(r"'(\w+)'", line)[-1], number)
        if match := re.search(r"AddConstantN\('(\w+)'", line):
            add('Constants', match[1], number)
        if 'False, True' in line or re.search(r"'\(?(?:Er|er)\w+,", line):
            for name in re.findall(r'\b(?:False|True|[Ee]r\w+)\b', line):
                add('Constants', name, number)

# Check every public runtime registration against the corresponding declaration.
for number, line in body(runtime, 'TPSExec.RegisterStandardProcs'):
    if re.search(r'Register(?:FunctionName|DelphiFunction)\(', line):
        name = re.findall(r"'([^']+)'", line)[0]
        if not name.startswith('!NOTIFICATION'):
            api['stdlib-' + name.lstrip('!').lower()]['url'] = f'{registration}#L{number}'
features.extend(api.values())
inventory = {'$schema': '../inventory.schema.json', 'suite': 'pascalscript',
             'sources': sources, 'features': features, 'excluded': []}
Path(__file__).with_name('inventory.json').write_text(json.dumps(inventory, indent=2) + '\n')
print(len(features) - len(api), 'tokens and', len(api), 'standard library entries')
