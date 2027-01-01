package hooks;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.SplitPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ActorGestureListener;

/** ScrollPane, SplitPane and Table. */
class Panes {
  static class Scroll extends ScrollPane {
    Scroll(Actor actor, ScrollPaneStyle style) { super(actor, style); }
    @Override
    protected void addCaptureListener() { Main.note("capture"); super.addCaptureListener(); }
    @Override
    protected ActorGestureListener getFlickScrollListener() { Main.note("flick"); return super.getFlickScrollListener(); }
    @Override
    protected void addScrollListener() { Main.note("wheel"); super.addScrollListener(); }
    @Override
    protected void drawScrollBars(Batch batch, float r, float g, float b, float a) {
      Main.note("bars " + r + " " + g + " " + b + " " + a);
      super.drawScrollBars(batch, r, g, b, a);
    }
    @Override
    protected void scrollX(float pixels) { Main.note("x " + pixels); super.scrollX(pixels); }
    @Override
    protected void scrollY(float pixels) { Main.note("y " + pixels); super.scrollY(pixels); }
    @Override
    protected void visualScrollX(float pixels) { Main.note("seen x " + pixels); super.visualScrollX(pixels); }
    @Override
    protected void visualScrollY(float pixels) { Main.note("seen y " + pixels); super.visualScrollY(pixels); }
    @Override
    protected float getMouseWheelX() { Main.note("step x"); return super.getMouseWheelX(); }
    @Override
    protected float getMouseWheelY() { Main.note("step y"); return super.getMouseWheelY() + 1; }
    @Override
    protected float smoothScroll(float difference, float delta) {
      Main.note("smooth " + difference);
      return super.smoothScroll(difference, delta) / 2;
    }
    @Override
    public void fling(float time, float x, float y) { Main.note("fling " + time + " " + x + " " + y); super.fling(time, x, y); }
  }

  static class Split extends SplitPane {
    Split(Actor a, Actor b, SplitPaneStyle style) { super(a, b, false, style); }
    @Override
    protected void clampSplitAmount() { super.clampSplitAmount(); Main.note("split " + getSplitAmount()); }
  }

  static class Sheet extends Table {
    @Override
    protected void drawBackground(Batch batch, float alpha, float x, float y) {
      Main.note("sheet " + alpha + " " + x + " " + y);
      super.drawBackground(batch, alpha, x, y);
    }
  }

  static Actor area(String name, float width, float height) {
    Actor actor = new Actors.Named(name);
    Main.quiet[0] = true;
    actor.setSize(width, height);
    Main.quiet[0] = false;
    return actor;
  }

  static void run() {
    Main.part("scroll panes");
    ScrollPane.ScrollPaneStyle style = new ScrollPane.ScrollPaneStyle(new Box("ground", 9, 9, 1), new Box("h", 5, 3, 0),
        new Box("h knob", 5, 3, 0), new Box("v", 3, 5, 0), new Box("v knob", 3, 5, 0));
    style.corner = new Box("corner", 3, 3, 0);
    Scroll pane = new Scroll(area("big", 200, 150), style);
    pane.setSize(50, 40);
    Stage stage = Main.stage();
    stage.addActor(pane);
    Main.draw(stage);
    Pointers.time = 1000000000L;
    stage.setScrollFocus(pane);
    stage.scrolled(0, 1);
    Main.draw(stage); Main.draw(stage);
    stage.touchDown(20, 20, 0, 0);
    Pointers.time += 20000000L;
    stage.touchDragged(50, 20, 0);
    Pointers.time += 20000000L;
    stage.touchDragged(5, 30, 0);
    System.out.println(pane.isPanning() + " " + pane.isDragging() + " " + pane.getScrollX() + " " + pane.getScrollY());
    Main.draw(stage);
    Pointers.time += 20000000L;
    stage.touchUp(2, 31, 0, 0);
    System.out.println(pane.isPanning() + " " + pane.isFlinging() + " " + pane.getVelocityX() + " " + pane.getVelocityY());
    for (int i = 0; i < 12; i++) stage.act(0.125f);
    stage.draw();
    pane.setScrollPercentX(0.5f);
    pane.scrollTo(150, 10, 5, 5);
    pane.setSmoothScrolling(false);
    Main.draw(stage);
    stage.touchDown(20, 44, 0, 0); stage.touchDragged(24, 44, 0);
    System.out.println(pane.isDragging() + " " + pane.getScrollX());
    stage.touchUp(24, 44, 0, 0);
    Main.part("split panes");
    Split split = new Split(area("left", 20, 20), area("right", 20, 20), new SplitPane.SplitPaneStyle(new Box("handle", 4, 4, 0)));
    split.setSize(44, 20);
    split.setMinSplitAmount(0.25f);
    stage = Main.stage();
    stage.addActor(split);
    Main.draw(stage);
    split.setSplitAmount(0.1f);
    Main.draw(stage);
    Main.part("tables");
    Sheet sheet = new Sheet();
    sheet.setBounds(3, 4, 30, 30);
    sheet.add(area("cell", 10, 10));
    stage = Main.stage();
    stage.addActor(sheet);
    Main.draw(stage);
    sheet.setBackground(new Box("cloth", 5, 5, 1));
    sheet.setTransform(true);
    Main.draw(stage);
    sheet.setTransform(false); sheet.setClip(true); sheet.getColor().a = 0.5f;
    Main.draw(stage);
  }
}
