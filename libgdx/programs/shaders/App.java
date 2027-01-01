package shaders;

import com.badlogic.gdx.Application;
import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.ApplicationLogger;
import com.badlogic.gdx.Audio;
import com.badlogic.gdx.Files;
import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.LifecycleListener;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Clipboard;

/** An application that does nothing. */
public class App implements Application {
  public ApplicationListener getApplicationListener() { return null; }
  public Graphics getGraphics() { return new Screen(); }
  public Audio getAudio() { return null; }
  public Input getInput() { return null; }
  public Files getFiles() { return null; }
  public Net getNet() { return null; }
  public void log(String a, String b) {}
  public void log(String a, String b, Throwable c) {}
  public void error(String a, String b) {}
  public void error(String a, String b, Throwable c) {}
  public void debug(String a, String b) {}
  public void debug(String a, String b, Throwable c) {}
  public void setLogLevel(int a) {}
  public int getLogLevel() { return 0; }
  public void setApplicationLogger(ApplicationLogger a) {}
  public ApplicationLogger getApplicationLogger() { return null; }
  public Application.ApplicationType getType() { return ApplicationType.HeadlessDesktop; }
  public int getVersion() { return 0; }
  public long getJavaHeap() { return 0; }
  public long getNativeHeap() { return 0; }
  public Preferences getPreferences(String a) { return null; }
  public Clipboard getClipboard() { return null; }
  public void postRunnable(Runnable a) {}
  public void exit() {}
  public void addLifecycleListener(LifecycleListener a) {}
  public void removeLifecycleListener(LifecycleListener a) {}
}
