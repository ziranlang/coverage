package objects;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.g3d.particles.ParallelArray;
import com.badlogic.gdx.maps.MapProperties;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.*;
import com.badlogic.gdx.utils.reflect.*;
import java.io.StringWriter;
import java.util.*;

/** Numbers and characters that libGDX gets, keeps, writes and gives back as an Object. */
public class Main {
  public static class Box {
    public float f;
    public int i;
    public Object o;
    public Float g;
    public char c = '-';

    public Box() {}

    public Box(float f, Integer i) {
      this.f = f;
      this.i = i;
    }

    public String show(float a, Object b) {
      return a + "/" + b + "/" + f;
    }

    public String toString() {
      return f + " " + i + " " + o + " " + g + " " + c;
    }
  }

  interface Part {
    void run() throws Exception;
  }

  static void part(String name, Part part) {
    try {
      part.run();
    } catch (Exception e) {
      System.out.println(name + ": " + e.getClass().getSimpleName());
    }
  }

  public static void main(String[] args) {
    Object f = 3f, d = 2.0, c = 'x', l = 5L, i = 4, b = true;
    part("json", () -> {
      Json json = new Json();
      System.out.println(json.toJson(f) + json.toJson(d) + json.toJson(c) + json.toJson(l) + json.toJson(i) + json.toJson(b));
    });
    part("json map", () -> {
      OrderedMap<String, Object> m = new OrderedMap<>();
      m.put("f", 1f);
      m.put("d", d);
      m.put("c", 'y');
      m.put("i", 1);
      System.out.println(new Json(JsonWriter.OutputType.json).toJson(m) + " " + m.get("f") + m.containsValue(1f, false));
    });
    part("json list", () -> {
      Array<Object> a = new Array<>();
      a.add(1f);
      a.add(d);
      a.add("s");
      a.add(c);
      System.out.println(new Json().toJson(a) + a + a.contains(1f, false) + a.indexOf('x', false));
    });
    part("json write", () -> {
      Json json = new Json();
      StringWriter w = new StringWriter();
      json.setWriter(w);
      json.writeObjectStart();
      json.writeValue("a", f);
      json.writeValue("b", 2.5f);
      json.writeValue("c", c);
      json.writeValue("d", d, Double.class);
      json.writeObjectEnd();
      System.out.println(w);
    });
    part("json object", () -> {
      Box x = new Box(1, 2);
      x.o = 7f;
      x.g = 8f;
      x.c = 'k';
      String t = new Json().toJson(x);
      System.out.println(t);
      Box y = new Json().fromJson(Box.class, t);
      System.out.println(y);
    });
    part("json object int", () -> {
      Box x = new Box(1, 2);
      x.o = 7;
      String t = new Json().toJson(x);
      System.out.println(t);
      Box y = new Json().fromJson(Box.class, t);
      System.out.println(y);
    });
    part("writer", () -> {
      StringWriter s = new StringWriter();
      JsonWriter w = new JsonWriter(s);
      w.object().set("a", f).set("b", 2f).name("c").value(d).set("l", l).pop();
      System.out.println(s);
    });
    part("xml", () -> {
      StringWriter s = new StringWriter();
      XmlWriter w = new XmlWriter(s);
      w.element("a").attribute("f", f).attribute("g", 2f).attribute("c", c).text(d).pop();
      System.out.println(s);
    });
    part("field", () -> {
      Box x = new Box();
      ClassReflection.getField(Box.class, "f").set(x, f);
      ClassReflection.getField(Box.class, "i").set(x, i);
      ClassReflection.getField(Box.class, "o").set(x, d);
      ClassReflection.getField(Box.class, "g").set(x, 9f);
      ClassReflection.getField(Box.class, "c").set(x, c);
      System.out.println(x + " " + (x.f + 1) + (char) (x.c + 1));
      Object got = ClassReflection.getField(Box.class, "f").get(x);
      System.out.println(got + " " + (got instanceof Float) + (Float) got);
    });
    part("method", () -> {
      Box x = new Box(1, 2);
      System.out.println(ClassReflection.getMethod(Box.class, "show", float.class, Object.class).invoke(x, f, d));
      System.out.println(ClassReflection.getMethod(Box.class, "show", float.class, Object.class).invoke(x, 1f, 'c'));
    });
    part("constructor", () -> {
      System.out.println(ClassReflection.getConstructor(Box.class, float.class, Integer.class).newInstance(f, i));
      System.out.println(ClassReflection.getConstructor(Box.class, float.class, Integer.class).newInstance(1.5f, 6));
    });
    part("array", () -> {
      Object a = ArrayReflection.newInstance(float.class, 2);
      ArrayReflection.set(a, 0, f);
      ArrayReflection.set(a, 1, 2f);
      System.out.println(((float[]) a)[0] + ((float[]) a)[1]);
    });
    part("i18n", () -> {
      bundle(f, d, c, l, i, 2.5f);
    });
    part("props", () -> {
      MapProperties p = new MapProperties();
      p.put("f", 1f);
      p.put("d", d);
      p.put("i", 2);
      System.out.println(p.get("f") + " " + p.get("f", Float.class) + " " + p.get("x", 4f, Float.class));
      System.out.println("" + (p.get("f") instanceof Float) + (p.get("i") instanceof Integer) + ((Float) p.get("f") + 1) + p.get("i", Integer.class) + p.get("d"));
    });
    part("parallel", () -> {
      ParallelArray pa = new ParallelArray(4);
      ParallelArray.FloatChannel fc = pa.addChannel(new ParallelArray.ChannelDescriptor(1, float.class, 2));
      pa.addElement(f, 2f);
      pa.addElement(new Object[] {3f, 4f});
      System.out.println(fc.data[0] + fc.data[3]);
    });
    part("actor", () -> {
      Actor a = new Actor();
      a.setUserObject(1f);
      System.out.println(a.getUserObject() + " " + (a.getUserObject() instanceof Float));
      a.setUserObject(f);
      System.out.println((Float) a.getUserObject() + 1);
    });
    part("builder", () -> {
      CharArray s = new CharArray();
      s.append(f).append(d).append(c).append((Object) 2f).append(l).append(2f);
      System.out.println(s);
    });
    part("identity", () -> {
      IdentityMap<String, Object> m = new IdentityMap<>();
      m.put("a", f);
      System.out.println(m.get("a") + " " + new ObjectSet<Object>(ObjectSet.with(1f, 1, 1.0)).size);
      ArrayMap<Object, Object> q = new ArrayMap<>();
      q.put(1f, 'c');
      q.put(1, 2.0);
      System.out.println(q + " " + q.get(1f) + q.get(1));
      ObjectMap<Object, String> k = new ObjectMap<>();
      k.put(1f, "float");
      k.put(1, "int");
      k.put('a', "char");
      System.out.println(k.get(1f) + k.get(1) + k.get('a') + k.get(1.0));
    });
    part("skin", () -> {
      Skin s = new Skin();
      s.add("pad", 5f);
      s.add("size", 3, Integer.class);
      System.out.println(s.get("pad", Float.class) + " " + s.get("size", Integer.class) + s.has("pad", Float.class));
    });
    part("compare", () -> {
      Array<Comparable> a = new Array<>();
      a.add(3.0);
      a.add(1.0);
      a.sort();
      System.out.println(a);
      Array<Float> g = Array.with(3f, 1f);
      g.sort();
      System.out.println(g + " " + g.peek() + g.toString(";") + g.contains(3f, false));
      ObjectFloatMap<Object> o = new ObjectFloatMap<>();
      o.put(1f, 2f);
      System.out.println(o + " " + o.get(1f, 0) + o.get(1, 0));
    });
    part("number", () -> {
      JsonValue v = new JsonReader().parse("{a: 1.0, b: 2, c: [1.5]}");
      Object o = v.getFloat("a");
      System.out.println(o + " " + v.getDouble("a") + v.get("b").asInt());
    });
  }

  static void bundle(Object... values) {
    FileHandle folder = FileHandle.tempDirectory("bundle");
    folder.child("m.properties").writeString("a={0} {1} {2} {3} {4} {5}", false);
    for (boolean simple : new boolean[] {true, false}) {
      I18NBundle.setSimpleFormatter(simple);
      System.out.println(I18NBundle.createBundle(folder.child("m"), Locale.ENGLISH).format("a", values));
    }
    folder.deleteDirectory();
  }
}
