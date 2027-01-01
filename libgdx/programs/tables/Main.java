package tables;

import com.badlogic.gdx.math.GridPoint2;
import com.badlogic.gdx.math.RandomXS128;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.IntFloatMap;
import com.badlogic.gdx.utils.IntIntMap;
import com.badlogic.gdx.utils.IntMap;
import com.badlogic.gdx.utils.IntSet;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.LongMap;
import com.badlogic.gdx.utils.LongSet;
import com.badlogic.gdx.utils.ObjectFloatMap;
import com.badlogic.gdx.utils.ObjectIntMap;
import com.badlogic.gdx.utils.ObjectLongMap;
import com.badlogic.gdx.utils.ObjectMap;
import com.badlogic.gdx.utils.ObjectSet;
import com.badlogic.gdx.utils.OrderedMap;
import com.badlogic.gdx.utils.OrderedSet;

/** Maps and sets give their entries in the order of their hash tables, also while they
 * grow, shrink and lose entries. */
public class Main {
  static final RandomXS128 random = new RandomXS128(7);

  static String word() {
    return "key" + random.nextInt(400);
  }

  static void objects() {
    ObjectMap<String, Integer> map = new ObjectMap<>();
    for (int step = 0; step < 900; step++) {
      int kind = random.nextInt(step < 400 ? 4 : 7);
      if (kind < 3) {
        map.put(word(), step);
      } else if (kind < 6) {
        map.remove(word());
      } else if (random.nextInt(20) == 0) {
        map.ensureCapacity(random.nextInt(300));
      } else if (random.nextInt(20) == 0) {
        map.shrink(random.nextInt(300));
      }
      if (step % 150 == 149) {
        System.out.println(map.size + " " + map);
        System.out.println(map.keys().toArray() + " " + map.findKey(step - 1, false) + " " + map.toString(";"));
      }
    }
    for (ObjectMap.Entries<String, Integer> all = map.entries(); all.hasNext();) {
      ObjectMap.Entry<String, Integer> entry = all.next();
      if (entry.value % 3 != 0) {
        all.remove();
      } else {
        System.out.print(entry + " ");
      }
    }
    System.out.println(map.size);
    ObjectMap<String, Integer> copy = new ObjectMap<>(map);
    copy.put("new", 1);
    ObjectMap<String, Integer> other = new ObjectMap<>(4, 0.5f);
    other.putAll(copy);
    System.out.println(copy + " " + other + " " + copy.equals(other) + copy.values().toArray());
    copy.clear(4);
    for (int i = 0; i < 9; i++) {
      copy.put("a" + i, i);
    }
    copy.remove("a3");
    System.out.println(copy);
    copy.clear();
    copy.putAll(other);
    System.out.println(copy);
  }

  static void points() {
    ObjectMap<GridPoint2, String> tiles = new ObjectMap<>();
    for (int x = 0; x < 30; x++) {
      for (int y = 0; y < 30; y++) {
        tiles.put(new GridPoint2(x, y), x + "/" + y);
      }
    }
    GridPoint2 at = new GridPoint2();
    int found = 0;
    for (int i = 0; i < 3000; i++) {
      at.set(random.nextInt(60), random.nextInt(60));
      found += tiles.get(at, "").length();
      if (i % 5 == 0) {
        tiles.remove(at);
      }
    }
    System.out.println(found + " " + tiles.size + " " + tiles.containsKey(at.set(29, 29)));
    int shown = 0;
    for (GridPoint2 point : tiles.keys()) {
      if (shown++ < 40) {
        System.out.print(point + tiles.get(point) + " ");
      }
    }
    System.out.println();
    ObjectSet<GridPoint2> set = new ObjectSet<>();
    for (int i = 0; i < 200; i++) {
      set.add(new GridPoint2(random.nextInt(12), random.nextInt(12)));
    }
    System.out.println(set.size + " " + set.first() + set.get(new GridPoint2(3, 4)) + set);
  }

