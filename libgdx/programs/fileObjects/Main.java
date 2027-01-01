package fileObjects;

import com.badlogic.gdx.*;
import com.badlogic.gdx.files.*;
import java.io.*;
import java.util.*;
public class Main {
  static class Own extends FileHandle {
    Own(File f) {
      super(f);
    }
    Own(String n) {
      super(n);
    }
    public File file() {
      return new File("/tmp", super.file().getName());
    }
    File raw() {
      return file;
    }
  }
  public static void main(String[] a) throws Exception {
    File top = new File(System.getProperty("java.io.tmpdir"), "zx-w5");
    top.mkdirs();
    FileHandle dir = new FileHandle(top);
    dir.child("a.txt").writeString("one", false);
    dir.child("b.bin").writeString("two", false);
    dir.child("sub").mkdirs();
    System.out.println(names(dir.list((File f) -> f.isDirectory()))
        + names(dir.list((File f, String n) -> n.endsWith(".txt")))
        + names(dir.list((d, n) -> d.equals(top) && new File(d, n).isFile())));
    FileFilter big = f -> f.length() == 3;
    FilenameFilter sub = (d, n) -> n.equals("sub");
    System.out.println(names(dir.list(big)) + names(dir.list(sub)) + names(dir.list(".bin"))
        + top.listFiles(big).length + top.list(sub).length);
    // A folder lists its files in no particular order.
    List<String> seen = new ArrayList<>();
    dir.list(new FileFilter() {
      public boolean accept(File f) {
        seen.add(f.getClass() + " " + f.getName().length());
        return true;
      }
    });
    Collections.sort(seen);
    System.out.println(seen);
    File same = dir.file();
    System.out.println(same.equals(top) + " " + same.getClass().getName() + " "
        + (same instanceof Comparable) + " " + dir.child("a.txt").file().length()
        + new FileReader(dir.child("a.txt").file()).read());
    Own own = new Own(new File("x/y"));
    System.out.println(own.file() + " " + own.raw() + " " + own.name() + " " + own.path());
    System.out.println(new Own("z").length());
    PrintWriter w = new PrintWriter(dir.child("c").writer(false));
    w.printf("%d%n", 5);
    w.close();
    System.out.println(dir.child("c").readString().length());
    System.out.println(new FileHandle(new File(top, "c")).readBytes().length);
    dir.deleteDirectory();
    System.out.println(top.exists());
  }
  static String names(FileHandle[] l) {
    List<String> n = new ArrayList<>();
    for (FileHandle f : l) n.add(f.name());
    Collections.sort(n);
    return n.toString();
  }
}
