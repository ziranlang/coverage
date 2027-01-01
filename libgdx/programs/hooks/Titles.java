package hooks;

import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.actions.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.*;

/** The texts of actors, actions and drawables, which show the names of their classes. */
class Titles {
  static class One extends Actor {}
  static class Runs extends One implements Runnable { public void run() {} }
  static class Board extends Table {}
  static class Flat extends BaseDrawable {}
  static class Slide extends MoveToAction {}
  static class Queue extends SequenceAction {}
  static class WaitAction extends Action { public boolean act(float delta) { return true; } }

  static void run() {
    Main.part("titles");
    Object[] all = {new Actor(), new Group(), new Table(), new Stack(), new Container<Actor>(),
        new HorizontalGroup(), new VerticalGroup(), new WidgetGroup(), new Widget(), new Image(),
        new One(), new Runs(), new Board(), new Flat(), new Slide(), new Queue(), new WaitAction(),
        new MoveToAction(), new SequenceAction(new DelayAction(1), new AlphaAction()),
        new BaseDrawable(), new TextureRegionDrawable(), new NinePatchDrawable(),
        new SpriteDrawable(), new TiledDrawable(), new Actor() {}, new Table() {},
        new RepeatAction(), new ParallelAction(), new AfterAction(), new TimeScaleAction(),
        new AddAction(), new LayoutAction()};
    for (Object one : all) {
      Main.note(one.toString());
    }
    Group top = new Group(), board = new Board();
    top.addActor(new One());
    top.addActor(board);
    board.addActor(new Image());
    board.addActor(new Stack());
    Main.note(top.toString());
    top.setName("top");
    Main.note(top.toString());
    board.setName("board");
    Main.note(board.toString());
  }
}
