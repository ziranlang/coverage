package shaders;

import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.GL31;
import com.badlogic.gdx.graphics.GL32;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.glutils.GLVersion;

/** A screen of 64 x 48 points without a window. */
public class Screen implements Graphics {
  public boolean isGL30Available() { return false; }
  public boolean isGL31Available() { return false; }
  public boolean isGL32Available() { return false; }
  public GL20 getGL20() { return null; }
  public GL30 getGL30() { return null; }
  public GL31 getGL31() { return null; }
  public GL32 getGL32() { return null; }
  public void setGL20(GL20 a) {}
  public void setGL30(GL30 a) {}
  public void setGL31(GL31 a) {}
  public void setGL32(GL32 a) {}
  public int getWidth() { return 64; }
  public int getHeight() { return 48; }
  public int getBackBufferWidth() { return 64; }
  public int getBackBufferHeight() { return 48; }
  public float getBackBufferScale() { return 0; }
  public int getSafeInsetLeft() { return 0; }
  public int getSafeInsetTop() { return 0; }
  public int getSafeInsetBottom() { return 0; }
  public int getSafeInsetRight() { return 0; }
  public long getFrameId() { return 0; }
  public float getDeltaTime() { return 0.25f; }
  public float getRawDeltaTime() { return 0; }
  public int getFramesPerSecond() { return 0; }
  public GraphicsType getType() { return null; }
  public GLVersion getGLVersion() { return null; }
  public float getPpiX() { return 0; }
  public float getPpiY() { return 0; }
  public float getPpcX() { return 0; }
  public float getPpcY() { return 0; }
  public float getDensity() { return 0; }
  public boolean supportsDisplayModeChange() { return false; }
  public Monitor getPrimaryMonitor() { return null; }
  public Monitor getMonitor() { return null; }
  public Monitor[] getMonitors() { return null; }
  public DisplayMode[] getDisplayModes() { return null; }
  public DisplayMode[] getDisplayModes(Monitor a) { return null; }
  public DisplayMode getDisplayMode() { return null; }
  public DisplayMode getDisplayMode(Monitor a) { return null; }
  public boolean setFullscreenMode(DisplayMode a) { return false; }
  public boolean setWindowedMode(int a, int b) { return false; }
  public void setTitle(String a) {}
  public void setUndecorated(boolean a) {}
  public void setResizable(boolean a) {}
  public void setVSync(boolean a) {}
  public void setForegroundFPS(int a) {}
  public BufferFormat getBufferFormat() { return null; }
  public boolean supportsExtension(String a) { return false; }
  public void setContinuousRendering(boolean a) {}
  public boolean isContinuousRendering() { return false; }
  public void requestRendering() {}
  public boolean isFullscreen() { return false; }
  public Cursor newCursor(Pixmap a, int b, int c) { return null; }
  public void setCursor(Cursor a) {}
  public void setSystemCursor(Cursor.SystemCursor a) {}
}
