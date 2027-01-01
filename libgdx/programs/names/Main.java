package names;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.actions.MoveToAction;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Pool;

/** Methods of a program named like fields of the libGDX class below them. */
public class Main {
    static class Player extends Actor {
        private float x = 50;
        int width = 3;
        String name = "me";

        float x() { return x; }
        float y() { return getY() + 1; }
        int width() { return width; }
        String parent() { return "no parent"; }
        String name() { return name + "/" + getName(); }
        Object stage() { return stage(1); }
        Object stage(int n) { return n + " " + getStage(); }
        int listeners() { return getListeners().size; }
        float rotation(float more) { return getRotation() + more; }
        static String color() { return "static"; }
    }

    /** Overrides own methods and passes on to them. */
    static class Hero extends Player {
        @Override float x() { return super.x() * 2; }
        @Override Object stage(int n) { return "hero " + super.stage(n + 1); }
        int children() { return 4; }
    }

    static class Team extends Group {
        int children() { return getChildren().size; }
        boolean transform() { return isTransform(); }
    }

    static class Walk extends MoveToAction {
        float time() { return getTime(); }
        float duration() { return getDuration(); }
        boolean complete() { return isComplete(); }
        float startX() { return 12; }
        float endX() { return getX(); }
    }

    static class Names extends Array<String> {
        int size() { return size; }
        String items() { return String.join("+", this); }
        boolean ordered() { return !ordered; }
    }

    static class Point extends Vector2 {
        Point(float x, float y) { super(x, y); }
        float x() { return x; }
        float y() { return y; }
    }

    static class Box extends Rectangle {
        float width() { return width; }
        Box width(float value) { width = value; return this; }
    }

    static class Names2 extends Pool<String> {
        int made;
        protected String newObject() { return "s" + made++; }
        int freeObjects() { return getFree(); }
    }

    static class Board extends WidgetGroup {
        int layouts;
        String layoutEnabled() { return "always"; }
        float width(int column) { return getPrefWidth() + column; }
        public float getPrefWidth() { return 30; }
        public void layout() { layouts++; }
    }

    static class Film extends Animation<String> {
        Film() { super(0.5f, "a", "b", "c"); }
        float frameDuration() { return getFrameDuration(); }
        int keyFrames() { return getKeyFrames().length; }
    }

    static class Ship extends Sprite {
        float x() { return getX(); }
        float originX() { return getOriginX(); }
        String color() { return getColor().toString(); }
        float rotation() { return getRotation(); }
    }

    public static void main(String[] args) {
        Player p = new Player();
        p.setX(4);
        p.setY(5);
        p.setWidth(10);
        p.setName("other");
        p.rotateBy(30);
        System.out.println(p.x() + " " + p.getX() + " " + p.y() + " " + p.width() + " " + p.getWidth() + " " + p.parent()
            + " " + p.getParent() + " " + p.name() + " " + p.stage() + " " + p.listeners() + " " + p.rotation(2) + " "
            + Player.color());
        Team team = new Team();
        Hero hero = new Hero();
        team.addActor(p);
        team.addActor(hero);
        Player seen = hero;
        System.out.println(seen.x() + " " + seen.stage() + " " + hero.children() + " " + team.children() + " "
            + team.transform() + " " + (p.getParent() == team) + " " + p.parent() + " " + team);
        Walk walk = new Walk();
        walk.setPosition(20, 30);
        walk.setDuration(2);
        p.addAction(walk);
        p.act(1);
        System.out.println(p.getX() + " " + walk.time() + " " + walk.duration() + " " + walk.complete() + " " + walk.startX()
            + " " + walk.endX());
        Names names = new Names();
        names.add("b");
        names.add("a");
        names.sort();
        System.out.println(names.size() + " " + names.items() + " " + names.ordered() + " " + names);
        Point point = new Point(3, 4);
        point.add(1, 1);
        System.out.println(point.x() + " " + point.y() + " " + point.len2() + " " + point);
        System.out.println(new Box().width(7).width() + " " + new Box().width(8));
        Names2 pool = new Names2();
        String first = pool.obtain();
        pool.obtain();
        pool.free(first);
        System.out.println(pool.freeObjects() + " " + pool.obtain() + " " + pool.made);
        Board board = new Board();
        board.setLayoutEnabled(false);
        board.validate();
        board.setLayoutEnabled(true);
        board.pack();
        System.out.println(board.layoutEnabled() + " " + board.width(2) + " " + board.needsLayout() + " " + board.layouts
            + " " + board.getWidth());
        Film film = new Film();
        System.out.println(film.frameDuration() + " " + film.keyFrames() + " " + film.getKeyFrame(0.6f));
        Ship ship = new Ship();
        ship.setBounds(1, 2, 30, 40);
        ship.setOrigin(5, 6);
        ship.rotate(45);
        System.out.println(ship.x() + " " + ship.originX() + " " + ship.color() + " " + ship.rotation());
    }
}
