package hooks;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Tree;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
import com.badlogic.gdx.utils.Array;

/** Tree and its nodes. */
class Trees {
  static class Leaf extends Tree.Node<Leaf, String, Actor> {
    Leaf(String name, float height) { super(Panes.area(name, 20, height)); setValue(name); }
    @Override
    protected int addToTree(Tree<Leaf, String> tree, int row) {
      int rows = super.addToTree(tree, row);
      Main.note("add " + getValue() + " " + row + " " + rows);
      return rows;
    }
    @Override
    protected void removeFromTree(Tree<Leaf, String> tree, int row) {
      Main.note("take " + getValue() + " " + row);
      super.removeFromTree(tree, row);
    }
  }

  static class Own extends Tree<Leaf, String> {
    Own(TreeStyle style) { super(style); }
    @Override
    protected void drawBackground(Batch batch, float alpha) { Main.note("ground " + alpha); super.drawBackground(batch, alpha); }
    @Override
    protected float drawIcons(Batch batch, float r, float g, float b, float a, Leaf parent, Array<Leaf> nodes, float indent,
        float width) {
      Main.note("icons " + a + " " + (parent == null) + " " + nodes.size + " " + indent + " " + width);
      float last = super.drawIcons(batch, r, g, b, a, parent, nodes, indent, width);
      Main.note("last " + last);
      return last;
    }
    @Override
    protected void drawSelection(Leaf node, Drawable art, Batch batch, float x, float y, float width, float height) {
      Main.note("chosen " + node.getValue());
      super.drawSelection(node, art, batch, x, y, width, height);
    }
    @Override
    protected void drawOver(Leaf node, Drawable art, Batch batch, float x, float y, float width, float height) {
      Main.note("over " + node.getValue());
      super.drawOver(node, art, batch, x, y, width, height);
    }
    @Override
    protected void drawExpandIcon(Leaf node, Drawable art, Batch batch, float x, float y) {
      Main.note("sign " + node.getValue() + " " + x + " " + y);
      super.drawExpandIcon(node, art, batch, x, y);
    }
    @Override
    protected void drawIcon(Leaf node, Drawable art, Batch batch, float x, float y) {
      Main.note("icon " + node.getValue());
      super.drawIcon(node, art, batch, x, y);
    }
    @Override
    protected Drawable getExpandIcon(Leaf node, float x) { Main.note("which " + x); return super.getExpandIcon(node, x); }
  }

  static void run() {
    Main.part("trees");
    Tree.TreeStyle style = new Tree.TreeStyle(new Box("plus", 5, 5, 0), new Box("minus", 5, 5, 0), new Box("mark", 5, 5, 0));
    style.over = new Box("hover", 5, 5, 0);
    style.minusOver = new Box("minus over", 5, 5, 0);
    style.background = new Box("ground", 5, 5, 0);
    Own tree = new Own(style);
    Leaf a = new Leaf("a", 10), b = new Leaf("b", 12), c = new Leaf("c", 8), d = new Leaf("d", 9);
    a.add(b); b.add(c); tree.add(a); tree.add(d); a.setExpanded(true); b.setExpanded(true); a.setExpanded(false);
    a.setExpanded(true);
    b.setIcon(new Box("picture", 6, 6, 0));
    tree.pack();
    System.out.println(tree.getWidth() + " " + tree.getHeight());
    tree.getSelection().add(c);
    Stage stage = Main.stage();
    stage.addActor(tree);
    Pointers.x = 2; Pointers.y = 2;
    stage.mouseMoved(2, 48 - (int) tree.getHeight() + 4);
    Main.draw(stage);
    tree.setCullingArea(new com.badlogic.gdx.math.Rectangle(0, 25, 50, 5));
    Main.draw(stage);
    a.updateChildren(); tree.insert(0, d); d.remove(); a.remove(); tree.clearChildren();
  }
}
