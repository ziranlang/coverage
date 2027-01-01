package hooks;

import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.ProgressBar;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;

/** ProgressBar and Slider. */
class Bars {
  static class Own extends ProgressBar {
    Own(float min, float max, float step, boolean up, ProgressBarStyle style) { super(min, max, step, up, style); }
    @Override
    protected Drawable getBackgroundDrawable() { Main.note("back"); return super.getBackgroundDrawable(); }
    @Override
    protected Drawable getKnobDrawable() { Main.note("knob"); return super.getKnobDrawable(); }
    @Override
    protected Drawable getKnobBeforeDrawable() { Main.note("before"); return super.getKnobBeforeDrawable(); }
    @Override
    protected Drawable getKnobAfterDrawable() { Main.note("after"); return super.getKnobAfterDrawable(); }
    @Override
    protected float round(float value) { Main.note("round " + value); return super.round(value) + 1; }
    @Override
    protected float clamp(float value) { Main.note("clamp " + value); return super.clamp(value); }
    @Override
    public float getPrefWidth() { Main.note("width " + super.getPrefWidth()); return 77; }
    String place() { return getKnobPosition() + ""; }
  }

  static class Grip extends Slider {
    Grip(float min, float max, float step, boolean up, SliderStyle style) { super(min, max, step, up, style); }
    @Override
    protected float snap(float value) { Main.note("snap " + value); return super.snap(value); }
    @Override
    protected Drawable getKnobDrawable() { Main.note("grip " + isOver() + isDragging()); return super.getKnobDrawable(); }
    @Override
    public boolean setValue(float value) { Main.note("value " + value); return super.setValue(value); }
    String place() { return getKnobPosition() + ""; }
  }

  static void fill(ProgressBar.ProgressBarStyle style) {
    style.background = new Box("bar", 20, 6, 1);
    style.disabledBackground = new Box("pale bar", 20, 6, 2);
    style.knob = new Box("knob", 4, 5, 0);
    style.disabledKnob = new Box("pale knob", 4, 5, 0);
    style.knobBefore = new Box("before", 2, 3, 0);
    style.knobAfter = new Box("after", 2, 3, 0);
  }

  static void run() {
    Main.part("bars");
    ProgressBar.ProgressBarStyle style = new ProgressBar.ProgressBarStyle();
    fill(style);
    Own bar = new Own(0, 10, 2, false, style);
    System.out.println(bar.getWidth() + " " + bar.getHeight());
    bar.setAnimateDuration(0.5f);
    Stage stage = Main.stage();
    stage.addActor(bar);
    System.out.println(bar.setValue(4.4f) + " " + bar.getValue() + " " + bar.setValue(30) + " " + bar.getValue());
    Main.draw(stage);
    System.out.println(bar.place());
    bar.setDisabled(true); bar.setRange(0, 5);
    Main.draw(stage);
    System.out.println(bar.place() + " " + bar.getVisualPercent());
    Main.part("sliders");
    Slider.SliderStyle slides = new Slider.SliderStyle();
    fill(slides);
    slides.knobOver = new Box("over", 4, 5, 0);
    slides.knobDown = new Box("down", 4, 5, 0);
    for (int up = 0; up < 2; up++) {
      Grip grip = new Grip(0, 10, 0.5f, up == 1, slides);
      grip.setSnapToValues(0.6f, 2, 5);
      grip.setVisualInterpolation(Interpolation.pow2);
      grip.setSize(40, 40);
      Stage two = Main.stage();
      two.addActor(grip);
      Pointers.x = 12; Pointers.y = 30;
      two.mouseMoved(12, 30);
      Main.draw(two);
      two.touchDown(12, 30, 0, 0); two.touchDragged(13, 21, 0); two.touchDragged(18, 20, 0); Main.draw(two);
      System.out.println(grip.place() + " " + grip.getValue());
      two.touchDragged(60, 47, 0); two.touchUp(60, 47, 0, 0);
      Main.draw(two);
      System.out.println(grip.place() + " " + grip.getValue());
      grip.setVisualPercent(0.25f);
    }
  }
}
