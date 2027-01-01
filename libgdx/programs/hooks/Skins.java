package hooks;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.InputListener;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.Container;
import com.badlogic.gdx.scenes.scene2d.ui.ParticleEffectActor;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.utils.FocusListener;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.PoolManager;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

/** Skin, ButtonGroup, the pools of Stage, Container and ParticleEffectActor. */
class Skins {
  static class Team {
    public String name;
    public int players;
    public Color color;
  }

  static class Own extends Skin {
    Own() {}
    Own(FileHandle file) { super(file); }

    @Override
    protected Json getJsonLoader(FileHandle file) {
      Main.note("loader " + file.extension());
      Json json = super.getJsonLoader(file);
      json.addClassTag("Team", Team.class);
      json.setSerializer(Integer.class, new Json.ReadOnlySerializer<Integer>() {
        @Override
        public Integer read(Json source, JsonValue value, Class type) { return value.asInt() * 2; }
      });
      json.addClassTag("Count", Integer.class);
      return json;
    }

    @Override
    public void add(String name, Object resource, Class type) {
      Main.note("add " + name);
      super.add(name, resource, type);
    }
  }

  static class Few extends ButtonGroup<Button> {
    Few() {}
    Few(Button... buttons) { super(buttons); }

    @Override
    protected boolean canCheck(Button button, boolean next) {
      boolean can = !"never".equals(button.getName()) && super.canCheck(button, next);
      Main.note("check " + button.getName() + " " + next + " " + can);
      return can;
    }
  }

  static class Scene extends Stage {
    Scene() { super(new ScreenViewport(), new Paper()); }
    PoolManager events() { return pools; }

    String free() {
      return pools.getPool(InputEvent.class).getFree() + " "
          + pools.getPool(FocusListener.FocusEvent.class).getFree();
    }
  }

  static class Crate extends Container<Actor> {
    Crate(Actor actor) { super(actor); }
    @Override
    protected void drawBackground(Batch batch, float alpha, float x, float y) {
      Main.note("crate " + alpha + " " + x + " " + y);
      super.drawBackground(batch, alpha, x + 1, y);
    }
  }

  static class Sparks extends ParticleEffectActor {
    Sparks() { super(new ParticleEffect(), false); }
    void show() { Main.note("sparks " + isRunning + " " + isRunning() + " " + lastDelta + " " + ownsEffect); }
    void stop() { isRunning = false; lastDelta = 2; }
  }

  static Button button(String name) {
    Button button = new Button(new Button.ButtonStyle());
    button.setName(name);
    return button;
  }

  static void run() {
    Main.part("skins");
    FileHandle file = FileHandle.tempFile("hooks");
    file.writeString("{Color: {red: {r: 1, a: 1}, hex: {hex: 00ff00ff}}, Team: {a: {name: ants, players: 11, "
        + "color: red}, b: {parent: a, players: 9}}, Count: {two: 2}}", false);
    for (int i = 0; i < 2; i++) {
      Own skin = i == 0 ? new Own() : new Own(file);
      if (i == 0) skin.load(file);
      Team team = skin.get("b", Team.class);
      Main.note(team.name + " " + team.players + " " + team.color + " " + skin.get("two", Integer.class)
          + " " + skin.getColor("hex"));
    }
    file.delete();

    Main.part("groups");
    Button one = button("one"), two = button("two"), never = button("never");
    Few few = new Few(one, two, never);
    one.setChecked(true);
    two.setChecked(true);
    never.setChecked(true);
    two.toggle();
    Main.note(few.getCheckedIndex() + " " + few.getAllChecked().size);
    few.uncheckAll();
    few.setMaxCheckCount(2);
    one.setChecked(true);
    one.setChecked(true);
    two.setChecked(true);
    Main.note(few.getCheckedIndex() + " " + few.getAllChecked().size);
    few = new Few();
    few.add(button("first"));
    Main.note("" + few.getChecked().getName());

    Main.part("events");
    Scene stage = new Scene();
    Main.note(stage.free());
    final InputEvent[] kept = new InputEvent[2];
    Actor actor = new Actor();
    actor.setBounds(0, 0, 200, 200);
    actor.addListener(new InputListener() {
      @Override
      public boolean keyDown(InputEvent event, int code) {
        Main.note("key " + code + " " + event.getPointer() + " " + event.getStageX() + " " + (event == kept[0]));
        kept[1] = event;
        return true;
      }
      @Override
      public boolean touchDown(InputEvent event, float x, float y, int pointer, int button) {
        Main.note("touch " + x + " " + y + " " + event.getKeyCode() + " " + event.getButton());
        kept[0] = event;
        return true;
      }
    });
    actor.addListener(new FocusListener() {
      @Override
      public void keyboardFocusChanged(FocusEvent event, Actor who, boolean focused) {
        Main.note("focus " + focused + " " + event.getRelatedActor());
      }
    });
    stage.addActor(actor);
    stage.touchDown(10, 20, 3, 1);
    Main.note(stage.free() + " " + kept[0].getTarget() + " " + kept[0].getPointer() + " " + kept[0].getButton());
    stage.setKeyboardFocus(actor);
    stage.keyDown(7);
    Main.note(stage.free() + " " + (kept[0] == kept[1]) + " " + kept[1].getKeyCode());
    stage.setKeyboardFocus(null);
    stage.touchUp(10, 20, 3, 1);
    InputEvent event = stage.events().obtain(InputEvent.class);
    Main.note(stage.free() + " " + (event == kept[1]) + " " + event.getButton() + " " + event.isHandled());

    Main.part("crates");
    Crate crate = new Crate(new Actor());
    crate.setBounds(5, 6, 30, 20);
    crate.setBackground(new Box("crate", 8, 8, 1));
    stage.clear();
    stage.addActor(crate);
    Main.draw(stage);
    crate.setClip(true);
    Main.draw(stage);

    Sparks sparks = new Sparks();
    sparks.show();
    sparks.start();
    sparks.act(0.25f);
    sparks.show();
    sparks.stop();
    sparks.show();
  }
}
