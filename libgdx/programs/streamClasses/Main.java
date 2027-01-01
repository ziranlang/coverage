package streamClasses;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.*;
import com.badlogic.gdx.utils.DataInput;
import com.badlogic.gdx.utils.DataOutput;
import java.io.*;
public class Main {
  public static void main(String[] a) throws Exception {
    StringWriter target = new StringWriter();
    JsonWriter json = new JsonWriter(target);
    System.out.println(json.getWriter() == target);
    json.array().value(1).value("a").pop();
    json.append('x').append("yz").append("abcd", 1, 3);
    json.flush();
    System.out.println(target);
    Json j = new Json();
    j.setWriter(target);
    j.writeObjectStart();
    j.writeValue("k", 1);
    j.writeObjectEnd();
    j.toJson("t", target);
    System.out.println(target);
    PrintWriter p = new PrintWriter(System.out);
    new XmlWriter(p).element("a").attribute("b", 1).pop();
    p.flush();
    System.out.println();
    ObjectMap<String, String> m = new ObjectMap<>();
    m.put("q", "r");
    PropertiesUtils.store(m, target, null);
    PropertiesUtils.load(m, new StringReader("z=1\n"));
    System.out.println(m.size + target.toString().substring(0, 12));
    ByteArrayOutputStream bytes = new ByteArrayOutputStream();
    DataOutput d = new DataOutput(bytes);
    d.writeInt(5, true);
    d.writeString("hé");
    d.writeInt(-2);
    d.writeDouble(1.5);
    d.close();
    System.out.println(bytes.size());
    DataInput in = new DataInput(new ByteArrayInputStream(bytes.toByteArray()));
    System.out.println(in.readInt(true) + in.readString() + in.readInt() + in.readDouble());
    in.close();
    LittleEndianInputStream le =
        new LittleEndianInputStream(new ByteArrayInputStream(new byte[] {1, 0, 0, 0, 2, 0}));
    System.out.println(le.readInt() + " " + le.readShort());
    ByteArrayOutputStream copy = new ByteArrayOutputStream();
    StreamUtils.copyStream(new ByteArrayInputStream(new byte[] {5, 6}), copy);
    System.out.println(copy.size()
        + StreamUtils.copyStreamToString(new ByteArrayInputStream("text".getBytes()))
        + StreamUtils.copyStreamToByteArray(new ByteArrayInputStream(new byte[3])).length);
    FileHandle f = new FileHandle("/tmp/zx-stream-classes.bin");
    f.write(new ByteArrayInputStream(new byte[] {9, 8}), false);
    System.out.println(f.length());
    OutputStream o = f.write(true);
    o.write(3);
    StreamUtils.closeQuietly(o);
    System.out.println(f.length() + " " + f.file().length());
    System.out.println(new JsonReader().parse(new StringReader("{a:1}")).getInt("a")
        + new JsonReader().parse(new ByteArrayInputStream("[1,2]".getBytes())).size
        + new XmlReader().parse(new StringReader("<r/>")).getName());
    Writer w = f.writer(false);
    w.write("hi");
    w.append('!');
    w.close();
    BufferedReader r = f.reader(8);
    System.out.println(r.readLine() + r.read());
    Reader r2 = f.reader();
    System.out.println(r2.read());
    r2.close();
    f.delete();
    StreamUtils.OptimizedByteArrayOutputStream ob =
        new StreamUtils.OptimizedByteArrayOutputStream(4);
    ob.write(3);
    ob.write(new byte[] {1, 2});
    System.out.println(ob.size() + " " + ob.toByteArray().length);
    System.out.println(Base64Coder.encodeLines(new byte[] {1, 2, 3}).trim());
  }
}
