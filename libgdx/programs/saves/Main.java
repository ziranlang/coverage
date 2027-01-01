package saves;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntMap;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonReader;
import com.badlogic.gdx.utils.JsonValue;
import com.badlogic.gdx.utils.LongMap;
import com.badlogic.gdx.utils.ObjectFloatMap;
import com.badlogic.gdx.utils.ObjectMap;

/** A saved game with every kind of field, written by Json and read again. */
public class Main {
  public enum Colour { RED, GREEN, BLUE }

  public static class Item {
    public int count = 3;

    public Item() {}

    Item(int count) {
      this.count = count;
    }

    @Override
    public boolean equals(Object other) {
      return other instanceof Item && ((Item) other).count == count;
    }

    @Override
    public int hashCode() {
      return count;
    }

    @Override
    public String toString() {
      return "Item:" + count;
    }
  }

  public static class Plain {
    public Byte tiny;
    public Character letter;
    public Short small;
    public Integer whole;
    public Long large;
    public Float real;
    public Double exact;
    public double precise = -0.1212;
    public char sign = 'Z';
    public byte[] bytes;
    public String[] names;
    public int[][] grid;
    public Item[] items;
  }

  public static class Collected {
    public List<String> list = new ArrayList<>(List.of("l"));
    public Map<String, Integer> counts = new HashMap<>();
    public ArrayList<Integer> numbers = new ArrayList<>(List.of(1));
    public Object any = new ArrayList<>(List.of(2));
    public TreeMap<String, String> sorted = new TreeMap<>();
    public LinkedList<String> linked = new LinkedList<>(List.of("k"));
    public Collection<String> collection = new ArrayList<>(List.of("c"));
    public Map<String, List<String>> deep = new HashMap<>();
  }

  public static class Mixed {
    public Object item = new Item(5);
    public Object colour;
    public Colour picked;
    public Array things;
    public ObjectMap<String, Object> named = new ObjectMap<>();
    public LongMap<String> large = new LongMap<String>(4);
    public IntMap<Integer> whole = new IntMap<Integer>();
    public ObjectFloatMap<String> real = new ObjectFloatMap<String>(4);
  }

  static String kind(Object value) {
    return value == null ? "null" : value.getClass().getSimpleName();
  }

  static void plain() {
    Plain saved = new Plain();
    saved.tiny = -12;
    saved.letter = 'X';
    saved.small = -12345;
    saved.whole = -5;
    saved.large = -6L;
    saved.real = -123.3f;
    saved.exact = -0.1212;
    saved.bytes = new byte[] {2, 1};
    saved.names = new String[] {"a", "b"};
    saved.grid = new int[][] {{1, 2}, {3}};
    saved.items = new Item[] {new Item(1), new Item(2)};
    String text = new Json().toJson(saved);
    System.out.println(text);
    Plain read = new Json().fromJson(Plain.class, text);
    System.out.println(saved.tiny.equals(read.tiny) + " " + saved.letter.equals(read.letter) + " "
        + saved.small.equals(read.small) + " " + saved.whole.equals(read.whole) + " " + saved.large.equals(read.large)
        + " " + saved.real.equals(read.real) + " " + saved.exact.equals(read.exact));
    System.out.println(read.precise == -0.1212);
    System.out.println(read.sign + Arrays.toString(read.bytes) + Arrays.toString(read.names)
        + Arrays.deepToString(read.grid) + Arrays.toString(read.items));
    System.out.println(read.names.getClass() + " " + read.items.getClass().getSimpleName());
  }

  static void collected() {
    Collected saved = new Collected();
    saved.counts.put("a", 1);
    saved.sorted.put("z", "last");
    saved.sorted.put("q", "r");
    saved.deep.put("d", new ArrayList<>(List.of("e", "f")));
    String text = new Json().toJson(saved);
    System.out.println(text);
    Collected read = new Json().fromJson(Collected.class, text);
    System.out.println(read.list + " " + read.counts + read.numbers + read.any + read.sorted + read.linked
        + read.collection + read.deep);
    System.out.println(read.list.equals(saved.list) + " " + read.counts.equals(saved.counts) + " "
        + read.deep.equals(saved.deep) + " " + kind(read.list) + " " + kind(read.counts) + " " + kind(read.sorted)
        + " " + kind(read.linked) + " " + kind(read.any));
    System.out.println(new Json().toJson(List.of(1, 2)) + new Json().toJson(new HashMap<>(Map.of("a", 1)))
        + new Json().toJson(new LinkedHashMap<>(Map.of("a", 1)), Map.class));
  }

  static void mixed() {
    Mixed saved = new Mixed();
    saved.colour = Colour.GREEN;
    saved.picked = Colour.BLUE;
    saved.things = new Array();
    saved.things.add("meow");
    saved.things.add(new Item());
    saved.named.put("item", new Item(7));
    saved.large.put(0x9E3779B97F4A7C15L, "golden");
    saved.whole.put(102, 14);
    saved.real.put("one", 0.1f);
    Json json = new Json();
    String text = json.toJson(saved);
    System.out.println(text);
    System.out.println(json.prettyPrint(saved, 130));
    Mixed read = json.fromJson(Mixed.class, text);
    System.out.println(read.item + " " + read.colour + " " + read.picked + " " + read.things + " " + read.named);
    System.out.println(read.large.get(0x9E3779B97F4A7C15L) + " " + read.whole.get(102) + " " + read.real.get("one", 0));
    System.out.println(saved.large.equals(read.large) + " " + saved.whole.equals(read.whole) + " "
        + saved.real.equals(read.real) + " " + saved.named.equals(read.named) + " " + saved.things.equals(read.things));
  }

  static void numbers() {
    JsonValue read = new JsonReader().parse("{a:-0.1212,b:1e23,c:9007199254740993,d:1.7976931348623157e308,e:4.9e-324}");
    for (JsonValue each = read.child; each != null; each = each.next) {
      System.out.println(each.name + " " + each.asDouble() + " " + each.asFloat());
    }
    System.out.println((Object) new Json().fromJson(Object.class, "{class:saves.Main$Item,count:9}"));
    try {
      new Json().fromJson(Object.class, "{class:saves.Main$Missing,count:9}");
    } catch (RuntimeException error) {
      System.out.println(error.getMessage());
    }
  }

  static void written() {
    double[] numbers = {0, -0.0, 2, 1e-300, 1e22, 4.6e18, 9.3e18, -9223372036854775808.0, 9007199254740994.0, 0.1,
        1234567.5, 12345678.5, Double.MIN_VALUE, Double.MIN_VALUE * 2, 1e-322};
    Json json = new Json();
    for (double number : numbers) {
      System.out.print(number + " " + json.toJson(number) + " " + json.toJson((float) number) + " "
          + json.toJson((Object) number, Object.class) + "; ");
    }
    System.out.println(json.toJson('c') + json.toJson(3) + json.toJson(4L) + json.toJson(true));
  }

  public static void main(String[] words) {
    written();
    plain();
    collected();
    mixed();
    numbers();
  }
}
