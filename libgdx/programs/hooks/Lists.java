package hooks;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.List;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.utils.ArraySelection;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.scenes.scene2d.utils.Selection;
import com.badlogic.gdx.utils.Array;

/** List, SelectBox, its scroll pane and the two selections. */
class Lists {
  static class Rows extends List<String> {
    Rows(ListStyle style) { super(style); }
    @Override
    protected void drawBackground(Batch batch, float alpha) { Main.note("ground " + alpha); super.drawBackground(batch, alpha); }
    @Override
    protected void drawSelection(Batch batch, Drawable art, float x, float y, float width, float height) {
      Main.note("row " + (art != null) + " " + x + " " + y + " " + width + " " + height);
      if (art != null) super.drawSelection(batch, art, x, y, width, height);
    }
    @Override
    protected GlyphLayout drawItem(Batch batch, BitmapFont font, int index, String item, float x, float y, float width) {
      Main.note("item " + index + " " + item + " " + x + " " + y + " " + width);
      return super.drawItem(batch, font, index, item, x, y, width);
    }
    @Override
    public String toString(String item) { return item + "."; }
  }

  static class Choice extends SelectBox<Integer> {
    Choice(SelectBoxStyle style) { super(style); }
    @Override
    protected SelectBoxScrollPane<Integer> newScrollPane() { Main.note("pane"); return new Drop(this); }
    @Override
    protected void setStage(Stage stage) { Main.note("box " + (stage != null)); super.setStage(stage); }
    @Override
    protected Drawable getBackgroundDrawable() { Main.note("ground"); return super.getBackgroundDrawable(); }
    @Override
    protected Color getFontColor() { Main.note("letters"); return super.getFontColor(); }
    @Override
    protected GlyphLayout drawItem(Batch batch, BitmapFont font, Integer item, float x, float y, float width) {
      Main.note("item " + item + " " + x + " " + y + " " + width);
      return super.drawItem(batch, font, item, x, y, width);
    }
    @Override
    protected String toString(Integer item) { return "no. " + super.toString(item); }
    @Override
    protected void onShow(Actor pane, boolean below) { Main.note("show " + below); super.onShow(pane, below); }
    @Override
    protected void onHide(Actor pane) { Main.note("hide"); super.onHide(pane); }
  }

  static class Drop extends SelectBox.SelectBoxScrollPane<Integer> {
    Drop(SelectBox<Integer> box) { super(box); }
    @Override
    protected List<Integer> newList() { Main.note("list"); return super.newList(); }
    @Override
    protected void setStage(Stage stage) { Main.note("drop " + (stage != null)); super.setStage(stage); }
  }

  static class Picked extends ArraySelection<String> {
    Picked(Array<String> array) { super(array); }
    @Override
    protected void changed() { Main.note("changed " + size()); super.changed(); }
  }

  static List.ListStyle style() {
    List.ListStyle style = new List.ListStyle(Main.font, Color.WHITE, Color.BLACK, new Box("chosen", 6, 6, 1));
    style.background = new Box("rows", 6, 6, 2);
    style.over = new Box("over", 6, 6, 1);
    return style;
  }

  static SelectBox.SelectBoxStyle boxes() {
    SelectBox.SelectBoxStyle style = new SelectBox.SelectBoxStyle(Main.font, Color.WHITE, new Box("field", 8, 9, 1),
        new ScrollPane.ScrollPaneStyle(), style());
    style.backgroundOpen = new Box("open", 8, 9, 1);
    style.overFontColor = Color.RED;
    return style;
  }

  static void run() {
    Main.part("lists");
    Rows rows = new Rows(style());
    rows.setItems("one", "two", "three");
    rows.setSelected("two");
    rows.pack();
    System.out.println(rows.getWidth() + " " + rows.getHeight() + " " + rows.getItemHeight());
    Stage stage = Main.stage();
    stage.addActor(rows);
    Pointers.x = 5; Pointers.y = 44;
    stage.mouseMoved(5, 44);
    Main.draw(stage);
    Main.part("select boxes");
    Choice choice = new Choice(boxes());
    choice.setItems(7, 8, 9);
    choice.setSelected(8);
    choice.pack();
    choice.setPosition(2, 20);
    System.out.println(choice.getWidth() + " " + choice.getHeight() + " " + choice.getMaxSelectedPrefWidth());
    stage = Main.stage();
    stage.addActor(choice);
    Main.draw(stage);
    choice.showScrollPane();
    Main.draw(stage);
    System.out.println(choice.getScrollPane().getY() + " " + choice.getScrollPane().getHeight() + " " + choice.getList().getSelected());
    Main.draw(stage);
    choice.hideScrollPane();
    Main.draw(stage);
    Main.draw(stage);
    System.out.println(choice.getScrollPane().hasParent());
    choice.showScrollPane();
    choice.remove();
    Main.part("selections");
    Array<String> array = Array.with("a", "b", "c", "d");
    Picked picked = new Picked(array);
    picked.add("a"); picked.add("a"); picked.set("b"); picked.set("b"); picked.setMultiple(true); picked.addAll(array);
    picked.remove("d"); picked.removeAll(Array.with("a", "z")); picked.choose("a"); picked.toArray();
    Pointers.held = com.badlogic.gdx.Input.Keys.SHIFT_LEFT;
    picked.choose("c");
    Pointers.held = -1;
    System.out.println(picked + " " + picked.getLastSelected());
    array.removeValue("b", false);
    picked.validate(); picked.validate(); picked.clear(); picked.clear();
    Selection<Integer> plain = new Selection<Integer>() {
      @Override
      protected void changed() { Main.note("plain " + this + " " + getLastSelected()); }
    };
    plain.setMultiple(true); plain.setToggle(true); plain.choose(1); plain.choose(2); plain.choose(1); plain.setAll(Array.with(4, 5));
  }
}
