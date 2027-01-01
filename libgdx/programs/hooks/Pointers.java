package hooks;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.input.NativeInputConfiguration;

/** Input whose mouse, keys and clock the program sets. */
public class Pointers implements Input {
  static int x, y, held = -1;
  static long time;

  public float getAccelerometerX() { return 0; }
  public float getAccelerometerY() { return 0; }
  public float getAccelerometerZ() { return 0; }
  public float getGyroscopeX() { return 0; }
  public float getGyroscopeY() { return 0; }
  public float getGyroscopeZ() { return 0; }
  public int getMaxPointers() { return 20; }
  public int getX() { return x; }
  public int getX(int pointer) { return x; }
  public int getDeltaX() { return 0; }
  public int getDeltaX(int pointer) { return 0; }
  public int getY() { return y; }
  public int getY(int pointer) { return y; }
  public int getDeltaY() { return 0; }
  public int getDeltaY(int pointer) { return 0; }
  public boolean isTouched() { return false; }
  public boolean justTouched() { return false; }
  public boolean isTouched(int pointer) { return false; }
  public float getPressure() { return 0; }
  public float getPressure(int pointer) { return 0; }
  public boolean isButtonPressed(int button) { return false; }
  public boolean isButtonJustPressed(int button) { return false; }
  public boolean isKeyPressed(int key) { return key == held; }
  public boolean isKeyJustPressed(int key) { return false; }
  public void getTextInput(TextInputListener a, String b, String c, String d) {}
  public void getTextInput(TextInputListener a, String b, String c, String d, OnscreenKeyboardType e) {}
  public void setOnscreenKeyboardVisible(boolean visible) { Main.note("keyboard " + visible); }
  public void setOnscreenKeyboardVisible(boolean visible, OnscreenKeyboardType type) { Main.note("keys " + visible); }
  public void openTextInputField(NativeInputConfiguration a) {}
  public void closeTextInputField(boolean a) {}
  public void setKeyboardHeightObserver(KeyboardHeightObserver a) {}
  public void vibrate(int a) {}
  public void vibrate(int a, boolean b) {}
  public void vibrate(int a, int b, boolean c) {}
  public void vibrate(VibrationType a) {}
  public float getAzimuth() { return 0; }
  public float getPitch() { return 0; }
  public float getRoll() { return 0; }
  public void getRotationMatrix(float[] a) {}
  public long getCurrentEventTime() { return time; }
  public void setCatchKey(int a, boolean b) {}
  public boolean isCatchKey(int a) { return false; }
  public void setInputProcessor(InputProcessor a) {}
  public InputProcessor getInputProcessor() { return null; }
  public boolean isPeripheralAvailable(Peripheral a) { return false; }
  public int getRotation() { return 0; }
  public Orientation getNativeOrientation() { return Orientation.Landscape; }
  public void setCursorCatched(boolean a) {}
  public boolean isCursorCatched() { return false; }
  public void setCursorPosition(int a, int b) {}
}
