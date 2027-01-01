package comparators;

import com.badlogic.gdx.math.*;
import com.badlogic.gdx.utils.Array;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/** Sorts with the comparators of Java in the collections of libGDX. */
public class Main {
  static String log = "";
  static class P {
    String n;
    int a;
    float w;
    P(String n, int a, float w) {
      this.n = n;
      this.a = a;
      this.w = w;
    }
    String getN() { return n; }
    int getA() { return a; }
    public String toString() { return n + a; }
  }
  public static void main(String[] s) {
    Array<P> l = new Array<>();
    l.add(new P("b", 2, 1f));
    l.add(new P("a", 2, 3f));
    l.add(new P("c", 1, 2f));
    l.sort(Comparator.comparingInt(p -> p.a));
    System.out.println(l);
    l.sort(Comparator.comparing(P::getN));
    System.out.println(l);
    l.sort(Comparator.comparing((P p) -> p.n).reversed());
    System.out.println(l);
    l.sort(Comparator.comparingInt(P::getA).thenComparing(P::getN));
    System.out.println(l);
    l.sort((x, y) -> Float.compare(x.w, y.w));
    System.out.println(l);
    List<P> j = new ArrayList<>();
    for (P p : l) j.add(p);
    j.sort(Comparator.comparingDouble(p -> - p.w));
    System.out.println(j);
    Collections.sort(j, new Comparator<P>() {
      @Override
      public int compare(P x, P y) {
        return x.n.compareTo(y.n);
      }
    });
    System.out.println(j);
    Array<String> t = Array.with("b", "C", "a");
    t.sort(String.CASE_INSENSITIVE_ORDER);
    System.out.println(t);
    t.sort(Comparator.reverseOrder());
    System.out.println(t);
    t.sort(Collections.reverseOrder());
    System.out.println(t);
    t.sort(Comparator.naturalOrder());
    System.out.println(t);
    Comparator<P> c = Comparator.comparingInt(p -> p.a);
    Comparator<P> d = c.thenComparingInt(p -> - p.n.charAt(0));
    l.sort(d);
    System.out.println(l);
    l.sort(d.reversed());
    System.out.println(l);
  }
}
