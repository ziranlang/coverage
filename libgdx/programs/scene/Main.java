package scene;

import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.model.*;
import com.badlogic.gdx.graphics.g3d.utils.*;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.math.collision.*;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.actions.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.*;
import com.badlogic.gdx.utils.*;
import com.badlogic.gdx.utils.viewport.*;

/** Compares widgets, actions, tables, 3D nodes and animations bit for bit, with random values. */
public class Main {
  static RandomXS128 r = new RandomXS128(42, 77);
  static float value() { return (r.nextFloat() - 0.5f) * 20; }
  static StringBuilder b = new StringBuilder();
  static void add(float v) { b.append(' ').append(Float.floatToIntBits(v)); }
  static void add(Vector2 v) {
    add(v.x);
    add(v.y);
  }
  static void add(Vector3 v) {
    add(v.x);
    add(v.y);
    add(v.z);
  }
  static void add(Vector4 v) {
    add(v.x);
    add(v.y);
    add(v.z);
    add(v.w);
  }
  static void add(Quaternion v) {
    add(v.x);
    add(v.y);
    add(v.z);
    add(v.w);
  }
  static void add(float[] v) {
    for (float x : v) add(x);
  }
  static void group(String s) {
    System.out.println(b);
    b.setLength(0);
    b.append(s);
  }
  static Vector2 v2() { return new Vector2(value(), value()); }
  static Vector3 v3() { return new Vector3(value(), value(), value()); }
  static Vector4 v4() { return new Vector4(value(), value(), value(), value()); }
  static Quaternion q() { return new Quaternion(value(), value(), value(), value()).nor(); }
  static Matrix3 m3() {
    return new Matrix3(
        new float[] {value(), value(), value(), value(), value(), value(), value(), value(), value()});
  }
  static Matrix4 m4() {
    float[] v = new float[16];
    for (int i = 0; i < 16; i++) v[i] = value();
    return new Matrix4(v);
  }
  static Affine2 af() {
    Affine2 t = new Affine2();
    t.m00 = value();
    t.m01 = value();
    t.m02 = value();
    t.m10 = value();
    t.m11 = value();
    t.m12 = value();
    return t;
  }
  static void add(Affine2 t) {
    add(t.m00);
    add(t.m01);
    add(t.m02);
    add(t.m10);
    add(t.m11);
    add(t.m12);
  }
  static final int N = 12;
  static class Fi implements com.badlogic.gdx.Files {
    public com.badlogic.gdx.files.FileHandle getFileHandle(String p, com.badlogic.gdx.Files.FileType t) {
      return null;
    }
    public com.badlogic.gdx.files.FileHandle classpath(String p) { return null; }
    public com.badlogic.gdx.files.FileHandle internal(String p) { return null; }
    public com.badlogic.gdx.files.FileHandle external(String p) { return null; }
    public com.badlogic.gdx.files.FileHandle absolute(String p) { return null; }
    public com.badlogic.gdx.files.FileHandle local(String p) { return null; }
    public String getExternalStoragePath() { return ""; }
    public boolean isExternalStorageAvailable() { return false; }
    public String getLocalStoragePath() { return ""; }
    public boolean isLocalStorageAvailable() { return false; }
  }
  static void run() {
    group("v2.tests");
    for (int i = 0; i < N; i++) {
      Vector2 v = v2(), w = r.nextBoolean() ? new Vector2(v).scl(value()) : v2();
      b.append(v.isOnLine(w))
          .append(v.isOnLine(w, 1e-4f))
          .append(v.isCollinear(w, 1e-3f))
          .append(v.isCollinearOpposite(w, 1e-3f))
          .append(v.isPerpendicular(w, 9f))
          .append(v.hasSameDirection(w))
          .append(v.epsilonEquals(w, 2f))
          .append(v.isUnit(50f))
          .append(v.nor().isUnit(1e-7f))
          .append(v.isZero(1f));
    }
    group("v3.tests");
    for (int i = 0; i < N; i++) {
      Vector3 v = v3(), w = r.nextBoolean() ? new Vector3(v).scl(value()) : v3();
      b.append(v.isOnLine(w))
          .append(v.isOnLine(w, 1e-4f))
          .append(v.isCollinear(w, 1e-3f))
          .append(v.isCollinearOpposite(w, 1e-3f))
          .append(v.isPerpendicular(w, 9f))
          .append(v.hasSameDirection(w))
          .append(v.epsilonEquals(w, 2f))
          .append(v.isUnit(50f))
          .append(v.nor().isUnit(1e-7f))
          .append(v.isZero(1f));
    }
    group("actor");
    for (int i = 0; i < N; i++) {
      Group g = new Group(), h = new Group();
      Actor c = new Actor();
      g.addActor(h);
      h.addActor(c);
      for (Actor x : new Actor[] {g, h, c}) {
        x.setBounds(value(), value(), value(), value());
        x.setOrigin(value(), value());
        x.setRotation(r.nextInt(4) == 0 ? 0 : value() * 20);
        x.setScale(value(), value());
      }
      add(c.localToStageCoordinates(v2()));
      add(c.stageToLocalCoordinates(v2()));
      add(c.localToParentCoordinates(v2()));
      add(c.parentToLocalCoordinates(v2()));
      add(h.localToActorCoordinates(c, v2()));
      add(c.localToAscendantCoordinates(g, v2()));
      add(c.getTop());
      add(c.getRight());
      add(c.getX(Align.center));
      add(c.getY(Align.top));
      c.moveBy(value(), value());
      c.sizeBy(value());
      c.rotateBy(value());
      c.scaleBy(value());
      add(c.getX());
      add(c.getWidth());
      add(c.getRotation());
      add(c.getScaleX());
      c.setPosition(value(), value(), Align.center);
      add(c.getX());
    }
    Interpolation[] all = {Interpolation.linear, Interpolation.sine, Interpolation.exp5Out,
        Interpolation.bounce, Interpolation.swing, Interpolation.elastic, Interpolation.pow3,
        Interpolation.circleIn};
    group("actions");
    for (int i = 0; i < N; i++) {
      Actor c = new Actor();
      c.setBounds(value(), value(), value(), value());
      Interpolation m = all[i % all.length];
      c.addAction(Actions.parallel(Actions.moveTo(value(), value(), 1.3f, m),
          Actions.sizeTo(value(), value(), 0.9f, m), Actions.scaleBy(value(), value(), 1.1f, m),
          Actions.sequence(Actions.rotateBy(value() * 20, 0.7f, m), Actions.rotateTo(value() * 20, 0.4f, m)),
          Actions.color(new Color(r.nextFloat(), r.nextFloat(), r.nextFloat(), 1), 1.2f, m),
          Actions.repeat(3, Actions.moveBy(value(), value(), 0.31f, m))));
      for (int k = 0; k < 9; k++) {
        c.act(r.nextFloat() * 0.3f);
        add(c.getX());
        add(c.getY());
        add(c.getWidth());
        add(c.getScaleY());
        add(c.getRotation());
        add(c.getColor().g);
      }
    }
    group("table");
    for (int i = 0; i < N; i++) {
      Table t = new Table();
      t.setSize(300 + value(), 200 + value());
      t.pad(value() + 11).defaults().space(value() + 11);
      Actor[] c = new Actor[6];
      for (int k = 0; k < 6; k++) {
        c[k] = new Actor();
        c[k].setSize(20 + value(), 20 + value());
        com.badlogic.gdx.scenes.scene2d.ui.Cell<Actor> e = t.add(c[k]);
        if (r.nextBoolean()) e.expand();
        if (r.nextBoolean()) e.fill();
        if (r.nextBoolean()) e.uniform();
        if (r.nextBoolean()) e.pad(value() + 11);
        if (r.nextInt(3) == 0) e.align(Align.topRight);
        if (r.nextInt(4) == 0) e.width(Value.percentWidth(0.37f, t));
        if (k % 2 == 1) t.row();
      }
      t.setRound(r.nextBoolean());
      t.layout();
      for (Actor x : c) {
        add(x.getX());
        add(x.getY());
        add(x.getWidth());
        add(x.getHeight());
      }
      add(t.getPrefWidth());
      add(t.getMinHeight());
    }
    group("groups");
    for (int i = 0; i < N; i++) {
      HorizontalGroup hg = new HorizontalGroup();
      VerticalGroup vg = new VerticalGroup();
      Stack st = new Stack();
      WidgetGroup[] gs = {hg, vg, st};
      hg.space(value() + 10).pad(value() + 10).wrap(r.nextBoolean()).wrapSpace(3.3f);
      vg.space(value() + 10).fill(r.nextFloat()).pad(value() + 10);
      for (WidgetGroup g : gs) {
        for (int k = 0; k < 5; k++) {
          Actor c = new Actor();
          c.setSize(30 + value(), 30 + value());
          g.addActor(c);
        }
        g.setSize(90 + value(), 110 + value());
        g.validate();
        for (Actor c : g.getChildren()) {
          add(c.getX());
          add(c.getY());
          add(c.getWidth());
          add(c.getHeight());
        }
        add(g.getPrefWidth());
        add(g.getPrefHeight());
      }
    }
    group("scaling");
    Scaling[] sc = {Scaling.fit, Scaling.fill, Scaling.fillX, Scaling.fillY, Scaling.stretch,
        Scaling.stretchX, Scaling.contain, Scaling.none};
    for (int i = 0; i < N * 3; i++)
      add(sc[i % 8].apply(Math.abs(value()), Math.abs(value()), Math.abs(value()), Math.abs(value())));
    group("nodes");
    for (int i = 0; i < N; i++) {
      com.badlogic.gdx.graphics.g3d.model.Node o = new com.badlogic.gdx.graphics.g3d.model.Node(),
                                               c = new com.badlogic.gdx.graphics.g3d.model.Node();
      o.addChild(c);
      o.translation.set(v3());
      o.rotation.set(q());
      o.scale.set(v3());
      c.translation.set(v3());
      c.rotation.set(q());
      c.scale.set(v3());
      o.calculateTransforms(true);
      add(c.localTransform.val);
      add(c.globalTransform.val);
    }
    group("anim");
    for (int i = 0; i < 12; i++) {
      Model mo = new Model();
      com.badlogic.gdx.graphics.g3d.model.Node o = new com.badlogic.gdx.graphics.g3d.model.Node();
      o.id = "n";
      mo.nodes.add(o);
      com.badlogic.gdx.graphics.g3d.model.Animation an = new com.badlogic.gdx.graphics.g3d.model.Animation();
      an.id = "a";
      an.duration = 2;
      NodeAnimation na = new NodeAnimation();
      na.node = o;
      na.translation = new Array<>();
      na.rotation = new Array<>();
      na.scaling = new Array<>();
      for (int k = 0; k < 4; k++) {
        na.translation.add(new NodeKeyframe<Vector3>(k * 0.61f, v3()));
        na.rotation.add(new NodeKeyframe<Quaternion>(k * 0.57f, q()));
        na.scaling.add(new NodeKeyframe<Vector3>(k * 0.67f, v3()));
      }
      an.nodeAnimations.add(na);
      mo.animations.add(an);
      ModelInstance in = new ModelInstance(mo);
      AnimationController ac = new AnimationController(in);
      ac.setAnimation("a", -1, 1.3f, null);
      for (int k = 0; k < 8; k++) {
        ac.update(r.nextFloat() * 0.5f);
        add(in.nodes.first().localTransform.val);
      }
      ac.animate("a", 1, 0.7f, null, 0.5f);
      for (int k = 0; k < 5; k++) {
        ac.update(r.nextFloat() * 0.3f);
        add(in.nodes.first().globalTransform.val);
      }
    }
    group("frames");
    for (int i = 0; i < N; i++) {
      com.badlogic.gdx.graphics.g2d.Animation<String> an =
          new com.badlogic.gdx.graphics.g2d.Animation<String>(Math.abs(value()) / 30 + 0.01f,
              Array.with("a", "b", "c", "d"),
              com.badlogic.gdx.graphics.g2d.Animation.PlayMode.values()[i % 5]);
      add(an.getAnimationDuration());
      for (int k = 0; k < 6; k++)
        b.append(an.getKeyFrame(r.nextFloat() * 9)).append(an.getKeyFrameIndex(r.nextFloat() * 9));
    }
    group("bounds");
    for (int i = 0; i < N; i++) {
      OrientedBoundingBox ob =
          new OrientedBoundingBox(new BoundingBox(v3(), v3()), new Matrix4(v3(), q(), new Vector3(1, 1, 1)));
      for (Vector3 x : ob.getVertices()) add(x);
      b.append(ob.contains(v3()))
          .append(ob.intersects(new BoundingBox(v3(), v3())))
          .append(ob.intersects(new OrientedBoundingBox(
              new BoundingBox(v3(), v3()), new Matrix4(v3(), q(), new Vector3(1, 1, 1)))));
    }
    group("bools");
    for (int i = 0; i < N * 4; i++) {
      Circle c = new Circle(value(), value(), 6), d = new Circle(value(), value(), 7);
      Rectangle k = new Rectangle(value(), value(), 9, 8), l = new Rectangle(value(), value(), 9, 8);
      float[] p = {value(), value(), value(), value(), value(), value(), value(), value()};
      b.append(c.overlaps(d))
          .append(c.contains(d))
          .append(Intersector.overlaps(c, k))
          .append(k.overlaps(l))
          .append(k.contains(l))
          .append(k.contains(c))
          .append(Intersector.isPointInPolygon(p, 0, 8, value(), value()))
          .append(Intersector.isPointInTriangle(
              value(), value(), value(), value(), value(), value(), value(), value()))
          .append(Intersector.pointLineSide(value(), value(), value(), value(), value(), value()))
          .append(Intersector.intersectSegmentCircle(v2(), v2(), v2(), 20))
          .append(Intersector.intersectSegmentRectangle(v2(), v2(), k))
          .append(Intersector.intersectLinePolygon(v2(), v2(), new Polygon(p)))
          .append(Intersector.intersectSegments(
              value(), value(), value(), value(), value(), value(), value(), value(), null))
          .append(GeometryUtils.isClockwise(p, 0, 8))
          .append(GeometryUtils.colinear(value(), value(), value(), value(), value(), value()));
    }
    group("paths3");
    for (int i = 0; i < N; i++) {
      float t = r.nextFloat();
      Bezier<Vector3> z = new Bezier<Vector3>(v3(), v3(), v3(), v3());
      add(z.valueAt(new Vector3(), t));
      add(z.derivativeAt(new Vector3(), t));
      add(z.approximate(v3()));
      BSpline<Vector3> s = new BSpline<Vector3>(new Vector3[] {v3(), v3(), v3(), v3(), v3()}, 3, false);
      add(s.valueAt(new Vector3(), t));
      add(s.derivativeAt(new Vector3(), t));
      add(s.locate(v3()));
      CatmullRomSpline<Vector3> c =
          new CatmullRomSpline<Vector3>(new Vector3[] {v3(), v3(), v3(), v3(), v3()}, true);
      add(c.valueAt(new Vector3(), t));
      add(c.derivativeAt(new Vector3(), t));
      add(c.locate(v3()));
      add(c.approxLength(6));
    }
    group("dist");
    for (int i = 0; i < N; i++) {
      CumulativeDistribution<String> cd = new CumulativeDistribution<String>();
      cd.add("a", Math.abs(value()));
      cd.add("b", Math.abs(value()));
      cd.add("c", Math.abs(value()));
      cd.generateNormalized();
      b.append(cd.value(r.nextFloat()));
      add(cd.getInterval(1));
      cd.generateUniform();
      add(cd.getInterval(1));
    }
    group("noise");
    for (int i = 0; i < N; i++) {
      add(MathUtils.floor(value()));
      add(MathUtils.ceil(value()));
      add(MathUtils.round(value()));
      add(MathUtils.floorPositive(Math.abs(value())));
      add(MathUtils.nextPowerOfTwo(r.nextInt(900)));
      add(MathUtils.clamp(value(), value(), value()));
      b.append(NumberUtils.floatToIntColor(value()))
          .append(Color.rgba8888(r.nextFloat(), r.nextFloat(), r.nextFloat(), r.nextFloat()))
          .append(Color.rgb565(r.nextFloat(), r.nextFloat(), r.nextFloat()))
          .append(Color.toIntBits(r.nextInt(256), 3, 4, 5));
      add(Color.toFloatBits(r.nextFloat(), r.nextFloat(), r.nextFloat(), r.nextFloat()));
    }
  }
  public static void main(String[] s) {
    com.badlogic.gdx.Gdx.files = new Fi();
    run();
    group("");
  }
}
