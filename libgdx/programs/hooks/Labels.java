package hooks;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFontCache;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextTooltip;
import com.badlogic.gdx.scenes.scene2d.ui.TooltipManager;

/** Label and the label of a TextTooltip. */
class Labels {
  static class Measured extends Label {
    Measured(CharSequence text, LabelStyle style) { super(text, style); }
    @Override
    protected void computePrefSize(GlyphLayout layout) {
      super.computePrefSize(layout);
      Main.note("measured " + layout.width + " " + layout.height);
    }
    @Override
    public void setStyle(LabelStyle style) { Main.note("style"); super.setStyle(style); }
    BitmapFontCache cache() { return getBitmapFontCache(); }
  }

  static class Tip extends TextTooltip {
    Tip(String text, TextTooltipStyle style) { super(text, new TooltipManager(), style); }
    @Override
    protected Label newLabel(String text, Label.LabelStyle style) { Main.note("tip " + text); return super.newLabel(text + "?", style); }
  }

  static Label.LabelStyle style() {
    Label.LabelStyle style = new Label.LabelStyle(Main.font, Color.WHITE);
    style.background = new Box("paper", 10, 10, 2);
    return style;
  }

  static void run() {
    Main.part("labels");
    Measured label = new Measured("one two", style());
    System.out.println(label.getWidth() + " " + label.getHeight() + " " + (label.cache() == label.cache()) + " "
        + label.cache().getFont().getLineHeight());
    Stage stage = Main.stage();
    stage.addActor(label);
    label.setWrap(true);
    label.setWidth(25);
    Main.draw(stage);
    label.setFontScale(2);
    label.setText("three");
    Main.draw(stage);
    System.out.println(label.getPrefWidth() + " " + label.getPrefHeight() + " " + label.cache().getLayouts().size);
    TextTooltip.TextTooltipStyle style = new TextTooltip.TextTooltipStyle();
    style.label = style();
    Tip tip = new Tip("help", style);
    System.out.println(tip.getActor().getText());
  }
}
