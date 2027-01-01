#!/usr/bin/env python3
"""phone.py STOCK OWN: run the cases of screens.ts in stock React Native and here.

STOCK is the app of stock.sh, after "stock.sh phone", and OWN is phone.tsx:
  ./ziran build tests/coverage/react-native/android/phone.tsx -o build/rn-own/phone.zx
  ZIRAN_ANDROID_MANIFEST=tests/coverage/react-native/android/phone.xml
    ZIRAN_ANDROID_RES=tests/coverage/react-native/android/res
    ZIRAN_ANDROID_ASSETS=build/rn-android/android/app/src/main/assets
    ./ziran zx2apk build/rn-own/phone.zx -o build/rn-own/phone.apk
ANDROID_SERIAL names the phone, which must be awake and unlocked. Both apps run at 160
dots per inch, where a unit is a pixel. The answers go to phone.json, which run.ts reads.
The density is put back and the apps removed at the end. "-" for STOCK keeps the answers
of React Native that phone.json has.
"""
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import time

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[3]
CASES = ['screens.ts', 'texts.ts']
# The answers count as long as these files, which decide them, stay the same.
SOURCES = ['android/java/com/ziran/app/Fonts.java',
           'android/java/com/ziran/app/Paragraph.java',
           'src/ui/layout/paragraph.h',
           *('modules/react/native_' + name for name in
             ('fields.h', 'styles.h', 'surfaces.h'))]
adb = ['adb', '-s', os.environ['ANDROID_SERIAL']]


def shell(*command, check=True):
    return subprocess.run([*adb, 'shell', *command], capture_output=True, text=True,
                          timeout=60, check=check).stdout


def start(app, activity):
    """The answers of one start of APP by the name of their case."""
    shell('am', 'force-stop', app)
    shell('am', 'start', '-n', f'{app}/{activity}', '-a', 'android.intent.action.VIEW',
          '-d', 'phone://cases')
    end = time.monotonic() + 120
    log = ''
    while time.monotonic() < end:
        time.sleep(2)
        process = shell('pidof', app, check=False).strip()
        if not process:
            continue
        # The log still has the start before.
        log = subprocess.run([*adb, 'logcat', '-d', '-v', 'raw', '--pid=' + process],
                             capture_output=True, text=True, errors='replace',
                             timeout=30).stdout
        lines, line = [], ''
        for found in re.finditer(r'^(?:\'|")?(part|last) (.*)$', log, re.M):
            line += found[2]
            if found[1] == 'last':
                lines.append(line)
                line = ''
        if 'complete' in lines:
            # The app stores the direction right after it is done.
            time.sleep(1)
            return dict(json.loads(one[5:]) for one in lines if one.startswith('case '))
    raise SystemExit(f'{app} gave no answers:\n' + log[-4000:])


def digest(paths):
    return hashlib.sha256(b''.join(path.read_bytes() for path in paths)).hexdigest()


def answers(apk, app, activity):
    subprocess.run([*adb, 'install', '-r', apk], check=True, timeout=180)
    try:
        first, second = start(app, activity), start(app, activity)
        way = ' right to left'
        assert any(way in name for name in second), 'the second start ran left to right'
        return first | {name if way in name else name + way: answer
                        for name, answer in second.items()}
    finally:
        subprocess.run([*adb, 'uninstall', app], stdout=subprocess.DEVNULL, timeout=60)


def main(stock, own):
    path = HERE / 'phone.json'
    cases = digest(HERE / name for name in CASES)
    before = re.search(r'Override density: (\d+)', shell('wm', 'density'))
    shell('wm', 'density', '160')
    try:
        if stock == '-':
            kept = json.loads(path.read_text())
            assert kept['cases'] == cases, 'the cases changed since React Native ran them'
            wanted = kept['wanted']
        else:
            wanted = answers(stock, 'org.ziran.elementcases', 'com.helloworld.MainActivity')
        got = answers(own, 'org.ziran.rnphone', 'com.ziran.app.ZxActivity')
    finally:
        shell('wm', 'density', before[1] if before else 'reset')
    result = {'phone': shell('getprop', 'ro.product.model').strip(),
              'api': int(shell('getprop', 'ro.build.version.sdk')),
              'cases': cases, 'files': SOURCES,
              'sources': digest(ROOT / name for name in SOURCES),
              'wanted': wanted, 'answers': got}
    path.write_text(json.dumps(result, indent=1, ensure_ascii=False, sort_keys=True) + '\n')
    different = [name for name in wanted if got.get(name) != wanted[name]]
    for name in different:
        print(name, '\n  React Native', wanted[name], '\n  Ziran       ', got.get(name))
    print(f'{len(wanted)} cases, {len(different)} differ')


main(*sys.argv[1:])
