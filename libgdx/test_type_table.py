"""The member types that the Java frontend reads are those of the libGDX that we compare with."""
import os
import subprocess
import unittest

import run


class TypeTable(unittest.TestCase):
    def test_module_has_the_types_of_the_jar(self):
        jar = run.reference()
        loader = run.artifact('gdx-jnigen-loader', '', run.LOADER_SHA, '2.5.2')
        source = run.HERE / 'TypeTable.java'
        title = f'Member types of libGDX {run.VERSION}, written by {source.relative_to(run.ROOT)}.'
        found = subprocess.check_output(
            ['java', '-cp', os.pathsep.join([str(jar), str(loader)]), source, jar, 'com.badlogic.gdx.', title],
            text=True)
        self.assertEqual((run.ROOT / 'modules/gdx/java.types').read_text(), found)


if __name__ == '__main__':
    unittest.main()
