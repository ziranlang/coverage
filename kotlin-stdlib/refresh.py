"""Refresh from JetBrains' pinned JVM artifact, including common built-ins."""
import hashlib
import json
from pathlib import Path
import subprocess
import tempfile
import urllib.request

HERE = Path(__file__).resolve().parent
BASE = 'https://repo.maven.apache.org/maven2/org/jetbrains/kotlin/'
PINS = {
    'kotlin-stdlib': '65d12d85a3b865c160db9147851712a64b10dadd68b22eea22a95bf8a8670dca',
    'kotlin-metadata-jvm': '501222ae7d63527e55f2e5e645f18d4eff2c19074c85b9bc055866e3ed2b17bf',
}
with tempfile.TemporaryDirectory() as tmp:
    jars = []
    for name, digest in PINS.items():
        jar = Path(tmp) / f'{name}-2.2.0.jar'
        url = f'{BASE}{name}/2.2.0/{jar.name}'
        urllib.request.urlretrieve(url, jar)
        if hashlib.sha256(jar.read_bytes()).hexdigest() != digest:
            raise ValueError(name)
        jars.append(str(jar))
        if name == 'kotlin-stdlib':
            source = dict(name=name, version='2.2.0', url=url, sha256=digest, license='Apache-2.0')
    lines = subprocess.check_output(['java', '-Xmx384m', '-cp', ':'.join(jars),
                                     HERE / 'Inventory.java', jars[0]], text=True)
features = []
for line in lines.splitlines():
    package, signature = line.split('\t')
    features.append(dict(id=signature, name=signature, category=package))
if len(features) < 5000 or len(set(f['id'] for f in features)) != len(features):
    raise ValueError('Incomplete or duplicate Kotlin inventory')
inventory = dict(suite='kotlin-stdlib', sources=[source], features=features, excluded=[])
(HERE / 'inventory.json').write_text(json.dumps(inventory, indent=2) + '\n')
print(len(features), 'public Kotlin declarations')
