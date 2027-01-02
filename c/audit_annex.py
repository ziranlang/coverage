"""Check each header and name independently of the C99 inventory generator.

Run `python3 audit_annex.py` for the pinned WG14 PDF (requires pdftotext),
or pass a local `pdftotext -layout` extract including the Annex B and C headings.
"""

import argparse
from collections import Counter
import hashlib
import json
from pathlib import Path
import re
import subprocess
from urllib.request import urlopen


URL = 'https://www.open-std.org/jtc1/sc22/wg14/www/docs/n1256.pdf'
SHA256 = '6b08dff0fab150aa86fc36cdef2bede7a73881f291ee096a16b7ab84cf7f91a1'
HEADERS = ('assert complex ctype errno fenv float inttypes iso646 limits locale math '
           'setjmp signal stdarg stdbool stddef stdint stdio stdlib string tgmath time '
           'wchar wctype').split()


def expand(header, name):
    # B.7 and B.17 use N for the target's 8, 16, 32 and 64 bit families.
    if header == 'inttypes.h' and name.endswith('N'):
        return [name[:-1] + bits for bits in ('8', '16', '32', '64')]
    if header == 'stdint.h' and 'N_' in name:
        return [name.replace('N_', bits + '_') for bits in ('8', '16', '32', '64')]
    return [name]


def declarations(body):
    # Consume whole prototypes, including callbacks and page-spanning parameters.
    # Tables and directives precede prototypes in each summary.
    pending = []
    for line in body.splitlines():
        line = line.strip().removesuffix('∗').rstrip()  # B.23 wcspbrk marker
        if not line or 'WG14/N1256' in line or 'Library summary' in line:
            continue
        if line.startswith('#pragma STDC '):
            yield line.split()[2]
        elif line == 'offsetof(type, member-designator)':
            yield 'offsetof'
        elif pending or '(' in line.replace('(value)', ''):
            pending.append(line)
            if line.endswith(';'):
                prototype = ' '.join(pending)
                pending.clear()
                # signal returns a pointer to a function.
                prefix, args = prototype.replace('void (*signal(', 'void signal(').split('(', 1)
                if not args.endswith(');') or ';' in args[:-1]:
                    raise ValueError(f'Invalid declaration {prototype}')
                yield prefix.split()[-1].lstrip('*')
        else:
            for token in line.replace('_ _bool', '__bool').split():
                if token != 'struct':
                    yield token.removesuffix('(value)')
    if pending:
        raise ValueError(f'Unfinished declaration {pending}')


def audit(text, inventory):
    start, end = (re.search(rf'^[ \t]*Annex {letter}[ \t]*$', text, re.M) for letter in 'BC')
    if not start or not end or start.end() >= end.start():
        raise ValueError('Expected Annex B through the Annex C heading')
    sections = re.split(r'^B\.(\d+) [^\n]*<([^>]+)>[ \t]*$', text[start.end():end.start()], flags=re.M)
    expected = Counter()
    for number, header, body in zip(sections[1::3], sections[2::3], sections[3::3], strict=True):
        if header != HEADERS[int(number) - 1] + '.h':
            raise ValueError(f'Unexpected header B.{number} <{header}>')
        for name in declarations(body):
            if not re.fullmatch('[A-Za-z_][A-Za-z_0-9]*', name):
                raise ValueError(f'Unexpected <{header}> token {name!r}')
            expected.update(f'api/{header}/{item}' for item in expand(header, name))
    if sections[1::3] != [str(n) for n in range(1, 25)] or set(expected.values()) != {1}:
        raise ValueError('Incomplete or repeated Annex B sections or names')
    actual = Counter()
    for row in inventory['features']:
        if row['id'].startswith('api/') or row['category'].endswith('.h'):
            key = f"api/{row['category']}/{row['name']}"
            if key != row['id']:
                raise ValueError(f"Inconsistent entry {row['id']} for {key}")
            actual[key] += 1
    if expected != actual:
        missing = sorted((expected - actual).elements())
        extra = sorted((actual - expected).elements())
        raise ValueError(f'Missing {missing}\nExtra or duplicated {extra}')
    print(f'Annex B matches all {len(actual)} names across {len(HEADERS)} headers')


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('text', type=Path, nargs='?')
    args = parser.parse_args()
    if args.text:
        text = args.text.read_text()
    else:
        with urlopen(URL, timeout=60) as response:
            pdf = response.read()
        if hashlib.sha256(pdf).hexdigest() != SHA256:
            raise ValueError('N1256 checksum mismatch')
        text = subprocess.check_output(['pdftotext', '-layout', '-', '-'], input=pdf).decode()
    audit(text, json.loads(Path(__file__).with_name('inventory.json').read_text()))


if __name__ == '__main__':
    main()
