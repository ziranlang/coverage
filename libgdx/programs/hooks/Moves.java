package hooks;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.*;
import com.badlogic.gdx.utils.Pool;

/** Actions that replace how libGDX begins, moves and ends them. */
class Moves {
  static class Walk extends MoveToAction {
    int steps;

    @Override
    protected void begin() {
      super.begin();
      Main.note("walk from " + getStartX() + " " + getStartY() + " " + isComplete());
    }

    @Override
    protected void update(float percent) {
      steps++;
      super.update(percent * percent);
      Main.note("walk " + percent + " to " + target.getX() + " " + actor.getY() + " " + getTime());
    }

    @Override
    protected void end() {
      Main.note("walked " + steps + " " + isComplete() + " " + getPool());
      super.end();
    }
  }

  static class Push extends MoveByAction {
    @Override
    protected void begin() { Main.note("push"); super.begin(); }
    @Override
    protected void updateRelative(float change) {
      Main.note("push by " + change);
      super.updateRelative(change / 2);
    }
    @Override
    protected void update(float percent) { super.update(percent); Main.note("at " + target.getX()); }
  }

  static class Grow extends SizeToAction {
    @Override
    protected void update(float percent) { super.update(1 - percent); Main.note("grow " + target.getWidth()); }
  }

  static class Widen extends SizeByAction {
    @Override
    protected void updateRelative(float change) { super.updateRelative(change); Main.note("widen " + target.getWidth()); }
  }

  static class Zoom extends ScaleToAction {
    @Override
    protected void begin() { target.setScale(3); super.begin(); }
    @Override
    protected void end() { Main.note("zoom " + target.getScaleX()); }
  }

  static class Stretch extends ScaleByAction {
    @Override
    protected void updateRelative(float change) { super.updateRelative(-change); Main.note("stretch " + target.getScaleY()); }
  }

  static class Turn extends RotateToAction {
    Turn() { super(true); }
    @Override
    protected void update(float percent) { super.update(percent); Main.note("turn " + target.getRotation()); }
  }

  static class Spin extends RotateByAction {
    @Override
    protected void updateRelative(float change) { super.updateRelative(change * 2); Main.note("spin " + target.getRotation()); }
  }

  static class Fade extends AlphaAction {
    @Override
    protected void begin() { super.begin(); Main.note("fade " + getColor()); }
    @Override
    protected void update(float percent) { super.update(percent); Main.note("faded " + getColor().a); }
  }

  static class Paint extends ColorAction {
    @Override
    protected void begin() { super.begin(); Main.note("paint " + getColor()); }
    @Override
    protected void update(float percent) { super.update(percent / 2); Main.note("painted " + getColor()); }
  }

  static class Count extends IntAction {
    Count() { super(2, 12, 1, Interpolation.linear); }
    @Override
    protected void begin() { super.begin(); Main.note("count " + getValue()); }
    @Override
    protected void update(float percent) { super.update(percent); Main.note("counted " + getValue()); }
  }

  static class Level extends FloatAction {
    @Override
    protected void begin() { setStart(4); super.begin(); Main.note("level " + getValue()); }
    @Override
    protected void update(float percent) { super.update(percent); Main.note("levels " + getValue()); }
    @Override
    protected void end() { setValue(9); }
  }

  static class Late extends DelayAction {
    Late() { super(0.5f); }
    @Override
    protected boolean delegate(float delta) {
      boolean done = super.delegate(delta);
      Main.note("late " + delta + " " + done + " " + getTime() + " " + (action == getAction()));
      return done;
    }
  }

  static class Slow extends TimeScaleAction {
    @Override
    protected boolean delegate(float delta) { Main.note("slow " + delta); return super.delegate(delta * 2); }
  }

  static class Again extends RepeatAction {
    @Override
    protected boolean delegate(float delta) { boolean done = super.delegate(delta); Main.note("again " + done); return done; }
  }

  static class Then extends AfterAction {
    @Override
    protected boolean delegate(float delta) { boolean done = super.delegate(delta); Main.note("then " + done); return done; }
  }

  /** The abstract classes. */
  static class Bare extends TemporalAction {
    Bare() { super(1, Interpolation.pow2); }
    @Override
    protected void update(float percent) { Main.note("bare " + percent + " " + isReverse()); }
    @Override
    protected void end() { Main.note("bare end"); }
  }

  static class Part extends RelativeTemporalAction {
    @Override
    protected void begin() { super.begin(); Main.note("part"); }
    @Override
    protected void updateRelative(float change) { Main.note("part " + change); }
  }

  static class Wrap extends DelegateAction {
    @Override
    protected boolean delegate(float delta) { Main.note("wrap " + getPool()); return action.act(delta); }
  }

  static void play(Actor actor, Action action) {
    Pool<Action> pool = new Pool<Action>() {
      @Override
      protected Action newObject() { return null; }
      @Override
      public void free(Action done) { Main.note("free " + done); super.free(done); }
      @Override
      public String toString() { return "pool"; }
    };
    action.setPool(pool);
    if (action instanceof TemporalAction) ((TemporalAction) action).setDuration(1);
    actor.addAction(action);
    for (int i = 0; i < 4; i++) {
      actor.act(0.4f);
      Main.note(action + " " + (action.getActor() != null) + " " + action.getPool());
    }
    Main.note(pool.getFree() + " " + actor.getActions().size);
  }

  static void run() {
    Main.part("actions");
    Actor actor = new Actor();
    actor.setBounds(1, 2, 30, 40);
    actor.setColor(new Color(1, 0.5f, 0.25f, 1));
    Walk walk = new Walk();
    walk.setPosition(11, 22);
    play(actor, walk);
    Push push = new Push();
    push.setAmount(8, 4);
    play(actor, push);
    Grow grow = new Grow();
    grow.setSize(100, 90);
    play(actor, grow);
    Widen widen = new Widen();
    widen.setAmount(5, 6);
    play(actor, widen);
    Zoom zoom = new Zoom();
    zoom.setScale(2);
    play(actor, zoom);
    Stretch stretch = new Stretch();
    stretch.setAmount(0.5f);
    play(actor, stretch);
    Turn turn = new Turn();
    turn.setRotation(300);
    play(actor, turn);
    Spin spin = new Spin();
    spin.setAmount(20);
    play(actor, spin);
    Fade fade = new Fade();
    fade.setAlpha(0.2f);
    play(actor, fade);
    Paint paint = new Paint();
    paint.setEndColor(Color.BLUE);
    play(actor, paint);
    play(actor, new Count());
    play(actor, new Level());
    Late late = new Late();
    late.setAction(new Count());
    play(actor, late);
    Slow slow = new Slow();
    slow.setScale(0.5f);
    slow.setAction(new Level());
    play(actor, slow);
    Again again = new Again();
    again.setCount(2);
    again.setAction(new Spin());
    play(actor, again);
    Then then = new Then();
    then.setAction(new Bare());
    actor.addAction(Actions.delay(0.6f));
    play(actor, then);
    Bare bare = new Bare();
    bare.setReverse(true);
    play(actor, bare);
    play(actor, new Part());
    Wrap wrap = new Wrap();
    wrap.setAction(new Part());
    play(actor, wrap);
    play(actor, Actions.sequence(new Bare(), new Push()));
    play(actor, Actions.parallel(new Spin(), new Zoom()));
  }
}
