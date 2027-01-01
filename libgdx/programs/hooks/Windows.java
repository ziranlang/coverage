package hooks;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Window;

/** Window and Dialog. */
class Windows {
  static class Own extends Window {
    Own(String title, WindowStyle style) { super(title, style); }
    @Override
    protected Label newLabel(String text, Label.LabelStyle style) { Main.note("title " + text); return super.newLabel("~" + text, style); }
    @Override
    protected void drawStageBackground(Batch batch, float alpha, float x, float y, float width, float height) {
      Main.note("stage " + x + " " + y + " " + width + " " + height);
      super.drawStageBackground(batch, alpha, x, y, width, height);
    }
    @Override
    protected void drawBackground(Batch batch, float alpha, float x, float y) {
      Main.note("window " + x + " " + y);
      super.drawBackground(batch, alpha, x, y);
    }
    String state() { return edge + " " + dragging; }
  }

  static class Ask extends Dialog {
    Ask(String title, WindowStyle style) { super(title, style); }
    @Override
    protected void setStage(Stage stage) { Main.note("dialog " + (stage != null)); super.setStage(stage); }
    @Override
    protected void result(Object object) { Main.note("result " + object); }
  }

  static void run() {
    Main.part("windows");
    Window.WindowStyle style = new Window.WindowStyle(Main.font, Color.WHITE, new Box("frame", 20, 20, 8));
    style.stageBackground = new Box("dark", 5, 5, 0);
    Own window = new Own("Hi", style);
    window.setBounds(5, 5, 40, 36);
    window.setResizable(true);
    Stage stage = Main.stage();
    stage.addActor(window);
    Main.draw(stage);
    stage.touchDown(20, 9, 0, 0);
    System.out.println(window.state());
    stage.touchDragged(22, 11, 0); stage.touchUp(22, 11, 0, 0);
    System.out.println(window.state() + " " + window.getX() + " " + window.getY());
    stage.touchDown(38, 30, 0, 0);
    System.out.println(window.state());
    stage.touchUp(38, 30, 0, 0);
    Main.part("dialogs");
    Ask ask = new Ask("Sure", style);
    Main.quiet[0] = true;
    ask.button(new com.badlogic.gdx.scenes.scene2d.ui.Button(new Box("yes", 9, 9, 1)), "yes");
    Main.quiet[0] = false;
    ask.show(stage);
    ask.hide(null);
    System.out.println(ask.hasParent());
  }
}
