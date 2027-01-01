package innerImports;

import innerImports.Outer.Part;
import innerImports.Outer.Part.Deep;
import innerImports.Outer.Face;
import innerImports.Outer.Face.Hit;
import innerImports.Outer.Way;
public class Main implements Face {
  Part part = new Part();
  Part[] parts = { new Part(), part };
  @Override public int look(Hit h) { return h.n + 1; }
  static class Sub extends Part { int y = x + 1; }
  static String name(Way w) { switch (w) { case UP: return "up!"; default: return "other " + w; } }
  public static void main(String[] a) {
    Main m = new Main();
    Object o = m.part;
    System.out.println(m.part.x + " " + m.parts.length + " " + Part.made + " " + new Deep().s);
    System.out.println(m.look(new Hit()) + " " + new Sub().y + " " + (o instanceof Part) + " " + ((Part)o).x);
    System.out.println(name(Way.UP) + " " + name(Way.DOWN) + " " + Way.valueOf("UP").ordinal() + " " + Way.values().length);
    Face f = h -> h.n * 2;
    System.out.println(f.look(new Hit()) + " " + Part.class.getSimpleName());
  }
}
