package hooks;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.TextArea;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldStyle;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/** Text fields that replace what the cursor, the keys and the drawing of libGDX do. */
class Fields {
  static String at(float value) { return " " + value; }

  /** Words keep their dots, and every step says what it does. */
  static class Loud extends TextField {
    private int words;

    Loud(String text, TextFieldStyle style) { super(text, style); }

    void show(String name) {
      Main.note(name + " [" + text + "] " + cursor + " " + selectionStart + " " + hasSelection
          + " " + displayText + " " + visibleTextStart + "-" + visibleTextEnd + at(textOffset)
          + at(fontOffset) + at(textHeight) + " " + glyphPositions + " " + layout.width);
    }

    @Override
    protected void initialize() {
      Main.note("initialize " + writeEnters + " " + (text == null) + " " + words);
      super.initialize();
      words = 1;
    }

    @Override
    protected InputListener createInputListener() {
      Main.note("listener");
      return new Ears();
    }

    @Override
    protected void updateDisplayText() {
      super.updateDisplayText();
      Main.note("display " + displayText + " " + glyphPositions.size);
    }

    @Override
    protected boolean isWordCharacter(char c) {
      words++;
      return c == '.' || super.isWordCharacter(c);
    }

    @Override
    protected int letterUnderCursor(float x) {
      int letter = super.letterUnderCursor(x);
      Main.note("letter" + at(x) + " " + letter);
      return letter;
    }

    @Override
    protected int[] wordUnderCursor(int at) {
      int[] word = super.wordUnderCursor(at);
      Main.note("word " + at + " " + word[0] + " " + word[1]);
      return word;
    }

    @Override
    protected void calculateOffsets() {
      super.calculateOffsets();
      Main.note("offsets" + at(textOffset) + " " + visibleTextStart + " " + visibleTextEnd);
    }

    @Override
    protected Drawable getBackgroundDrawable() {
      return hasSelection ? Fields.marked : super.getBackgroundDrawable();
    }

    @Override
    protected float getTextY(BitmapFont font, Drawable background) {
      float y = super.getTextY(font, background);
      Main.note("line" + at(y) + " " + background);
      return y + 1;
    }

    @Override
    protected void drawBackground(Drawable art, Batch batch, float x, float y, float width, float height) {
      Main.note("ground " + art);
      super.drawBackground(art, batch, x - 1, y, width + 1, height);
    }

    @Override
    protected void drawSelection(Drawable art, Batch batch, BitmapFont font, float x, float y) {
      Main.note("selection" + at(x) + at(y));
      super.drawSelection(art, batch, font, x, y + 2);
    }

    @Override
    protected void drawText(Batch batch, BitmapFont font, float x, float y) {
      Main.note("text" + at(x) + at(y));
      super.drawText(batch, font, x + 1, y);
    }

    @Override
    protected void drawMessageText(Batch batch, BitmapFont font, float x, float y, float width) {
      Main.note("message" + at(x) + at(y) + at(width));
      super.drawMessageText(batch, font, x, y, width);
    }

    @Override
    protected void drawCursor(Drawable art, Batch batch, BitmapFont font, float x, float y) {
      Main.note("cursor" + at(x) + at(y));
      super.drawCursor(art, batch, font, x + 3, y);
    }

    @Override
    protected void moveCursor(boolean forward, boolean jump) {
      int old = cursor;
      super.moveCursor(forward, jump);
      Main.note("move " + forward + " " + jump + " " + old + " to " + cursor);
    }

    @Override
    protected boolean continueCursor(int index, int offset) {
      boolean goes = super.continueCursor(index, offset);
      Main.note("goes " + index + " " + offset + " " + goes);
      return goes;
    }

    class Ears extends TextFieldClickListener {
      @Override
      protected void setCursorPosition(float x, float y) {
        Main.note("at" + at(x) + at(y));
        super.setCursorPosition(x, y);
      }

