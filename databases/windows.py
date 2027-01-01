"""Run programs for Windows in an empty Wine, with its own folders, display and network."""
import os
from pathlib import Path
import shutil
import subprocess

ROOT = Path(__file__).resolve().parents[3]
# Each program gets an empty folder on drive P. Its text goes to a file there.
START = '''set -eu
. tests/wine.sh
for name; do
  mkdir "$HOME/$name"
  SQLITE_TEST_DIR="P:/$name" timeout 60 wine "P:\\\\app\\\\$name.exe" > "$HOME/$name/output"
done'''


def compiler():
    return shutil.which('x86_64-w64-mingw32-gcc') or exit('Install MinGW-w64 and Wine for the checks on Windows')


def native(source, target, *options):
    """Build a C program with the SQLite library of the SDK for Windows."""
    subprocess.run([compiler(), '-std=c99', '-w', source, *options, '-I', ROOT / 'build/windows/include',
                    '-L', ROOT / 'build/windows/lib', '-lsqlite3', '-o', target], check=True, timeout=90)


def outputs(box, programs):
    """Build each program with a function that gets its path, run them, and return what they print."""
    app = box / 'home/app'
    app.mkdir(parents=True, mode=0o700)
    for name, build in programs.items():
        build(app / (name + '.exe'))
    threads = subprocess.check_output([compiler(), '-print-file-name=libwinpthread-1.dll'], text=True).strip()
    for library in (ROOT / 'build/sqlite3.dll', threads):
        shutil.copy(library, app)
    env = {name: value for name, value in os.environ.items() if name not in ('DISPLAY', 'WAYLAND_DISPLAY')}
    done = subprocess.run([ROOT / 'tools/private-app', '--folder', box, 'sh', '-c', START, 'sh', *programs],
                          cwd=ROOT / 'modules/sqlite', env=env, capture_output=True, text=True, timeout=400)
    if done.returncode:
        raise RuntimeError(f'Windows programs failed: {done.stdout[-1000:]}{done.stderr[-2000:]}')
    return {name: (box / 'home' / name / 'output').read_bytes().replace(b'\r\n', b'\n') for name in programs}
