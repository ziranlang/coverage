package hooks;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Widget;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/** Actor, Group, Widget, WidgetGroup and Stage. */
class Actors {
  static class Named extends Actor {
    Named(String name) { setName(name); }
    @Override
    protected void positionChanged() { Main.note(getName() + " at " + getX() + " " + getY()); super.positionChanged(); }
    @Override
    protected void sizeChanged() { Main.note(getName() + " size " + getWidth() + " " + getHeight()); }
    @Override
    protected void scaleChanged() { Main.note(getName() + " scale " + getScaleX() + " " + getScaleY()); }
    @Override
    protected void rotationChanged() { Main.note(getName() + " turn " + getRotation()); }
    @Override
    protected void setStage(Stage stage) {
      Main.note(getName() + " stage " + (getStage() != null) + " to " + (stage != null));
      super.setStage(stage);
    }
    @Override
    protected void setParent(Group parent) {
      Main.note(getName() + " parent " + (getParent() != null) + " to " + (parent != null));
      super.setParent(parent);
    }
    @Override
    public void draw(Batch batch, float alpha) { Main.note(getName() + " drawn " + alpha); }
  }

  static class Crowd extends Group {
    boolean still;
    @Override
    protected void childrenChanged() { Main.note("children " + getChildren().size); super.childrenChanged(); }
    @Override
    protected Matrix4 computeTransform() {
      Matrix4 m = super.computeTransform();
      Main.note("compute " + m.val[Matrix4.M03]);
      return m;
    }
    @Override
    protected void applyTransform(Batch batch, Matrix4 m) { Main.note("apply"); if (!still) super.applyTransform(batch, m); }
    @Override
    protected void resetTransform(Batch batch) { Main.note("reset"); if (!still) super.resetTransform(batch); }
    @Override
    protected void drawChildren(Batch batch, float alpha) { Main.note("all"); super.drawChildren(batch, alpha * 0.5f); }
  }

  static class Sized extends Widget {
    @Override
    protected void sizeChanged() { Main.note("widget " + getWidth()); super.sizeChanged(); }
    @Override
    public void layout() { Main.note("laid out"); }
    @Override
    public void invalidate() { Main.note("invalid " + needsLayout()); super.invalidate(); }
  }

  static class SizedGroup extends WidgetGroup {
    @Override
    protected void sizeChanged() { Main.note("group " + getWidth()); super.sizeChanged(); }
    @Override
    protected void childrenChanged() { Main.note("members " + getChildren().size); super.childrenChanged(); }
    @Override
    public void invalidateHierarchy() { Main.note("hierarchy"); super.invalidateHierarchy(); }
  }

  static class Board extends Stage {
    Board() { super(new ScreenViewport(), Main.paper); }
    @Override
    protected void actorRemoved(Actor actor) { Main.note("removed " + actor.getName()); super.actorRemoved(actor); }
    @Override
    protected boolean isInsideViewport(int x, int y) {
      boolean inside = super.isInsideViewport(x, y);
      Main.note("inside " + x + " " + y + " " + inside);
      return inside;
    }
  }

  static void run() {
    Main.part("actors");
    Named a = new Named("a"), b = new Named("b");
    a.setPosition(3, 4); a.setPosition(3, 4); a.setX(3); a.setX(5); a.setY(6); a.moveBy(1, 0); a.moveBy(0, 0);
    a.setSize(7, 8); a.setSize(7, 8); a.setWidth(9); a.setHeight(8); a.setHeight(10); a.sizeBy(1); a.sizeBy(0, 2);
    a.setBounds(7, 6, 10, 13); a.setBounds(1, 2, 10, 13); a.setBounds(1, 2, 3, 4);
    a.setScale(2); a.setScale(2); a.setScale(2, 3); a.setScaleX(4); a.setScaleY(3); a.setScaleY(5); a.scaleBy(1); a.scaleBy(0, 1);
    a.setRotation(10); a.setRotation(10); a.rotateBy(5); a.rotateBy(0); a.setPosition(20, 21, 1); a.setScale(1); a.setRotation(0);
    Main.part("groups");
    Crowd crowd = new Crowd();
    crowd.setPosition(10, 2);
    crowd.addActor(a); crowd.addActorAt(0, b); crowd.addActor(a);
    Stage stage = Main.stage();
    stage.addActor(crowd);
    stage.draw();
    crowd.still = true;
    crowd.setScale(2);
    stage.draw();
    crowd.setTransform(false);
    stage.draw();
    crowd.removeActor(a); crowd.removeActorAt(0, true); crowd.addActor(b); crowd.clearChildren(); crowd.addActor(a);
    crowd.remove();
    stage.addActor(a);
    stage.clear();
    Main.part("widgets");
    Sized sized = new Sized();
    sized.setSize(0, 0); sized.setSize(5, 6); sized.setWidth(5); sized.setWidth(7); sized.validate(); sized.setBounds(1, 1, 7, 6);
    SizedGroup group = new SizedGroup();
    group.addActor(sized); group.setSize(20, 20); group.removeActor(sized); group.setSize(20, 20);
    Main.part("stage");
    Board board = new Board();
    Actor under = new Named("under");
    under.setBounds(0, 0, 20, 48);
    under.addListener(new InputListener() {
      @Override
      public void enter(InputEvent event, float x, float y, int pointer, Actor from) {
        Main.note("enter " + x + " " + y + " " + pointer + " " + (from == null));
      }
      @Override
      public void exit(InputEvent event, float x, float y, int pointer, Actor to) {
        Main.note("exit " + x + " " + y + " " + pointer + " " + (to == null) + " " + (to == event.getListenerActor()));
      }
    });
    board.addActor(under);
    Pointers.x = 5; Pointers.y = 6;
    board.mouseMoved(5, 6);
    board.act(0.1f);
    under.remove();
    board.act(0.1f);
    board.addActor(under);
    board.act(0.1f);
    board.touchDown(70, 6, 0, 0); board.touchDown(5, 6, 0, 0); board.touchDragged(6, 7, 0);
    board.act(0.1f);
    under.remove();
    board.touchUp(6, 7, 0, 0);
    board.act(0.1f);
    board.getRoot().addActor(new Named("late"));
    board.clear();
  }
}
