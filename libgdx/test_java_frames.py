"""Threads of a Java game go on between its frames."""
import os
from pathlib import Path
import subprocess
import tempfile

ROOT = Path(__file__).resolve().parents[3]

GAME = '''import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;

public class Game extends ApplicationAdapter {
  static int shared;
  int frames, late, steps;
  String log = "";
  Thread worker;

  static void begin() {
    new Thread(() -> { shared += 5; }).start();
  }

  @Override
  public void create() {
    begin();
    new Thread(() -> {
      try {
        Thread.sleep(40);
      } catch (InterruptedException e) {
        log += "!";
      }
      late = drawn() ? 1 : 2;
    }).start();
    worker = new Thread(new Runnable() {
      @Override
      public void run() {
        for (int i = 0; i < 3; i++) {
          steps++;
          try {
            Thread.sleep(5);
          } catch (InterruptedException e) {
            log += "!";
          }
        }
        Gdx.app.postRunnable(() -> log += "posted " + Thread.currentThread().getName());
      }
    }, "worker");
    worker.start();
  }

  boolean drawn() {
    return frames > 2;
  }

  @Override
  public void render() {
    frames++;
  }

  public String text() {
    return log + " " + late + " " + steps + " " + shared + " " + worker.getName() + " " + worker.isAlive();
  }
}
'''

HOST = f'''import {{ Game }} from "./Game.java";
import {{ createApplication }} from "{ROOT}/modules/gdx/game.c";
export function main() {{
  const game = new Game(), host = createApplication(game), start = Date.now();
  let frames = 0;
  for (; Date.now() - start < 120; frames++) host.frame(Date.now(), 100, 100);
  console.log(game.text(), frames > 10);
}}
'''

with tempfile.TemporaryDirectory() as directory:
    work = Path(directory)
    (work / 'Game.java').write_text(GAME)
    (work / 'host.ts').write_text(HOST)
    env = dict(os.environ, ZIRAN_ROOT=str(ROOT))
    subprocess.run([ROOT / 'build/ziran-compile', 'build', work / 'host.ts', '-o', work / 'host.zx'],
                   env=env, check=True, timeout=120, stdout=subprocess.DEVNULL)
    found = subprocess.run([ROOT / 'build/ziran-run', work / 'host.zx'], env=env, check=True,
                           capture_output=True, text=True, timeout=60).stdout
    assert found == 'posted main 1 3 5 worker false true\n', found
print('Java threads between frames OK')
