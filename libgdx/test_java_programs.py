"""Small Java programs on libGDX that print the same with Ziran as with the JVM.

program_cases.txt holds them: a name, imports and classes, and after `--` the members of
the class Main or only the statements of its method main. Larger programs, which compare
random values bit for bit, are the packages in the folder programs."""
import argparse
from concurrent.futures import ThreadPoolExecutor
import os
from pathlib import Path
import re
import subprocess
import tempfile
import zipfile

import run

CASES = Path(__file__).with_name('program_cases.txt')
PACKAGED = Path(__file__).with_name('programs')
PACKAGES = ['', 'math.', 'graphics.', 'graphics.g2d.', 'scenes.scene2d.', 'scenes.scene2d.actions.',
            'scenes.scene2d.ui.', 'scenes.scene2d.utils.', 'utils.']
JDK = ['ArrayList', 'Arrays', 'Collections', 'Comparator', 'HashMap', 'HashSet', 'Iterator', 'LinkedList',
       'List', 'Locale', 'Map', 'Random', 'Set']
LAUNCHER = '''public class Launcher {
  public static void main(String[] names) throws Exception {
    for (String name : names) {
      System.out.println("== " + name);
      Class.forName(name + ".Main").getMethod("main", String[].class).invoke(null, (Object) new String[0]);
    }
  }
}
'''


def programs(jar):
    """Gives the name and the source of each program."""
    libraries = {}
    for entry in zipfile.ZipFile(jar).namelist():
        full = entry.removesuffix('.class').replace('/', '.')
        package, _, simple = full.removeprefix('com.badlogic.gdx.').rpartition('.')
        if entry.endswith('.class') and '$' not in simple and (package + '.').lstrip('.') in PACKAGES:
            libraries[simple] = full
    for simple in JDK:
        libraries.setdefault(simple, f'java.util.{simple}')
    parts = re.split(r'^== (\w+)\n', CASES.read_text(), flags=re.M)[1:]
    for name, text in zip(parts[::2], parts[1::2]):
        classes, _, main = text.partition('--\n')
        imports = re.findall(r'^import .*\.(\w+);\n', classes, flags=re.M)
        own = set(re.findall(r'(?:class|interface|enum) (\w+)', text)) | set(imports)
        used = set(re.findall(r'\b[A-Z]\w+', text)) - own
        head = ''.join(f'import {libraries[n]};\n' for n in sorted(used & set(libraries)))
        if 'static void main' not in main:
            main = f'public static void main(String[] args) {{\n{main}}}\n'
        yield name, (f'package {name};\n{head}{classes}public class Main {{ static String log = "";\n'
                     f'{main}}}\n')


def check(name, source, image, wanted, options):
    env = dict(os.environ, ZIRAN_ROOT=str(run.ROOT))
    built = subprocess.run([options.compiler, 'build', source, '-o', image], env=env,
                           capture_output=True, text=True, timeout=120)
    if built.returncode:
        return f'{name}: {built.stderr.strip()[-400:]}'
    found = subprocess.run([options.runner, image], env=env, capture_output=True, text=True, timeout=120)
    image.unlink()
    return None if found.stdout == wanted else f'{name}:\nJVM   {wanted!r}\nZiran {found.stdout!r} {found.stderr}'


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('--compiler', default=run.ROOT / 'build/ziran-compile')
    parser.add_argument('--runner', default=run.ROOT / 'build/ziran-run')
    parser.add_argument('names', nargs='*')
    options = parser.parse_args()
    jars = [run.reference(), run.artifact('gdx-jnigen-loader', '', run.LOADER_SHA, '2.5.2'),
            run.artifact('gdx-platform', '-natives-desktop', run.NATIVES_SHA)]
    with tempfile.TemporaryDirectory() as directory:
        work = Path(directory)
        sources = {}
        for name, text in programs(jars[0]):
            if not options.names or name in options.names:
                sources[name] = work / name / 'Main.java'
                sources[name].parent.mkdir()
                sources[name].write_text(text)
        classes = list(sources.values())
        for folder in sorted(PACKAGED.iterdir()):
            if not options.names or folder.name in options.names:
                sources[folder.name] = folder / 'Main.java'
                classes += folder.glob('*.java')
        (work / 'Launcher.java').write_text(LAUNCHER)
        path = os.pathsep.join(map(str, [work / 'classes', *jars]))
        subprocess.run(['javac', '-nowarn', '-cp', path, '-sourcepath', PACKAGED, '-d', work / 'classes', work / 'Launcher.java',
                        *classes], check=True)
        text = subprocess.check_output(['java', f'-Djava.io.tmpdir={work}', '-cp', path, 'Launcher', *sources],
                                       text=True)
        parts = re.split(r'^== (\w+)\n', text, flags=re.M)[1:]
        wanted = dict(zip(parts[::2], parts[1::2]))
        with ThreadPoolExecutor(2) as pool:
            failed = list(filter(None, pool.map(
                lambda name: check(name, sources[name], work / f'{name}.zx', wanted[name], options), sources)))
    if failed:
        raise SystemExit('\n'.join(failed))
    print(f'{len(sources)} libGDX programs print what the JVM prints')


if __name__ == '__main__':
    main()
