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

# An error that nothing catches goes to the handler of the program, and ends the game.
HANDLED = '''import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;

public class Handled extends ApplicationAdapter {
  static class Loader extends Thread {
    final int[] shared;

    Loader(int[] shared) {
      super("loader");
      this.shared = shared;
    }

    void load() throws InterruptedException {
      synchronized (shared) {
        while (shared[0] == 0) {
          shared.wait();
        }
      }
      throw new IllegalStateException("loaded " + shared[0]);
    }

    @Override
    public void run() {
      try {
        load();
      } catch (InterruptedException e) {
        System.out.println("interrupted");
      }
    }
  }

  final int[] shared = new int[1];

  @Override
  public void create() {
    Thread.setDefaultUncaughtExceptionHandler(
        (thread, error) -> System.out.println(thread.getName() + ": " + error.getMessage()));
    new Loader(shared).start();
  }

  @Override
  public void render() {
    synchronized (shared) {
      if (++shared[0] == 4) {
        shared.notifyAll();
      }
    }
    if (shared[0] == 9) {
      Gdx.app.postRunnable(() -> {
        throw new RuntimeException("posted");
      });
    }
  }
}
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
    (work / 'Handled.java').write_text(HANDLED)
    (work / 'host.ts').write_text(HOST.replace('Game', 'Handled').replace('game.text()', '"alive"'))
    subprocess.run([ROOT / 'build/ziran-compile', 'build', work / 'host.ts', '-o', work / 'host.zx'],
                   env=env, check=True, timeout=120, stdout=subprocess.DEVNULL)
    ended = subprocess.run([ROOT / 'build/ziran-run', work / 'host.zx'], env=env,
                           capture_output=True, text=True, timeout=60)
    assert (ended.returncode, ended.stdout) == (1, 'loader: loaded 4\nmain: posted\n'), ended
print('Java threads between frames OK')
