package dates;

import com.badlogic.gdx.utils.I18NBundle;
import com.badlogic.gdx.files.FileHandle;
import java.io.StringReader;
import java.util.Date;
import java.util.Locale;
/** Main, and dates in the messages of I18NBundle. */
public class Main {
  public static void main(String[] args) throws Exception {
    FileHandle messages = new FileHandle(System.getProperty("java.io.tmpdir") + "/gdx-dates");
    String[] patterns = {
      "a=On {0,date} at {0,time}", "b={0}", "c={0,date,short} {0,time,short}", "d={0,date,long}",
      "e={0,date,full}", "f={0,date,yyyy-MM-dd HH:mm:ss.SSS}", "g={0,time,medium} {1,number}", "h={1,date,yyyy}"
    };
    for (String l : new String[] {"", "_en", "_it", "_de", "_es", "_ja"})
      new FileHandle(messages + l + ".properties").writeString(String.join("\n", patterns), false);
    Date d = new Date(1700000000123L), e = new Date(0), f = new Date(-1L);
    System.out.println(d.getTime() + " " + d.hashCode() + " " + d.before(e) + d.after(e) + d.compareTo(e) + d.equals(new Date(1700000000123L)) + " " + f.hashCode());
    for (Date x : new Date[] {d, e, f, new Date(951782400000L)})
      System.out.println((x.getYear() + 1900) + "-" + x.getMonth() + "-" + x.getDate() + " " + x.getDay() + " " + x.getHours() + ":" + x.getMinutes() + ":" + x.getSeconds());
    String s = e.toString(); System.out.println(s.substring(0, 19));
    System.out.println(Math.abs(new Date().getTime() - System.currentTimeMillis()) < 100);
    Object o = d; System.out.println(o instanceof Date);
    for (Locale l : new Locale[] {Locale.ROOT, Locale.ENGLISH, Locale.ITALY, Locale.GERMANY, new Locale("es", "PY"), Locale.JAPAN}) {
      I18NBundle b = I18NBundle.createBundle(messages, l);
      for (String k : new String[] {"a", "b", "c", "d", "e", "f", "g", "h"}) System.out.println(l + " " + b.format(k, d, 5));
    }
    try { I18NBundle.createBundle(messages, Locale.ROOT).format("a", "x"); } catch (IllegalArgumentException x) { System.out.println(x.getMessage()); }
  }
}
