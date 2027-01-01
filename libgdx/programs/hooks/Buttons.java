package hooks;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.CheckBox;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.ImageButton;
import com.badlogic.gdx.scenes.scene2d.ui.ImageTextButton;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/** The five kinds of button. */
class Buttons {
  static class Plain extends Button {
    Plain(ButtonStyle style) { super(style); }
    @Override
    protected Drawable getBackgroundDrawable() { Main.note("ground " + isChecked()); return super.getBackgroundDrawable(); }
    @Override
    public void setStyle(ButtonStyle style) { Main.note("style"); super.setStyle(style); }
  }

  static class Text extends TextButton {
    Text(String text, TextButtonStyle style) { super(text, style); }
    @Override
    protected Label newLabel(String text, Label.LabelStyle style) {
      Main.note("label " + text);
      return super.newLabel(text + "!", style);
    }
    @Override
    protected Color getFontColor() { Main.note("letters"); return isChecked() ? Color.PINK : super.getFontColor(); }
  }

  static class Picture extends ImageButton {
    Picture(ImageButtonStyle style) { super(style); }
    @Override
    protected Image newImage() { Main.note("image"); Image made = super.newImage(); made.setName("made"); return made; }
    @Override
    protected Drawable getImageDrawable() { Main.note("art"); return super.getImageDrawable(); }
    @Override
    protected void updateImage() { Main.note("update"); super.updateImage(); }
  }

  static class Both extends ImageTextButton {
    Both(String text, ImageTextButtonStyle style) { super(text, style); }
    @Override
    protected Image newImage() { Main.note("image"); return super.newImage(); }
    @Override
    protected Label newLabel(String text, Label.LabelStyle style) { Main.note("label " + text); return super.newLabel(text, style); }
    @Override
    protected Drawable getImageDrawable() { Main.note("art"); return super.getImageDrawable(); }
    @Override
    protected void updateImage() { Main.note("update"); super.updateImage(); }
    @Override
    protected Color getFontColor() { Main.note("letters"); return super.getFontColor(); }
  }

  static class Check extends CheckBox {
    Check(String text, CheckBoxStyle style) { super(text, style); }
    @Override
    protected Image newImage() { Main.note("image"); return super.newImage(); }
    @Override
    protected Drawable getImageDrawable() { Main.note("art"); return super.getImageDrawable(); }
  }

  static void style(Button.ButtonStyle style) {
    style.up = new Box("up", 12, 8, 1);
    style.checked = new Box("checked", 12, 8, 1);
    style.disabled = new Box("off", 12, 8, 1);
    style.checkedOffsetX = 2;
  }

  static void show(Button button) {
    System.out.println(button.getWidth() + " " + button.getHeight() + " " + button);
    Stage stage = Main.stage();
    stage.addActor(button);
    Main.draw(stage);
    button.setChecked(true);
    Main.draw(stage);
    button.setDisabled(true);
    Main.draw(stage);
  }

  static void run() {
    Main.part("buttons");
    Button.ButtonStyle plain = new Button.ButtonStyle();
    style(plain);
    show(new Plain(plain));
    TextButton.TextButtonStyle text = new TextButton.TextButtonStyle();
    style(text);
    text.font = Main.font;
    text.fontColor = Color.WHITE;
    text.checkedFontColor = Color.BLUE;
    text.disabledFontColor = Color.GRAY;
    show(new Text("Go", text));
    ImageButton.ImageButtonStyle picture = new ImageButton.ImageButtonStyle();
    style(picture);
    picture.imageUp = new Box("sun", 9, 9, 0);
    picture.imageChecked = new Box("moon", 9, 9, 0);
    show(new Picture(picture));
    ImageTextButton.ImageTextButtonStyle both = new ImageTextButton.ImageTextButtonStyle();
    style(both);
    both.font = Main.font;
    both.checkedFontColor = Color.GREEN;
    both.imageUp = picture.imageUp;
    show(new Both("Sun", both));
    CheckBox.CheckBoxStyle check = new CheckBox.CheckBoxStyle();
    style(check);
    check.font = Main.font;
    check.checkboxOff = new Box("empty", 7, 7, 0);
    check.checkboxOn = new Box("tick", 7, 7, 0);
    show(new Check("Sure", check));
  }
}