      @Override
      protected void goHome(boolean jump) {
        Main.note("home " + jump);
        super.goHome(jump);
      }

      @Override
      protected void goEnd(boolean jump) {
        super.goEnd(jump);
        cursor--;
      }

      @Override
      protected void scheduleKeyRepeatTask(int keycode) {
        Main.note("again " + keycode);
      }

      @Override
      protected boolean checkFocusTraversal(char character) {
        return character == '>' || super.checkFocusTraversal(character);
      }

      @Override
      public void clicked(InputEvent event, float x, float y) {
        Main.note("clicked " + getTapCount());
        super.clicked(event, x, y);
      }
    }
  }

  static class Page extends TextArea {
    Page(String text, TextFieldStyle style) { super(text, style); }

    void show(String name) {
      Main.note(name + " " + cursor + " " + selectionStart + " " + hasSelection + " "
          + getCursorLine() + " " + getFirstLineShowing() + " " + getLines() + " "
          + getLinesShowing() + at(getCursorX()) + at(getCursorY()) + at(textHeight));
    }

    @Override
    protected void initialize() {
      super.initialize();
      Main.note("page " + writeEnters);
    }

    @Override
    protected void sizeChanged() {
      super.sizeChanged();
      Main.note("size" + at(getWidth()) + at(getHeight()) + " " + getLinesShowing());
    }

    @Override
    protected boolean continueCursor(int index, int offset) {
      return text.charAt(index + offset) == '-' || super.continueCursor(index, offset);
    }

    @Override
    protected void calculateOffsets() {
      super.calculateOffsets();
      Main.note("lines " + getLines());
    }

    @Override
    protected float getTextY(BitmapFont font, Drawable background) {
      return super.getTextY(font, background) - 1;
    }

    @Override
    protected void drawText(Batch batch, BitmapFont font, float x, float y) {
      Main.note("text" + at(x) + at(y));
      super.drawText(batch, font, x, y);
    }

    @Override
    protected void drawSelection(Drawable art, Batch batch, BitmapFont font, float x, float y) {
      Main.note("selection" + at(x) + at(y));
      super.drawSelection(art, batch, font, x, y);
    }

    @Override
    protected void drawCursor(Drawable art, Batch batch, BitmapFont font, float x, float y) {
      Main.note("cursor" + at(x) + at(y));
      super.drawCursor(art, batch, font, x, y);
    }

    @Override
    protected void moveCursor(boolean forward, boolean jump) {
      super.moveCursor(forward, jump);
      Main.note("move " + cursor + " " + getCursorLine());
    }

    @Override
    protected int letterUnderCursor(float x) {
      int letter = super.letterUnderCursor(x);
      Main.note("letter" + at(x) + " " + letter);
      return letter;
    }

    @Override
    protected InputListener createInputListener() {
      return new TextAreaListener() {
        @Override
        protected void goEnd(boolean jump) {
          Main.note("end " + jump);
          super.goEnd(jump);
        }

        @Override
        protected void setCursorPosition(float x, float y) {
          super.setCursorPosition(x, y);
          Main.note("line " + getCursorLine() + " of " + getLines());
        }

        @Override
        protected void scheduleKeyRepeatTask(int keycode) {
          Main.note("again " + keycode);
        }
      };
    }
  }

  /** Reads the protected constants and fields of its base. */
  static class Codes extends TextField {
    Codes(TextFieldStyle style) { super("", style); }

    String codes() {
      return (int) BACKSPACE + " " + (int) TAB + " " + (int) NEWLINE + " "
          + (int) CARRIAGE_RETURN + " " + (int) DELETE + " " + (int) BULLET;
    }

    void put(String value) {
      text = value;
      cursor = 2;
      writeEnters = true;
      updateDisplayText();
    }
  }

  static final Box marked = new Box("marked", 4, 4, 2);