  static void numbers() {
    IntMap<String> ints = new IntMap<>();
    IntIntMap pairs = new IntIntMap(2);
    IntFloatMap reals = new IntFloatMap();
    LongMap<String> longs = new LongMap<>();
    IntSet set = new IntSet();
    LongSet wide = new LongSet();
    for (int i = 0; i < 300; i++) {
      int key = random.nextInt(200) - 60;
      long large = key * 0x123456789abL;
      if (random.nextInt(3) > 0) {
        ints.put(key, "v" + i);
        pairs.put(key, i);
        reals.put(key, i / 8f);
        longs.put(large, "l" + i);
        set.add(key);
        wide.add(large);
      } else {
        ints.remove(key);
        pairs.remove(key, 0);
        reals.remove(key, 0);
        longs.remove(large);
        set.remove(key);
        wide.remove(large);
      }
      if (i % 100 == 99) {
        System.out.println(ints + "\n" + pairs + "\n" + reals + "\n" + longs + "\n" + set + "\n" + wide);
        System.out.println(ints.keys().toArray() + " " + pairs.values().toArray() + " " + longs.keys().toArray() + " "
            + set.iterator().toArray() + " " + set.first() + " " + wide.first() + " " + pairs.findKey(i, -1));
      }
    }
    IntSet.IntSetIterator all = set.iterator();
    IntArray kept = new IntArray();
    while (all.hasNext) {
      int key = all.next();
      if (key % 2 == 0) {
        all.remove();
      } else {
        kept.add(key);
      }
    }
    System.out.println(kept + " " + set);
    for (IntMap.Keys keys = ints.keys(); keys.hasNext;) {
      if (keys.next() > 20) {
        keys.remove();
      }
    }
    System.out.println(ints + new IntMap<>(ints).toString() + new IntSet(set));
  }

  static void counted() {
    ObjectIntMap<String> counts = new ObjectIntMap<>();
    ObjectFloatMap<String> reals = new ObjectFloatMap<>(3);
    ObjectLongMap<Character> letters = new ObjectLongMap<>();
    for (char letter : "the order of a hash table depends on its size and on what stood there".toCharArray()) {
      counts.getAndIncrement("" + letter, 0, 1);
      reals.getAndIncrement("r" + letter, 0, 0.5f);
      letters.getAndIncrement(letter, 0, 1);
    }
    System.out.println(counts + "\n" + reals);
    for (ObjectIntMap.Entry<String> entry : counts) {
      System.out.print(entry.key + entry.value + " ");
    }
    System.out.println(counts.findKey(1) + counts.keys().toArray() + letters.get('h', -1));
    OrderedMap<String, Integer> ordered = new OrderedMap<>();
    OrderedSet<String> items = new OrderedSet<>();
    for (int i = 0; i < 60; i++) {
      ordered.put(word(), i);
      items.add(word());
    }
    ordered.removeIndex(3);
    ordered.alter(ordered.orderedKeys().get(5), "changed");
    items.remove(items.orderedItems().get(2));
    ObjectMap<String, Integer> plain = new ObjectMap<>(ordered);
    ObjectSet<String> loose = new ObjectSet<>();
    loose.addAll(items);
    System.out.println(ordered + "\n" + plain + "\n" + items + "\n" + loose);
    System.out.println(new Json().toJson(plain));
    ObjectSet<String> with = ObjectSet.with("d", "c", "b", "a", "e", "f", "g");
    Array<String> list = new Array<>();
    for (String each : with) {
      list.add(each);
    }
    System.out.println(with + " " + list + with.first());
  }

  public static class Save {
    public IntIntMap pairs = new IntIntMap();
    public IntFloatMap reals = new IntFloatMap(4);
    public ObjectLongMap<String> times = new ObjectLongMap<>();
    public LongSet seen = new LongSet();
    public IntSet marks = new IntSet();
    public OrderedMap<String, Integer> order = new OrderedMap<>();
  }

  static void saved() {
    Save save = new Save();
    System.out.println(new Json().toJson(save));
    for (int i = 0; i < 60; i++) {
      save.pairs.put(random.nextInt(90) - 9, i);
      save.reals.put(i * 3, i / 4f);
      save.times.put(word(), i * 0x123456789L);
      save.seen.add(random.nextLong());
      save.marks.add(random.nextInt(500));
      save.order.put(word(), i);
    }
    save.seen.add(0);
    String text = new Json().toJson(save);
    System.out.println(text);
    Save read = new Json().fromJson(Save.class, text);
    System.out.println(read.pairs.equals(save.pairs) + " " + read.reals.equals(save.reals) + " "
        + read.times.equals(save.times) + " " + read.seen.equals(save.seen) + " " + read.marks.equals(save.marks) + " "
        + read.order.equals(save.order) + " " + read.pairs.size + " " + read.seen.contains(0));
    read.pairs.put(1000, 1);
    read.times.put("another", 5);
    System.out.println(read.pairs + "\n" + read.times.keys().toArray() + "\n" + read.order);
  }

  public static void main(String[] words) {
    saved();
    objects();
    points();
    numbers();
    counted();
  }
}
