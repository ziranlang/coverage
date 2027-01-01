package attributes;

import com.badlogic.gdx.graphics.Camera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g3d.Attribute;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Renderable;
import com.badlogic.gdx.graphics.g3d.Shader;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.attributes.FloatAttribute;
import com.badlogic.gdx.graphics.g3d.utils.BaseShaderProvider;
import com.badlogic.gdx.graphics.g3d.utils.RenderContext;
import com.badlogic.gdx.utils.Array;

/** A material attribute and a shader provider of a program itself. */
public class Main {
  public static class Shine extends Attribute {
    public static final String Alias = "Shine";
    public static final long ID = register(Alias);
    public float value;

    protected Shine(float value) {
      super(ID);
      this.value = value;
    }
    @Override
    public Attribute copy() {
      return new Shine(value);
    }
    @Override
    protected boolean equals(Attribute other) {
      return ((Shine)other).value == value;
    }
    @Override
    public int compareTo(Attribute o) {
      if (type != o.type) return type < o.type ? -1 : 1;
      float other = ((Shine)o).value;
      return value < other ? -1 : value > other ? 1 : 0;
    }
  }

  public static class Two extends Attribute {
    public static final long First = register("first"), Second = register("second");

    public Two(long type) {
      super(type);
    }
    @Override
    public Attribute copy() {
      return new Two(type);
    }
    @Override
    public int compareTo(Attribute o) {
      return (int)(type - o.type);
    }
  }

  static class Plain implements Shader {
    static int made;
    final int number = ++made;
    @Override
    public void init() {
      System.out.println("init " + number);
    }
    @Override
    public int compareTo(Shader other) {
      return 0;
    }
    @Override
    public boolean canRender(Renderable r) {
      return ((Integer)r.userData) == number;
    }
    @Override
    public void begin(Camera camera, RenderContext context) {}
    @Override
    public void render(Renderable r) {}
    @Override
    public void end() {}
    @Override
    public void dispose() {
      System.out.println("dispose " + number);
    }
  }

  static class Provider extends BaseShaderProvider {
    @Override
    protected Shader createShader(Renderable r) {
      return new Plain();
    }
    int count() {
      int n = 0;
      for (Shader s : shaders) n += ((Plain)s).number;
      return n * 10 + shaders.size;
    }
  }

  static Renderable wants(int number) {
    Renderable r = new Renderable();
    r.userData = number;
    return r;
  }

  public static void main(String[] args) {
    Shine a = new Shine(0.5f), b = new Shine(0.25f);
    Two first = new Two(Two.First), second = new Two(Two.Second);
    System.out.println(Attribute.getAttributeType("Shine") == Shine.ID);
    System.out.println(Attribute.getAttributeAlias(Two.Second) + " " + a + " " + first);
    System.out.println(Two.Second / Two.First + " " + (first.hashCode() == second.hashCode()));
    System.out.println((second.hashCode() - first.hashCode()) + " " + first.equals(new Two(Two.First)));
    System.out.println(first.equals(second) + " " + first.equals(null) + " " + first.equals(first));
    Material m = new Material("one", ColorAttribute.createDiffuse(Color.RED), a, second);
    System.out.println(m.size() + " " + m.has(Shine.ID) + " " + m.has(Two.First) + " " + (m.get(Shine.ID) == a));
    System.out.println(m.get(Shine.class, Shine.ID).value + " " + (m.get(Two.class, Two.First) == null));
    Material copy = m.copy();
    System.out.println(((Shine)copy.get(Shine.ID)).value + " " + (copy.get(Shine.ID) != a) + " " + copy.same(m));
    copy.set(b);
    System.out.println(copy.size() + " " + ((Shine)copy.get(Shine.ID)).value);
    copy.remove(Shine.ID);
    System.out.println(copy.size() + " " + copy.has(Shine.ID) + " " + Long.signum(copy.compareTo(m)));
    Array<Attribute> list = new Array<Attribute>();
    list.addAll(a, b, new Shine(0.4f));
    list.sort();
    for (Attribute x : list) System.out.print(((Shine)x).value + " ");
    System.out.println(a instanceof Attribute);
    Provider p = new Provider();
    Shader one = p.getShader(wants(1)), two = p.getShader(wants(2));
    System.out.println((p.getShader(wants(1)) == one) + " " + p.count());
    Renderable given = wants(2);
    given.shader = two;
    System.out.println((p.getShader(given) == two) + " " + p.count());
    p.dispose();
    System.out.println(p.count());
  }
}
