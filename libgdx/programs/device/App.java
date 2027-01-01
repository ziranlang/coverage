package device;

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

public class App implements Application {
  @Override
  public ApplicationListener getApplicationListener() {
    return null;
  }
  @Override
  public Graphics getGraphics() {
    return null;
  }
  @Override
  public Audio getAudio() {
    return null;
  }
  @Override
  public Input getInput() {
    return null;
  }
  @Override
  public Files getFiles() {
    return null;
  }
  @Override
  public Net getNet() {
    return null;
  }
  @Override
  public void log(String a0, String a1) {}
  @Override
  public void log(String a0, String a1, Throwable a2) {}
  @Override
  public void error(String a0, String a1) {}
  @Override
  public void error(String a0, String a1, Throwable a2) {}
  @Override
  public void debug(String a0, String a1) {}
  @Override
  public void debug(String a0, String a1, Throwable a2) {}
  @Override
  public void setLogLevel(int a0) {}
  @Override
  public int getLogLevel() {
    return 1;
  }
  @Override
  public void setApplicationLogger(ApplicationLogger a0) {}
  @Override
  public ApplicationLogger getApplicationLogger() {
    return null;
  }
  @Override
  public Application.ApplicationType getType() {
    return ApplicationType.HeadlessDesktop;
  }
  @Override
  public int getVersion() {
    return 1;
  }
  @Override
  public long getJavaHeap() {
    return 0;
  }
  @Override
  public long getNativeHeap() {
    return 0;
  }
  @Override
  public Preferences getPreferences(String a0) {
    return null;
  }
  @Override
  public Clipboard getClipboard() {
    return null;
  }
  @Override
  public void postRunnable(Runnable a0) {}
  @Override
  public void exit() {}
  @Override
  public void addLifecycleListener(LifecycleListener a0) {}
  @Override
  public void removeLifecycleListener(LifecycleListener a0) {}
}
