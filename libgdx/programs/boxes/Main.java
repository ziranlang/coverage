package boxes;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ObjectMap;
import java.util.*;
import java.util.Arrays;
import java.util.function.*;
import java.util.function.Predicate;

/** Numbers and characters as values of generic types. */
public class Main {
  static String log = "";
  static <T> Array<T> filter(Array<T> l, Predicate<T> p) {
    Array<T> r = new Array<>();
    for (T t : l)
      if (p.test(t)) r.add(t);
    return r;
  }
  static <T, R> Array<R> map(Array<T> l, Function<T, R> f) {
    Array<R> r = new Array<>();
    for (T t : l) r.add(f.apply(t));
    return r;
  }
  static <T, A> A fold(Array<T> l, A start, BiFunction<A, T, A> f) {
    A a = start;
    for (T t : l) a = f.apply(a, t);
    return a;
  }
  static <T extends Comparable<T>> T best(Array<T> l) {
    T b = null;
    for (T t : l)
      if (b == null || t.compareTo(b) > 0) b = t;
    return b;
  }
  static <K> void count(ObjectMap<K, Integer> m, K k) { m.put(k, m.get(k, 0) + 1); }
  public static void main(String[] s) {
    Integer a = 3, b = 8;
    System.out.println(Math.max(a, b) + Math.min(a, 1));
    System.out.println(Math.abs(a - b));
    Float f = 2.5f;
    System.out.println(Math.round(f) + " " + Math.max(f, 1f) + " " + MathUtils.clamp(f, 0f, 2f));
    BinaryOperator<Integer> mx = (x, y) -> Math.max(x, y);
    System.out.println(mx.apply(1, 2));
    Array<Integer> l = Array.with(5, 2, 9);
    System.out.println(filter(l, x -> x > 3));
    System.out.println(filter(l, (Integer x) -> x < 3));
    Array<String> n = map(l, x -> "n" + x);
    System.out.println(n);
    System.out.println(n.get(0).length());
    Array<Integer> len = map(n, String::length);
    System.out.println(len.first() + 1);
    int total = fold(l, 0, (acc, x) -> acc + x);
    System.out.println(total);
    String t = fold(l, "", (acc, x) -> acc + x);
    System.out.println(t);
    System.out.println(best(l) + best(n));
    System.out.println(map(map(l, x -> "" + x), y -> y + "!"));
    ObjectMap<String, Integer> m = new ObjectMap<>();
    count(m, "k");
    count(m, "k");
    System.out.println(m);
    for (ObjectMap.Entry<String, Integer> e : m) System.out.println(e.key + e.value);
    Double d = 1.5;
    double q = d * 2;
    System.out.println(q + " " + Math.sqrt(d + 0.75));
    Long big = 5L;
    System.out.println(Math.max(big, 7L));
    Character c = 'x';
    System.out.println(Character.toUpperCase(c));
    int sum = 0;
    for (Integer i : l) sum += i;
    System.out.println(sum);
    int[] arr = {3, 1, 2};
    Arrays.sort(arr);
    System.out.println(Arrays.toString(arr));
    Integer z = null;
    System.out.println(z == null ? "none" : "" + z);
  }
}
