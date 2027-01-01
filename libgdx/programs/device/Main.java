package device;

import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.model.*;
import com.badlogic.gdx.graphics.g3d.utils.*;
import com.badlogic.gdx.graphics.g3d.utils.shapebuilders.*;
import com.badlogic.gdx.graphics.glutils.*;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.math.collision.*;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.actions.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.*;
import com.badlogic.gdx.utils.*;
import com.badlogic.gdx.utils.viewport.*;

/** Compares what needs a display: cameras, viewports, sprites, meshes and scrolled widgets. */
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
  static final int N = 10;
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
  static Drawable d(float w, float h) {
    BaseDrawable x = new BaseDrawable();
    x.setMinWidth(w);
    x.setMinHeight(h);
    x.setLeftWidth(value() + 10);
    x.setRightWidth(value() + 10);
    x.setTopHeight(value() + 10);
    x.setBottomHeight(value() + 10);
    return x;
  }
  static float unit() { return r.nextFloat(); }
  static void run() {
    group("camera");
    for (int i = 0; i < N; i++) {
      PerspectiveCamera c = new PerspectiveCamera(67 + value(), 800, 600);
      c.position.set(v3());
      c.lookAt(v3());
      c.rotate(value(), 0, 1, 0);
      c.rotate(v3(), value());
      c.translate(value(), value(), value());
      c.rotateAround(v3(), v3(), value());
      c.update();
      add(c.combined.val);
      add(c.invProjectionView.val);
      for (int k = 0; k < 6; k++) {
        add(c.frustum.planes[k].normal);
        add(c.frustum.planes[k].d);
      }
      add(c.project(v3(), 3, 4, 800, 600));
      add(c.unproject(v3(), 1, 2, 800, 600));
      com.badlogic.gdx.math.collision.Ray y = c.getPickRay(value() * 30, value() * 20);
      add(y.origin);
      add(y.direction);
      b.append(c.frustum.pointInFrustum(v3()))
          .append(c.frustum.sphereInFrustum(v3(), 4))
          .append(c.frustum.boundsInFrustum(v3(), v3()));
      c.normalizeUp();
      add(c.up);
      OrthographicCamera o = new OrthographicCamera(8.3f, 6.1f);
      o.zoom = 1.3f + unit();
      o.position.set(v3());
      o.rotate(value());
      o.translate(value(), value());
      o.update();
      add(o.combined.val);
      add(o.unproject(v3()));
    }
    group("viewport");
    for (int i = 0; i < N; i++) {
      float ww = Math.abs(value()) + 1, wh = Math.abs(value()) + 1;
      Viewport[] vs = {new FitViewport(ww, wh), new FillViewport(ww, wh), new StretchViewport(ww, wh),
          new ExtendViewport(ww, wh), new ExtendViewport(ww, wh, ww * 1.5f, wh * 1.4f), new ScreenViewport()};
      for (Viewport v : vs) {
        int sw = 100 + r.nextInt(900), sh = 100 + r.nextInt(900);
        if (v instanceof ScreenViewport) ((ScreenViewport) v).setUnitsPerPixel(unit());
        v.update(sw, sh, r.nextBoolean());
        add(v.getWorldWidth());
        add(v.getWorldHeight());
        add(v.getScreenX());
        add(v.getScreenY());
        add(v.getScreenWidth());
        add(v.getScreenHeight());
        add(v.project(v2()));
        add(v.unproject(v2()));
        add(v.toScreenCoordinates(v2(), m4()));
        add(v.getCamera().combined.val);
        Rectangle k = new Rectangle();
        v.calculateScissors(
            new Matrix4(v3(), new Quaternion(), new Vector3(1, 1, 1)), new Rectangle(1, 2, 3, 4), k);
        add(k.x);
        add(k.y);
        add(k.width);
        add(k.height);
      }
    }
    group("sprite");
    for (int i = 0; i < N; i++) {
      Sprite x = new Sprite(new Texture(64, 32, Pixmap.Format.RGBA8888));
      x.setColor(unit(), unit(), unit(), unit());
      x.setRegion(unit(), unit(), unit(), unit());
      x.setBounds(value(), value(), value(), value());
      x.setOrigin(value(), value());
      x.setScale(value(), value());
      x.setRotation(value() * 20);
      x.translate(value(), value());
      x.rotate(value());
      x.scale(value());
      add(x.getVertices());
      Rectangle k = x.getBoundingRectangle();
      add(k.x);
      add(k.width);
      x.setCenter(value(), value());
      add(x.getX());
      x.setOriginBasedPosition(value(), value());
      add(x.getY());
      x.rotate90(true);
      add(x.getVertices());
      x.setAlpha(unit());
      x.scroll(value(), value());
      add(x.getU());
      add(x.getV2());
    }
    group("mesh");
    MeshBuilder mb = new MeshBuilder();
    VertexAttributes va = new VertexAttributes(VertexAttribute.Position(), VertexAttribute.Normal(),
        VertexAttribute.ColorPacked(), VertexAttribute.TexCoords(0));
    for (int i = 0; i < 12; i++) {
      mb = new MeshBuilder();
      mb.begin(va, GL20.GL_TRIANGLES);
      mb.setColor(unit(), unit(), unit(), 1);
      if (i % 3 == 0) mb.setVertexTransform(m4());
      if (i % 4 == 1) mb.setUVRange(unit(), unit(), unit(), unit());
      float w = Math.abs(value()) + 1, h = Math.abs(value()) + 1, e = Math.abs(value()) + 1;
      switch (i) {
        case 0:
          BoxShapeBuilder.build(mb, value(), value(), value(), w, h, e);
          break;
        case 1:
          SphereShapeBuilder.build(mb, w, h, e, 7, 5);
          break;
        case 2:
          CylinderShapeBuilder.build(mb, w, h, e, 7);
          break;
        case 3:
          ConeShapeBuilder.build(mb, w, h, e, 7);
          break;
        case 4:
          CapsuleShapeBuilder.build(mb, 1.3f, 5.1f, 8);
          break;
        case 5:
          EllipseShapeBuilder.build(mb, w, 9, v3(), v3().nor());
          break;
        case 6:
          ArrowShapeBuilder.build(mb, value(), value(), value(), value(), value(), value(), 0.2f, 0.3f, 6);
          break;
        case 7:
          SphereShapeBuilder.build(mb, w, h, e, 6, 6, 10, 200, 20, 120);
          break;
        case 8:
          PatchShapeBuilder.build(mb, v3(), v3(), v3(), v3(), v3().nor(), 3, 4);
          break;
        case 9:
          EllipseShapeBuilder.build(mb, w, h, 1, 2, 9, 1, 2, 3, 0, 0, 1, 10, 290);
          break;
        case 10:
          BoxShapeBuilder.build(mb, m4());
          break;
        default:
          BoxShapeBuilder.build(mb, v3(), v3(), v3(), v3(), v3(), v3(), v3(), v3());
      }
      float[] out = new float[mb.getNumVertices() * mb.getFloatsPerVertex()];
      mb.getVertices(out, 0);
      add(out);
      short[] ids = new short[mb.getNumIndices()];
      mb.getIndices(ids, 0);
      for (short q : ids) add(q);
    }
    group("scroll");
    for (int i = 0; i < N; i++) {
      Actor in = new Actor();
      in.setSize(300 + value() * 9, 300 + value() * 9);
      ScrollPane.ScrollPaneStyle st =
          new ScrollPane.ScrollPaneStyle(d(5, 6), d(7, 8), d(9, 5), d(8, 7), d(4, 6));
      ScrollPane sp = new ScrollPane(in, st);
      sp.setSize(100 + value(), 90 + value());
      sp.setFadeScrollBars(r.nextBoolean());
      sp.setScrollBarPositions(r.nextBoolean(), r.nextBoolean());
      sp.layout();
      sp.setScrollX(Math.abs(value() * 7));
      sp.setScrollY(Math.abs(value() * 7));
      sp.act(0.13f);
      add(sp.getVisualScrollX());
      add(sp.getMaxX());
      add(sp.getMaxY());
      sp.fling(1, value() * 50, value() * 50);
      for (int k = 0; k < 4; k++) {
        sp.act(unit() * 0.2f);
        add(sp.getScrollX());
        add(sp.getVisualScrollY());
        add(sp.getVelocityX());
        add(sp.getScrollPercentY());
        add(in.getX());
        add(in.getY());
      }
      sp.scrollTo(value() * 9, value() * 9, 30, 20, true, false);
      add(sp.getScrollX());
      add(sp.getPrefWidth());
      add(sp.getScrollBarHeight());
    }
    group("bars");
    for (int i = 0; i < N; i++) {
      ProgressBar.ProgressBarStyle st = new ProgressBar.ProgressBarStyle(d(20, 21), d(7, 8));
      ProgressBar pb = new ProgressBar(value() - 10, value() + 10.5f, 0.1f + unit(), i % 2 == 0, st);
      pb.setAnimateDuration(0.5f);
      pb.setAnimateInterpolation(Interpolation.pow2);
      pb.setVisualInterpolation(Interpolation.sine);
      pb.setValue(value());
      pb.act(0.11f);
      add(pb.getValue());
      add(pb.getVisualValue());
      add(pb.getPercent());
      add(pb.getVisualPercent());
      add(pb.getPrefWidth());
      add(pb.getPrefHeight());
      Slider sl = new Slider(
          value() - 10, value() + 10.5f, 0.1f + unit(), false, new Slider.SliderStyle(d(20, 21), d(7, 8)));
      sl.setSnapToValues(0.7f, value(), value());
      sl.setValue(value());
      add(sl.getValue());
      SplitPane pn =
          new SplitPane(new Actor(), new Actor(), i % 2 == 0, new SplitPane.SplitPaneStyle(d(6, 7)));
      pn.setSize(100 + value(), 90 + value());
      pn.setSplitAmount(unit());
      pn.setMinSplitAmount(unit() / 3);
      pn.layout();
      for (Actor q : pn.getChildren()) {
        add(q.getX());
        add(q.getY());
        add(q.getWidth());
        add(q.getHeight());
      }
      add(pn.getSplitAmount());
      Container<Actor> co = new Container<>(new Actor());
      co.size(value() + 20, value() + 20)
          .pad(value() + 10)
          .align(r.nextBoolean() ? Align.topLeft : Align.bottomRight);
      co.setSize(70 + value(), 60 + value());
      co.fill(unit(), unit());
      co.layout();
      add(co.getActor().getX());
      add(co.getActor().getY());
      add(co.getActor().getWidth());
      add(co.getPrefWidth());
    }
    group("touchpad");
    for (int i = 0; i < N; i++) {
      Touchpad tp = new Touchpad(value() + 10, new Touchpad.TouchpadStyle(d(40, 41), d(7, 8)));
      tp.setBounds(0, 0, 90 + value(), 80 + value());
      tp.layout();
      InputEvent ev = new InputEvent();
      ev.setType(InputEvent.Type.touchDown);
      ev.setTarget(tp);
      ev.setTouchFocus(false);
      ev.setStageX(value() + 40);
      ev.setStageY(value() + 40);
      tp.fire(ev);
      add(tp.getKnobX());
      add(tp.getKnobY());
      add(tp.getKnobPercentX());
      add(tp.getPrefWidth());
    }
    group("images");
    for (int i = 0; i < N; i++) {
      Image im = new Image(d(20 + value(), 21 + value()),
          new Scaling[] {Scaling.fit, Scaling.fill, Scaling.stretch, Scaling.none}[i % 4],
          new int[] {Align.center, Align.topLeft, Align.bottomRight}[i % 3]);
      im.setSize(50 + value(), 60 + value());
      im.layout();
      add(im.getImageX());
      add(im.getImageY());
      add(im.getImageWidth());
      add(im.getImageHeight());
      add(im.getPrefWidth());
    }
  }
  public static void main(String[] s) {
    com.badlogic.gdx.utils.GdxNativesLoader.load();
    com.badlogic.gdx.Gdx.files = new Fi();
    com.badlogic.gdx.Gdx.app = new App();
    com.badlogic.gdx.Gdx.graphics = new Screen();
    com.badlogic.gdx.Gdx.gl = com.badlogic.gdx.Gdx.gl20 = new Gl();
    run();
    group("");
  }
}