  static TextFieldStyle style() {
    TextFieldStyle style = new TextFieldStyle(Main.font(), Color.WHITE, new Box("bar", 1, 5, 0),
        new Box("fill", 3, 3, 0), new Box("field", 6, 6, 1));
    style.focusedBackground = new Box("focus", 6, 6, 3);
    style.messageFontColor = Color.GRAY;
    return style;
  }

  static void key(TextField field, int code) {
    Main.note("key " + code + " " + field.getDefaultInputListener().keyDown(null, code));
    field.getDefaultInputListener().keyUp(null, code);
  }

  static void type(TextField field, String letters) {
    for (char c : letters.toCharArray()) {
      Main.note("type " + (int) c + " " + field.getDefaultInputListener().keyTyped(null, c));
    }
  }

  static void press(Stage stage, int x, int y) {
    stage.touchDown(x, y, 0, 0);
    stage.touchDragged(x + 9, y, 0);
    stage.touchUp(x + 9, y, 0, 0);
  }

  static void run() {
    Main.part("fields");
    Stage stage = Main.stage();
    Loud field = new Loud("ab.cd ef", style());
    field.show("made");
    stage.addActor(field);
    field.setPosition(10, 20);
    field.setWidth(30);
    Main.draw(stage);
    stage.setKeyboardFocus(field);
    Main.draw(stage);
    field.show("focus");
    key(field, Keys.RIGHT);
    key(field, Keys.END);
    field.show("end");
    key(field, Keys.HOME);
    type(field, "x\b\u007f");
    field.show("typed");
    type(field, ">");
    Pointers.held = Keys.SHIFT_LEFT;
    key(field, Keys.RIGHT);
    key(field, Keys.RIGHT);
    Main.draw(stage);
    field.show("marked");
    Pointers.held = Keys.CONTROL_LEFT;
    key(field, Keys.RIGHT);
    key(field, Keys.LEFT);
    key(field, Keys.A);
    key(field, Keys.Z);
    key(field, Keys.Y);
    Pointers.held = 0;
    field.show("keys");
    int top = Gdx.graphics.getHeight() - 25;
    press(stage, 20, top);
    press(stage, 20, top);
    field.show("twice");
    press(stage, 20, top);
    field.show("three times");
    field.setMessageText("nothing");
    field.setText("");
    stage.setKeyboardFocus(null);
    Main.draw(stage);
    field.setPasswordMode(true);
    field.setPasswordCharacter('*');
    field.setText("secret");
    field.setAlignment(1);
    field.setWidth(90);
    Main.draw(stage);
    field.show("secret");

    Codes codes = new Codes(style());
    Main.note(codes.codes());
    codes.put("line\nnext");
    Main.note(codes.getText().length() + " " + codes.getCursorPosition());
    codes.appendText("\nlast");
    Main.note(codes.getText().replace('\n', '|'));

    Main.part("pages");
    stage = Main.stage();
    Page page = new Page("one two-three\nfour five six seven", style());
    page.show("made");
    page.setSize(50, 45);
    stage.addActor(page);
    stage.setKeyboardFocus(page);
    Main.draw(stage);
    page.show("drawn");
    key(page, Keys.DOWN);
    key(page, Keys.END);
    page.show("down");
    key(page, Keys.RIGHT);
    Pointers.held = Keys.SHIFT_LEFT;
    key(page, Keys.DOWN);
    key(page, Keys.DOWN);
    Main.draw(stage);
    page.show("marked");
    Pointers.held = Keys.CONTROL_LEFT;
    key(page, Keys.LEFT);
    key(page, Keys.END);
    Pointers.held = 0;
    key(page, Keys.HOME);
    page.show("home");
    type(page, "a\nb");
    Main.draw(stage);
    page.show("typed");
    press(stage, 15, Gdx.graphics.getHeight() - 30);
    page.show("pressed");
    page.setPrefRows(2);
    Main.note("" + page.getPrefHeight());
  }
}
