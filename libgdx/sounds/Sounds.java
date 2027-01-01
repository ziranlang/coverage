import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.*;
import com.badlogic.gdx.graphics.Texture;

/** Plays one thing after another, with silence between them. test_sounds.py hears it. */
public class Sounds extends ApplicationAdapter {
  private int ends, frames;
  private Music last;

  public boolean finished() {
    return ends == 3;
  }

  private static void rest(int milliseconds) {
    try {
      Thread.sleep(milliseconds);
    } catch (InterruptedException e) {
      System.out.println(e);
    }
  }

  private static void fails(Runnable action) {
    try {
      action.run();
      System.out.println("no error");
    } catch (Exception e) {
      System.out.println(e.getClass().getSimpleName() + ": " + e.getMessage());
    }
  }

  @Override
  public void create() {
    sounds();
    music();
    samples();
    fails(() -> Gdx.audio.newSound(null));
    fails(() -> new Texture("none.png"));
    fails(() -> Gdx.audio.newSound(Gdx.files.local("tone.txt")));
    fails(() -> Gdx.audio.newMusic(Gdx.files.local("none.ogg")));
    fails(() -> Gdx.audio.newSound(Gdx.files.local("broken.wav")));
    System.out.println(Gdx.audio.getAvailableOutputDevices().length + " " + Gdx.audio.switchOutputDevice(null)
        + " " + Gdx.audio.switchOutputDevice("none"));
    last = Gdx.audio.newMusic(Gdx.files.local("tick.wav"));
    last.setOnCompletionListener(music -> {
      ends++;
      System.out.println("end " + (music == last) + " " + music.isPlaying() + " " + music.getPosition());
      if (ends < 3) music.play();
    });
    last.play();
  }

  /** The tone has 480 Hz and lasts half a second. */
  private void sounds() {
    Sound tone = Gdx.audio.newSound(Gdx.files.local("tone.wav"));
    long whole = tone.play(0.5f);
    rest(600);
    long right = tone.play(1, 2, 1);
    rest(400);
    tone.play(1, 0.5f, -0.5f);
    rest(1100);
    long loop = tone.loop(0);
    tone.setVolume(loop, 0.25f);
    rest(600);
    tone.stop(loop);
    rest(100);
    long changed = tone.play(0);
    tone.setPitch(changed, 2);
    tone.setPan(changed, -1, 1);
    tone.setLooping(changed, true);
    rest(350);
    tone.pause();
    rest(150);
    tone.resume();
    rest(150);
    tone.stop();
    rest(100);
    System.out.println((whole > 0) + " " + (right > whole) + " " + (loop > right));
    tone.dispose();
    System.out.println(tone.play());
  }

  private void music() {
    Music music = Gdx.audio.newMusic(Gdx.files.local("tone.wav"));
    System.out.println(music.isPlaying() + " " + music.getVolume() + " " + music.isLooping() + " " + music.getPosition());
    music.play();
    music.setPosition(0.3f);
    System.out.println(music.isPlaying() + " " + (music.getPosition() >= 0.3f));
    rest(300);
    music.stop();
    music.setLooping(true);
    music.setPan(1, 0.5f);
    music.play();
    rest(600);
    System.out.println(music.isPlaying() + " " + (music.getPosition() < 0.3f) + " " + music.getVolume());
    music.pause();
    float at = music.getPosition();
    rest(100);
    System.out.println(music.isPlaying() + " " + (Math.abs(music.getPosition() - at) < 0.03f));
    music.stop();
    System.out.println(music.isPlaying() + " " + music.getPosition());
    fails(() -> music.setVolume(-1));
    music.dispose();
  }

  private void samples() {
    AudioDevice mono = Gdx.audio.newAudioDevice(24000, true);
    short[] wave = new short[12000];
    for (int i = 0; i < wave.length; i++) wave[i] = (short)(i / 24 % 2 == 0 ? 16384 : -16384);
    long from = System.currentTimeMillis();
    mono.writeSamples(wave, 0, wave.length);
    long waited = System.currentTimeMillis() - from;
    System.out.println(mono.isMono() + " " + (waited > 200) + " " + (mono.getLatency() > 0));
    rest(600);
    mono.dispose();
    AudioDevice stereo = Gdx.audio.newAudioDevice(48000, false);
    float[] sides = new float[9602];
    for (int i = 2; i < sides.length; i++) sides[i] = i % 2 == 0 ? 0.25f : i / 2 / 60 % 2 == 0 ? 2 : -2;
    stereo.writeSamples(sides, 2, 9600);
    rest(300);
    stereo.dispose();
    AudioRecorder recorder = Gdx.audio.newAudioRecorder(22050, true);
    short[] spoken = new short[3000];
    recorder.read(spoken, 0, 1000);
    recorder.read(spoken, 1000, 2000);
    boolean follows = true;
    for (int i = 1; i < spoken.length; i++) follows &= spoken[i] == spoken[i - 1] + 1;
    System.out.println("recorded " + follows);
    recorder.dispose();
  }

  @Override
  public void render() {
    frames++;
    rest(10);
    if (finished()) {
      System.out.println("frames " + (frames > 20));
      last.dispose();
    }
  }
}
