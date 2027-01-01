package references;

import com.badlogic.gdx.math.*;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.Pool;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.*;
import java.util.function.Predicate;

/** Gives method references to libGDX and to own interfaces. */
public class Main {
  static String log = "";
  interface Shout {
    String say(String a, int n);
  }
  interface Maker<T> {
    T make();
  }
  interface Act {
    void run(float delta);
  }
  static class P {
    String n;
    int a;
    P(String n) {
      this.n = n;
      this.a = n.length();
    }
    String getN() { return n; }
    int getA() { return a; }
    boolean big() { return a > 1; }
    int diff(P o) { return a - o.a; }
    static int order(P x, P y) { return y.a - x.a; }
    void act(float d) { System.out.println(n + " acts " + d); }
    public String toString() { return "P" + n; }
    static class In {
      int v;
      In(int v) { this.v = v; }
    }
  }
  int total;
  void add(int x) { total += x; }
  static void show(Object o) { System.out.println("<" + o + ">"); }
  static String rep(String a, int n) {
    String r = "";
    for (int i = 0; i < n; i++) r += a;
    return r;
  }
  String twice(String x) { return x + x + total; }
  void here() {
    IntConsumer c = this::add;
    c.accept(4);
    c.accept(5);
    Function<String, String> t = this::twice;
    System.out.println(t.apply("z") + total);
    Act a = new P("loc")::act;
    a.run(2.5f);
  }
  public static void main(String[] s) {
    Shout sh = Main::rep;
    System.out.println(sh.say("ab", 3));
    Maker<Array<String>> m = Array::new;
    Array<String> made = m.make();
    made.add("x");
    System.out.println(made);
    Function<String, P> np = P::new;
    P p = np.apply("hey");
    System.out.println(p);
    Function<P, String> g = P::getN;
    System.out.println(g.apply(p));
    Predicate<P> b = P::big;
    System.out.println(b.test(p));
    ToIntFunction<P> ia = P::getA;
    System.out.println(ia.applyAsInt(p));
    Comparator<P> c = P::diff;
    System.out.println(c.compare(p, new P("a")));
    c = P::order;
    System.out.println(c.compare(p, new P("a")));
    Comparator<String> cs = String::compareTo;
    System.out.println(cs.compare("a", "c"));
    Function<String, Integer> len = String::length;
    System.out.println(len.apply("four"));
    Function<String, Integer> par = Integer::parseInt;
    System.out.println(par.apply("41") + 1);
    Function<Object, String> val = String::valueOf;
    System.out.println(val.apply("o"));
    BinaryOperator<Integer> mx = Math::max;
    System.out.println(mx.apply(3, 8));
    IntBinaryOperator sum = Integer::sum;
    System.out.println(sum.applyAsInt(3, 8));
    Supplier<String> up = "low" ::toUpperCase;
    System.out.println(up.get());
    Consumer<Object> pr = System.out::println;
    pr.accept("printed");
    Consumer<Object> sw = Main::show;
    sw.accept(p);
    Runnable r = p::toString;
    r.run();
    Act act = p::act;
    act.run(1f);
    new Main().here();
    Array<P> l = new Array<>();
    l.add(new P("bb"));
    l.add(new P("a"));
    l.add(p);
    l.sort(P::order);
    System.out.println(l);
    l.sort(P::diff);
    System.out.println(l);
    List<P> j = new ArrayList<>();
    for (P x : l) j.add(x);
    j.forEach(System.out::println);
    j.forEach(Main::show);
    j.sort(P::order);
    System.out.println(j);
    j.removeIf(P::big);
    System.out.println(j);
    IntFunction<String[]> arr = String[] ::new;
    System.out.println(arr.apply(3).length);
    IntFunction<P.In> in = P.In::new;
    System.out.println(in.apply(6).v);
    ObjectMap<String, Integer> om = new ObjectMap<>();
    om.put("k", 3);
    BiFunction<Vector2, Vector2, Vector2> av = Vector2::add;
    System.out.println(av.apply(new Vector2(1, 2), new Vector2(3, 4)));
    Function<Vector2, Float> le = Vector2::len;
    System.out.println(le.apply(new Vector2(3, 4)));
    Supplier<Vector2> nv = Vector2::new;
    System.out.println(nv.get());
    BiFunction<Float, Float, Vector2> n2 = Vector2::new;
    System.out.println(n2.apply(1f, 2f));
    Pool<P> pool = new Pool<P>() {
      @Override
      protected P newObject() {
        return new P("pool");
      }
    };
    Supplier<P> ob = pool::obtain;
    System.out.println(ob.get());
    Shout loc = (x, n) -> x + n;
    Shout ref = loc::say;
    System.out.println(ref.say("v", 1));
  }
}
