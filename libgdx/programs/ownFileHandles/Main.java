package ownFileHandles;

import com.badlogic.gdx.assets.loaders.*;
import com.badlogic.gdx.files.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.utils.*;
import java.io.*;
import java.util.*;
public class Main {
  static class Memory extends FileHandle {
    final Map<String, byte[]> all;
    final String name;
    Memory(Map<String, byte[]> all, String name) {
      super(new File(name));
      this.all = all;
      this.name = name;
    }
    @Override
    public InputStream read() {
      byte[] b = all.get(name);
      if (b == null)
        throw new GdxRuntimeException("File not found: " + name);
      System.out.println("read " + name);
      return new ByteArrayInputStream(b);
    }
    @Override
    public OutputStream write(boolean append) {
      return new ByteArrayOutputStream() {
        public void close() throws IOException {
          super.close();
          all.put(name, toByteArray());
        }
      };
    }
    @Override
    public FileHandle child(String n) {
      return new Memory(all, name + "/" + n);
    }
    @Override
    public boolean exists() {
      return all.containsKey(name);
    }
    @Override
    public long length() {
      return exists() ? all.get(name).length : 0;
    }
    FileHandle sub() {
      return child("sub");
    }
    String whole() {
      return readString() + path() + file;
    }
  }
  static class Upper extends JsonWriter {
    Upper(Writer w) {
      super(w);
    }
    @Override
    public void write(char[] c, int o, int n) throws IOException {
      super.write(new String(c, o, n).toUpperCase().toCharArray(), o, n);
    }
    Writer inner() {
      return getWriter();
    }
  }
  public static void main(String[] a) throws Exception {
    Map<String, byte[]> all = new TreeMap<>();
    Memory m = new Memory(all, "m");
    put(m, "{x:[1,2],name:hé}".getBytes("UTF-8"));
    System.out.println(all.keySet() + " " + all.get("m").length + m.readString("UTF-8"));
    System.out.println(
        new JsonReader().parse(m).get("x").size + " " + m.whole() + " " + m.length());
    m.writeBytes(new byte[] {1, 2, 3}, false);
    m.write(new ByteArrayInputStream(new byte[] {4, 5}), false);
    System.out.println(m.readBytes().length);
    put(m.child("k"), "a=b\nc=d".getBytes());
    ObjectMap<String, String> p = new ObjectMap<>();
    PropertiesUtils.load(p, m.child("k").reader());
    System.out.println(p.get("c") + m.sub().name());
    BufferedReader r = m.child("k").reader(16);
    System.out.println(r.readLine() + r.readLine() + r.readLine());
    FileHandle plain = m.child("k");
    InputStream in = plain.read();
    System.out.println(
        in.read() + " " + in.available() + " " + (in instanceof ByteArrayInputStream));
    try {
      m.child("none").readString();
    } catch (GdxRuntimeException e) {
      System.out.println(e.getMessage());
    }
    m.child("copy").write(new ByteArrayInputStream(new byte[] {7}), false);
    System.out.println(all.get("m/copy")[0]);
    m.child("k").copyTo(m.child("k2"));
    System.out.println(all.keySet());
    StringWriter s = new StringWriter();
    Upper u = new Upper(s);
    u.write("abc".toCharArray(), 0, 3);
    u.object().set("k", "v").pop();
    u.flush();
    System.out.println(s + " " + (u.inner() == s));
    Json j = new Json();
    j.setOutputType(JsonWriter.OutputType.json);
    System.out.println(j.toJson(new int[] {1, 2}));
    XmlReader.Element e = new XmlReader().parse(
        m.child("x") instanceof Memory ? put(m.child("x"), "<a b='1'/>".getBytes()) : null);
    System.out.println(e.getAttribute("b"));
  }
  static FileHandle put(FileHandle f, byte[] b) throws IOException {
    OutputStream o = f.write(false);
    o.write(b);
    o.close();
    return f;
  }
}
