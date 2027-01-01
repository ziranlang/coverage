package nested;

import com.badlogic.gdx.files.*;
import com.badlogic.gdx.graphics.g3d.particles.influencers.*;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.math.collision.*;
import com.badlogic.gdx.utils.*;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;

/** Extends and implements nested classes of libGDX and writes the names of classes in full. */
public class Main {
  static void p(Object o) { System.out.println(o); }
  static class Push extends DynamicsModifier.Strength { public int n; @Override public void update() { n++; } @Override public Push copy() { return new Push(); } }
  static class Turn extends DynamicsModifier.Angular { public int n = 2; public Turn() { super(); thetaValue.setHigh(4); } @Override public void update() { n++; } @Override public Turn copy() { return new Turn(); } }
  static class Wind extends DynamicsModifier.BrownianAcceleration { float k = 2; Wind(float k) { this.k = k; strengthValue.setHigh(k); } Wind(Wind w) { super(w); k = w.k; } @Override public Wind copy() { return new Wind(this); } }
  static class Ball implements Octree.Collider<Vector3> {
    public boolean intersects(BoundingBox b, Vector3 v) { return b.contains(v); }
    public boolean intersects(Frustum f, Vector3 v) { return f.pointInFrustum(v); }
    public float intersects(Ray r, Vector3 v) { return v.dst(r.origin); }
  }
  static void t(int k) {
    Array<String> a = new Array<>();
    try { if (k == 0) a.get(3); if (k == 1) a.first(); if (k == 2) throw new com.badlogic.gdx.utils.GdxRuntimeException("own"); if (k == 3) Integer.parseInt("x"); System.out.println("none"); }
    catch (com.badlogic.gdx.utils.GdxRuntimeException e) { System.out.println("gdx " + e.getMessage()); }
    catch (java.lang.IndexOutOfBoundsException | java.lang.IllegalStateException e) { System.out.println("other " + e.getClass().getSimpleName()); }
    catch (java.lang.NumberFormatException e) { System.out.println("number"); }
  }
  static void modifiers() {
    Push a = new Push();
    a.update();
    System.out.println(a.n);
    System.out.println(a.strengthValue.getLowMin() + " " + a.isGlobal);
    System.out.println(a.copy().n);
    DynamicsModifier d = a;
    d.update();
    System.out.println(a.n);
    System.out.println(d instanceof DynamicsModifier.Strength);
    System.out.println(d instanceof DynamicsModifier.Angular);
    Turn t = new Turn();
    t.update();
    System.out.println(t.n + " " + t.thetaValue.getHighMin() + " " + t.phiValue.getHighMax());
    d = t;
    System.out.println(d instanceof DynamicsModifier.Strength);
    Wind w = new Wind(3);
    Wind v = w.copy();
    w.strengthValue.setHigh(1);
    System.out.println(v.k + " " + v.strengthValue.getHighMin() + " " + (v instanceof DynamicsModifier));
  }
  static void colliders() {
    Octree.Collider<Vector3> c = new Ball();
    p(c.intersects(new BoundingBox(new Vector3(), new Vector3(1, 1, 1)), new Vector3(0.5f, 0.5f, 0.5f)));
    p(c.intersects(new Ray(new Vector3(), new Vector3(1, 0, 0)), new Vector3(3, 4, 0)) + "");
    Octree<Vector3> tree = new Octree<>(new Vector3(-9, -9, -9), new Vector3(9, 9, 9), 4, 2, c);
    for (int i = 0; i < 9; i++) tree.add(new Vector3(i, i % 3, -i));
    ObjectSet<Vector3> found = new ObjectSet<>(); tree.query(new BoundingBox(new Vector3(0, 0, -4), new Vector3(4, 4, 0)), found); p(found.size);
    Octree.Collider<String> q = new Octree.Collider<String>() {
    @Override public boolean intersects(BoundingBox b, String v) { return v.length() > 2; }
    @Override public boolean intersects(Frustum f, String v) { return false; }
    @Override public float intersects(Ray r, String v) { return v.length() / 4f; }
    };
    p(q.intersects((Frustum) null, "ab"));
    p(q.intersects(new BoundingBox(), "abc"));
    p(q.intersects(new Ray(), "abc") + "");
    Octree<String> words = new Octree<>(new Vector3(-9, -9, -9), new Vector3(9, 9, 9), 4, 2, q);
    words.add("abc");
    words.add("x");
    ObjectSet<String> out = new ObjectSet<>();
    words.query(new BoundingBox(), out);
    p(out.size);
  }
  static void mapped() {
    FileHandle f = FileHandle.tempFile("map");
    f.writeString("hello", false);
    ByteBuffer b = f.map(FileChannel.MapMode.READ_ONLY);
    System.out.println(b.remaining() + " " + (char) b.get(1));
    System.out.println(f.map().remaining());
    FileChannel.MapMode m = FileChannel.MapMode.PRIVATE;
    System.out.println(f.map(m).get(0));
    System.out.println(m);
    f.delete();
  }
  public static void main(String[] args) {
    modifiers();
    colliders();
    mapped();
    for (int i = 0; i < 5; i++) t(i);
  }
}
