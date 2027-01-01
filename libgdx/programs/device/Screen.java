package device;

import com.badlogic.gdx.Graphics;
import com.badlogic.gdx.graphics.Cursor;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.GL30;
import com.badlogic.gdx.graphics.GL31;
import com.badlogic.gdx.graphics.GL32;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.glutils.GLVersion;

class Screen implements Graphics {
  @Override
  public boolean isGL30Available() {
    return false;
  }
  @Override
  public boolean isGL31Available() {
    return false;
  }
  @Override
  public boolean isGL32Available() {
    return false;
  }
  @Override
  public GL20 getGL20() {
    return null;
  }
  @Override
  public GL30 getGL30() {
    return null;
  }
  @Override
  public GL31 getGL31() {
    return null;
  }
  @Override
  public GL32 getGL32() {
    return null;
  }
  @Override
  public void setGL20(GL20 a0) {}
  @Override
  public void setGL30(GL30 a0) {}
  @Override
  public void setGL31(GL31 a0) {}
  @Override
  public void setGL32(GL32 a0) {}
  @Override
  public int getWidth() {
    return 800;
  }
  @Override
  public int getHeight() {
    return 600;
  }
  @Override
  public int getBackBufferWidth() {
    return 800;
  }
  @Override
  public int getBackBufferHeight() {
    return 600;
  }
  @Override
  public float getBackBufferScale() {
    return 1;
  }
  @Override
  public int getSafeInsetLeft() {
    return 1;
  }
  @Override
  public int getSafeInsetTop() {
    return 1;
  }
  @Override
  public int getSafeInsetBottom() {
    return 1;
  }
  @Override
  public int getSafeInsetRight() {
    return 1;
  }
  @Override
  public long getFrameId() {
    return 0;
  }
  @Override
  public float getDeltaTime() {
    return 1;
  }
  @Override
  public float getRawDeltaTime() {
    return 1;
  }
  @Override
  public int getFramesPerSecond() {
    return 1;
  }
  @Override
  public Graphics.GraphicsType getType() {
    return null;
  }
  @Override
  public GLVersion getGLVersion() {
    return null;
  }
  @Override
  public float getPpiX() {
    return 1;
  }
  @Override
  public float getPpiY() {
    return 1;
  }
  @Override
  public float getPpcX() {
    return 1;
  }
  @Override
  public float getPpcY() {
    return 1;
  }
  @Override
  public float getDensity() {
    return 1;
  }
  @Override
  public boolean supportsDisplayModeChange() {
    return false;
  }
  @Override
  public Graphics.Monitor getPrimaryMonitor() {
    return null;
  }
  @Override
  public Graphics.Monitor getMonitor() {
    return null;
  }
  @Override
  public Graphics.Monitor[] getMonitors() {
    return null;
  }
  @Override
  public Graphics.DisplayMode[] getDisplayModes() {
    return null;
  }
  @Override
  public Graphics.DisplayMode[] getDisplayModes(Graphics.Monitor a0) {
    return null;
  }
  @Override
  public Graphics.DisplayMode getDisplayMode() {
    return null;
  }
  @Override
  public Graphics.DisplayMode getDisplayMode(Graphics.Monitor a0) {
    return null;
  }
  @Override
  public boolean setFullscreenMode(Graphics.DisplayMode a0) {
    return false;
  }
  @Override
  public boolean setWindowedMode(int a0, int a1) {
    return false;
  }
  @Override
  public void setTitle(String a0) {}
  @Override
  public void setUndecorated(boolean a0) {}
  @Override
  public void setResizable(boolean a0) {}
  @Override
  public void setVSync(boolean a0) {}
  @Override
  public void setForegroundFPS(int a0) {}
  @Override
  public Graphics.BufferFormat getBufferFormat() {
    return null;
  }
  @Override
  public boolean supportsExtension(String a0) {
    return false;
  }
  @Override
  public void setContinuousRendering(boolean a0) {}
  @Override
  public boolean isContinuousRendering() {
    return false;
  }
  @Override
  public void requestRendering() {}
  @Override
  public boolean isFullscreen() {
    return false;
  }
  @Override
  public Cursor newCursor(Pixmap a0, int a1, int a2) {
    return null;
  }
  @Override
  public void setCursor(Cursor a0) {}
  @Override
  public void setSystemCursor(Cursor.SystemCursor a0) {}
}
