package errors;

import com.badlogic.gdx.*;
import com.badlogic.gdx.files.*;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g3d.model.Node;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.actions.*;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.*;
import com.badlogic.gdx.utils.*;
import device.App;

/** Provokes the errors of libGDX and prints the class and the text of each. Left out
 * are the errors that the array copies of the JVM throw in their own words. */
@SuppressWarnings("all")
public class Main {
  public static class Plain { public int n; }
  public static class Picky { public Picky(int a) { } }
  interface Try {
    void run() throws Exception;
  }

  static String name;
  static int at;

  static void t(Try r) {
    String s = "fine";
    try {
      r.run();
    } catch (Throwable e) {
      s = e.getClass().getSimpleName();
      if (!s.equals("NullPointerException")) s += ": " + e.getMessage();
    }
    System.out.println(name + " " + at++ + " " + s);
  }

  static void arrayErrors() throws Exception {
    name = "Array";
    at = 0;
    Array<String> a = Array.with("a", "b", "c");
    t(() -> a.get(3));
    t(() -> a.get(-1));
    t(() -> a.set(3, "x"));
    t(() -> a.insert(4, "x"));
    t(() -> a.insertRange(4, 2));
    t(() -> a.swap(3, 0));
    t(() -> a.swap(0, 3));
    t(() -> a.removeIndex(3));
    t(() -> a.removeRange(1, 3));
    t(() -> a.removeRange(2, 1));
    t(() -> a.truncate(-1));
    t(() -> a.setSize(-1));
    t(() -> a.addAll(a, 2, 2));
    t(() -> new Array<String>().first());
    t(() -> new Array<String>().peek());
    t(() -> new Array<String>().pop());
    t(() -> a.selectRanked(String::compareTo, 0));
    t(() -> a.selectRankedIndex(String::compareTo, 0));
    t(() -> a.selectRanked(String::compareTo, 9));
    t(() -> new Array<String>(-1));
    t(() -> a.ensureCapacity(-1));
    t(() -> a.iterator().remove());
  }

  static void intArrayErrors() throws Exception {
    name = "IntArray";
    at = 0;
    IntArray a = IntArray.with(5, 5, 5);
    t(() -> a.get(3));
    t(() -> a.set(3, 5));
    t(() -> a.insert(4, 5));
    t(() -> a.insertRange(4, 2));
    t(() -> a.swap(3, 0));
    t(() -> a.swap(0, 3));
    t(() -> a.removeIndex(3));
    t(() -> a.removeRange(1, 3));
    t(() -> a.removeRange(2, 1));
    t(() -> a.truncate(-1));
    t(() -> a.setSize(-1));
    t(() -> a.addAll(a, 2, 2));
    t(() -> new IntArray().first());
    t(() -> new IntArray().peek());
    t(() -> new IntArray().pop());
    t(() -> a.ensureCapacity(-1));
    t(() -> a.incr(3, 5));
    t(() -> a.mul(3, 5));
  }

  static void floatArrayErrors() throws Exception {
    name = "FloatArray";
    at = 0;
    FloatArray a = FloatArray.with(5f, 5f, 5f);
    t(() -> a.get(3));
    t(() -> a.set(3, 5f));
    t(() -> a.insert(4, 5f));
    t(() -> a.insertRange(4, 2));
    t(() -> a.swap(3, 0));
    t(() -> a.swap(0, 3));
    t(() -> a.removeIndex(3));
    t(() -> a.removeRange(1, 3));
    t(() -> a.removeRange(2, 1));
    t(() -> a.truncate(-1));
    t(() -> a.setSize(-1));
    t(() -> a.addAll(a, 2, 2));
    t(() -> new FloatArray().first());
    t(() -> new FloatArray().peek());
    t(() -> new FloatArray().pop());
    t(() -> a.ensureCapacity(-1));
    t(() -> a.incr(3, 5f));
    t(() -> a.mul(3, 5f));
  }

  static void longArrayErrors() throws Exception {
    name = "LongArray";
    at = 0;
    LongArray a = LongArray.with(5L, 5L, 5L);
    t(() -> a.get(3));
    t(() -> a.set(3, 5L));
    t(() -> a.insert(4, 5L));
    t(() -> a.insertRange(4, 2));
    t(() -> a.swap(3, 0));
    t(() -> a.swap(0, 3));
    t(() -> a.removeIndex(3));
    t(() -> a.removeRange(1, 3));
    t(() -> a.removeRange(2, 1));
    t(() -> a.truncate(-1));
    t(() -> a.setSize(-1));
    t(() -> a.addAll(a, 2, 2));
    t(() -> new LongArray().first());
    t(() -> new LongArray().peek());
    t(() -> new LongArray().pop());
    t(() -> a.ensureCapacity(-1));
    t(() -> a.incr(3, 5L));
    t(() -> a.mul(3, 5L));
  }

  static void shortArrayErrors() throws Exception {
    name = "ShortArray";
    at = 0;
    ShortArray a = ShortArray.with((short) 5, (short) 5, (short) 5);
    t(() -> a.get(3));
    t(() -> a.set(3, (short) 5));
    t(() -> a.insert(4, (short) 5));
    t(() -> a.insertRange(4, 2));
    t(() -> a.swap(3, 0));
    t(() -> a.swap(0, 3));
    t(() -> a.removeIndex(3));
    t(() -> a.removeRange(1, 3));
    t(() -> a.removeRange(2, 1));
    t(() -> a.truncate(-1));
    t(() -> a.setSize(-1));
    t(() -> a.addAll(a, 2, 2));
    t(() -> new ShortArray().first());
    t(() -> new ShortArray().peek());
    t(() -> new ShortArray().pop());
    t(() -> a.ensureCapacity(-1));
    t(() -> a.incr(3, (short) 5));
    t(() -> a.mul(3, (short) 5));
  }

  static void byteArrayErrors() throws Exception {
    name = "ByteArray";
    at = 0;
    ByteArray a = ByteArray.with((byte) 5, (byte) 5, (byte) 5);
    t(() -> a.get(3));
    t(() -> a.set(3, (byte) 5));
    t(() -> a.insert(4, (byte) 5));
    t(() -> a.insertRange(4, 2));
    t(() -> a.swap(3, 0));
    t(() -> a.swap(0, 3));
    t(() -> a.removeIndex(3));
    t(() -> a.removeRange(1, 3));
    t(() -> a.removeRange(2, 1));
    t(() -> a.truncate(-1));
    t(() -> a.setSize(-1));
    t(() -> a.addAll(a, 2, 2));
    t(() -> new ByteArray().first());
    t(() -> new ByteArray().peek());
    t(() -> new ByteArray().pop());
    t(() -> a.ensureCapacity(-1));
    t(() -> a.incr(3, (byte) 5));
    t(() -> a.mul(3, (byte) 5));
  }

  static void charArrayErrors() throws Exception {
    name = "CharArray";
    at = 0;
    CharArray a = CharArray.with('c', 'c', 'c');
    t(() -> a.get(3));
    t(() -> a.set(3, 'c'));
    t(() -> a.insert(4, 'c'));
    t(() -> a.insertRange(4, 2));
    t(() -> a.swap(3, 0));
    t(() -> a.swap(0, 3));
    t(() -> a.removeIndex(3));
    t(() -> a.removeRange(1, 3));
    t(() -> a.removeRange(2, 1));
    t(() -> a.truncate(-1));
    t(() -> a.setSize(-1));
    t(() -> a.addAll(a, 2, 2));
    t(() -> new CharArray().first());
    t(() -> new CharArray().peek());
    t(() -> new CharArray().pop());
    t(() -> a.ensureCapacity(-1));
  }

  static void booleanArrayErrors() throws Exception {
    name = "BooleanArray";
    at = 0;
    BooleanArray a = BooleanArray.with(true, true, true);
    t(() -> a.get(3));
    t(() -> a.set(3, true));
    t(() -> a.insert(4, true));
    t(() -> a.insertRange(4, 2));
    t(() -> a.swap(3, 0));
    t(() -> a.swap(0, 3));
    t(() -> a.removeIndex(3));
    t(() -> a.removeRange(1, 3));
    t(() -> a.removeRange(2, 1));
    t(() -> a.truncate(-1));
    t(() -> a.setSize(-1));
    t(() -> a.addAll(a, 2, 2));
    t(() -> new BooleanArray().first());
    t(() -> new BooleanArray().peek());
    t(() -> new BooleanArray().pop());
    t(() -> a.ensureCapacity(-1));
  }

  static void charArrayTextErrors() throws Exception {
    name = "CharArray text";
    at = 0;
    CharArray a = new CharArray("abc");
    t(() -> a.charAt(3));
    t(() -> a.deleteCharAt(3));
    t(() -> a.delete(4, 5));
    t(() -> a.delete(2, 1));
    t(() -> a.insert(4, "x"));
    t(() -> a.setCharAt(3, 'c'));
    t(() -> a.setLength(-1));
    t(() -> a.substring(4));
    t(() -> a.substring(2, 1));
    t(() -> a.subSequence(-1, 1));
    t(() -> a.append("abc", 2, 5));
    t(() -> a.append(new char[2], 1, 5));
    t(() -> a.replace(4, 5, "x"));
    t(() -> a.codePointAt(3));
    t(() -> a.getChars(0, 9, new char[2], 0));
    t(() -> a.leftString(-2).length());
    t(() -> a.midString(5, 2).length());
    t(() -> a.appendFixedWidthPadLeft(5, -1, 'c'));
    t(() -> a.append("abcdef", -1, 2));
    t(() -> a.append("abc", 1, -1));
    t(() -> a.insert(-1, "x"));
    t(() -> a.insert(2, new char[2], 1, 4));
  }

  static void queueErrors() throws Exception {
    name = "Queue";
    at = 0;
    Queue<String> a = new Queue<>();
    a.addLast("a");
    t(() -> a.get(1));
    t(() -> a.get(-1));
    t(() -> a.removeIndex(1));
    t(() -> a.removeIndex(-1));
    t(() -> new Queue<String>().first());
    t(() -> new Queue<String>().last());
    t(() -> new Queue<String>().removeFirst());
    t(() -> new Queue<String>().removeLast());
    t(() -> a.iterator().remove());
  }

  static void longQueueErrors() throws Exception {
    name = "LongQueue";
    at = 0;
    LongQueue a = new LongQueue();
    a.addLast(3);
    t(() -> a.get(1));
    t(() -> a.get(-1));
    t(() -> a.removeIndex(1));
    t(() -> a.removeIndex(-1));
    t(() -> new LongQueue().first());
    t(() -> new LongQueue().last());
    t(() -> new LongQueue().removeFirst());
    t(() -> new LongQueue().removeLast());
  }

  static void arrayMapErrors() throws Exception {
    name = "ArrayMap";
    at = 0;
    ArrayMap<String, String> a = new ArrayMap<>();
    a.put("k", "v");
    t(() -> a.getKeyAt(1));
    t(() -> a.getValueAt(1));
    t(() -> a.setKey(1, "x"));
    t(() -> a.setValue(1, "x"));
    t(() -> a.insert(2, "x", "y"));
    t(() -> a.removeIndex(1));
    t(() -> a.truncate(-1));
    t(() -> new ArrayMap<String, String>().firstKey());
    t(() -> new ArrayMap<String, String>().firstValue());
    t(() -> new ArrayMap<String, String>().peekKey());
    t(() -> new ArrayMap<String, String>().peekValue());
    t(() -> a.putAll(a, 1, 1));
    t(() -> a.ensureCapacity(-1));
  }

  static void objectMapErrors() throws Exception {
    name = "ObjectMap";
    at = 0;
    ObjectMap<String, String> a = new ObjectMap<String, String>();
    a.put("k", "v");
    t(() -> new ObjectMap<String, String>(-1));
    t(() -> new ObjectMap<String, String>(4, 0));
    t(() -> new ObjectMap<String, String>(4, 1));
    t(() -> new ObjectMap<String, String>(1 << 30, 0.5f));
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
    t(() -> a.entries().remove());
    t(() -> a.keys().remove());
    t(() -> a.values().remove());
    t(() -> new ObjectMap<String, String>().entries().next());
    t(() -> new ObjectMap<String, String>().keys().next());
  }

  static void orderedMapErrors() throws Exception {
    name = "OrderedMap";
    at = 0;
    OrderedMap<String, String> a = new OrderedMap<String, String>();
    a.put("k", "v");
    t(() -> new OrderedMap<String, String>(-1));
    t(() -> new OrderedMap<String, String>(4, 0));
    t(() -> new OrderedMap<String, String>(4, 1));
    t(() -> new OrderedMap<String, String>(1 << 30, 0.5f));
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
    t(() -> a.entries().remove());
    t(() -> a.keys().remove());
    t(() -> a.values().remove());
    t(() -> new OrderedMap<String, String>().entries().next());
    t(() -> new OrderedMap<String, String>().keys().next());
  }

  static void intMapErrors() throws Exception {
    name = "IntMap";
    at = 0;
    IntMap<String> a = new IntMap<String>();
    a.put(3, "v");
    t(() -> new IntMap<String>(-1));
    t(() -> new IntMap<String>(4, 0));
    t(() -> new IntMap<String>(4, 1));
    t(() -> new IntMap<String>(1 << 30, 0.5f));
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
    t(() -> a.entries().remove());
    t(() -> a.keys().remove());
    t(() -> a.values().remove());
    t(() -> new IntMap<String>().entries().next());
    t(() -> new IntMap<String>().keys().next());
  }

  static void longMapErrors() throws Exception {
    name = "LongMap";
    at = 0;
    LongMap<String> a = new LongMap<String>();
    a.put(3, "v");
    t(() -> new LongMap<String>(-1));
    t(() -> new LongMap<String>(4, 0));
    t(() -> new LongMap<String>(4, 1));
    t(() -> new LongMap<String>(1 << 30, 0.5f));
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
    t(() -> a.entries().remove());
    t(() -> a.keys().remove());
    t(() -> a.values().remove());
    t(() -> new LongMap<String>().entries().next());
    t(() -> new LongMap<String>().keys().next());
  }

  static void intIntMapErrors() throws Exception {
    name = "IntIntMap";
    at = 0;
    IntIntMap a = new IntIntMap();
    a.put(3, 4);
    t(() -> new IntIntMap(-1));
    t(() -> new IntIntMap(4, 0));
    t(() -> new IntIntMap(4, 1));
    t(() -> new IntIntMap(1 << 30, 0.5f));
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
    t(() -> a.entries().remove());
    t(() -> a.keys().remove());
    t(() -> a.values().remove());
    t(() -> new IntIntMap().entries().next());
    t(() -> new IntIntMap().keys().next());
  }

  static void intFloatMapErrors() throws Exception {
    name = "IntFloatMap";
    at = 0;
    IntFloatMap a = new IntFloatMap();
    a.put(3, 4f);
    t(() -> new IntFloatMap(-1));
    t(() -> new IntFloatMap(4, 0));
    t(() -> new IntFloatMap(4, 1));
    t(() -> new IntFloatMap(1 << 30, 0.5f));
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
    t(() -> a.entries().remove());
    t(() -> a.keys().remove());
    t(() -> a.values().remove());
    t(() -> new IntFloatMap().entries().next());
    t(() -> new IntFloatMap().keys().next());
  }

  static void objectIntMapErrors() throws Exception {
    name = "ObjectIntMap";
    at = 0;
    ObjectIntMap<String> a = new ObjectIntMap<String>();
    a.put("k", 4);
    t(() -> new ObjectIntMap<String>(-1));
    t(() -> new ObjectIntMap<String>(4, 0));
    t(() -> new ObjectIntMap<String>(4, 1));
    t(() -> new ObjectIntMap<String>(1 << 30, 0.5f));
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
    t(() -> a.entries().remove());
    t(() -> a.keys().remove());
    t(() -> a.values().remove());
    t(() -> new ObjectIntMap<String>().entries().next());
    t(() -> new ObjectIntMap<String>().keys().next());
  }

  static void objectFloatMapErrors() throws Exception {
    name = "ObjectFloatMap";
    at = 0;
    ObjectFloatMap<String> a = new ObjectFloatMap<String>();
    a.put("k", 4f);
    t(() -> new ObjectFloatMap<String>(-1));
    t(() -> new ObjectFloatMap<String>(4, 0));
    t(() -> new ObjectFloatMap<String>(4, 1));
    t(() -> new ObjectFloatMap<String>(1 << 30, 0.5f));
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
    t(() -> a.entries().remove());
    t(() -> a.keys().remove());
    t(() -> a.values().remove());
    t(() -> new ObjectFloatMap<String>().entries().next());
    t(() -> new ObjectFloatMap<String>().keys().next());
  }

  static void objectLongMapErrors() throws Exception {
    name = "ObjectLongMap";
    at = 0;
    ObjectLongMap<String> a = new ObjectLongMap<String>();
    a.put("k", 4L);
    t(() -> new ObjectLongMap<String>(-1));
    t(() -> new ObjectLongMap<String>(4, 0));
    t(() -> new ObjectLongMap<String>(4, 1));
    t(() -> new ObjectLongMap<String>(1 << 30, 0.5f));
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
    t(() -> a.entries().remove());
    t(() -> a.keys().remove());
    t(() -> a.values().remove());
    t(() -> new ObjectLongMap<String>().entries().next());
    t(() -> new ObjectLongMap<String>().keys().next());
  }

  static void objectSetErrors() throws Exception {
    name = "ObjectSet";
    at = 0;
    ObjectSet<String> a = new ObjectSet<String>();
    a.add("k");
    t(() -> new ObjectSet<String>(-1));
    t(() -> new ObjectSet<String>(4, 0));
    t(() -> new ObjectSet<String>(4, 1));
    t(() -> new ObjectSet<String>().first());
    t(() -> a.iterator().remove());
    t(() -> new ObjectSet<String>().iterator().next());
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
  }

  static void orderedSetErrors() throws Exception {
    name = "OrderedSet";
    at = 0;
    OrderedSet<String> a = new OrderedSet<String>();
    a.add("k");
    t(() -> new OrderedSet<String>(-1));
    t(() -> new OrderedSet<String>(4, 0));
    t(() -> new OrderedSet<String>(4, 1));
    t(() -> new OrderedSet<String>().first());
    t(() -> a.iterator().remove());
    t(() -> new OrderedSet<String>().iterator().next());
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
  }

  static void intSetErrors() throws Exception {
    name = "IntSet";
    at = 0;
    IntSet a = new IntSet();
    a.add(3);
    t(() -> new IntSet(-1));
    t(() -> new IntSet(4, 0));
    t(() -> new IntSet(4, 1));
    t(() -> new IntSet().first());
    t(() -> a.iterator().remove());
    t(() -> new IntSet().iterator().next());
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
  }

  static void longSetErrors() throws Exception {
    name = "LongSet";
    at = 0;
    LongSet a = new LongSet();
    a.add(3);
    t(() -> new LongSet(-1));
    t(() -> new LongSet(4, 0));
    t(() -> new LongSet(4, 1));
    t(() -> new LongSet().first());
    t(() -> a.iterator().remove());
    t(() -> new LongSet().iterator().next());
    t(() -> a.shrink(-1));
    t(() -> a.ensureCapacity(-9));
  }

  static void intSetAddErrors() throws Exception {
    name = "IntSet add";
    at = 0;
    IntSet a = new IntSet();
    LongSet b = new LongSet();
    ObjectSet<String> o = new ObjectSet<>();
    t(() -> a.addAll(new int[2], 1, 2));
    t(() -> a.addAll(IntArray.with(1, 2), 1, 2));
    t(() -> b.addAll(new long[2], 1, 2));
    t(() -> b.addAll(LongArray.with(1, 2), 1, 2));
    t(() -> o.addAll(new String[2], 1, 2));
    t(() -> o.addAll(Array.with("a", "b"), 1, 2));
  }

  static void orderedSetOrderErrors() throws Exception {
    name = "OrderedSet order";
    at = 0;
    OrderedSet<String> a = new OrderedSet<>();
    a.add("a");
    OrderedMap<String, String> m = new OrderedMap<>();
    m.put("a", "b");
    t(() -> a.removeIndex(1));
    t(() -> a.alterIndex(3, "q"));
    t(() -> m.removeIndex(1));
    t(() -> m.alterIndex(3, "q"));
  }

  static void delayedRemovalArrayErrors() throws Exception {
    name = "DelayedRemovalArray";
    at = 0;
    DelayedRemovalArray<String> a = new DelayedRemovalArray<>();
    a.add("a");
    a.add("b");
    a.begin();
    DelayedRemovalArray<String> b = new DelayedRemovalArray<>();
    t(() -> a.set(0, "x"));
    t(() -> a.insert(0, "x"));
    t(() -> a.insertRange(0, 1));
    t(() -> a.swap(0, 1));
    t(() -> a.pop());
    t(() -> a.sort());
    t(() -> a.sort(String::compareTo));
    t(() -> a.reverse());
    t(() -> a.shuffle());
    t(() -> a.truncate(1));
    t(() -> a.setSize(1));
    t(() -> b.end());
    t(() -> a.get(5));
  }

  static void sortedIntListErrors() throws Exception {
    name = "SortedIntList";
    at = 0;
    SortedIntList<String> a = new SortedIntList<>();
    a.insert(1, "a");
    t(() -> new SortedIntList<String>().iterator().next());
    t(() -> new PooledLinkedList<String>(-1).add("a"));
  }

  static void bitsErrors() throws Exception {
    name = "Bits";
    at = 0;
    Bits a = new Bits();
    t(() -> a.get(-1));
    t(() -> a.set(-1));
    t(() -> a.clear(-1));
    t(() -> a.flip(-1));
    t(() -> a.getAndSet(-1));
  }

  static void poolErrors() throws Exception {
    name = "Pool";
    at = 0;
    Pool<Array<String>> a = new DefaultPool<>(Array::new);
    t(() -> a.free(null));
    t(() -> a.freeAll(null));
    t(() -> Pools.free(null));
    t(() -> Pools.freeAll(null));
    t(() -> Pools.get(Integer.class).obtain());
  }

  static void atomicQueueErrors() throws Exception {
    name = "AtomicQueue";
    at = 0;
    AtomicQueue<String> a = new AtomicQueue<>(2);
    t(() -> new AtomicQueue<String>(0));
    t(() -> new AtomicQueue<String>(-1));
  }

  static void jsonValueErrors() throws Exception {
    name = "JsonValue";
    at = 0;
    JsonValue a = new JsonReader().parse("{a:[1,2],b:tx,c:true,d:null,e:{f:1.5,g:abc}}");
    t(() -> a.get("a").asInt());
    t(() -> a.get("a").asFloat());
    t(() -> a.get("a").asDouble());
    t(() -> a.get("a").asLong());
    t(() -> a.get("a").asBoolean());
    t(() -> a.get("a").asByte());
    t(() -> a.get("a").asShort());
    t(() -> a.get("a").asChar());
    t(() -> a.get("a").asString());
    t(() -> a.get("b").asInt());
    t(() -> a.get("b").asBoolean());
    t(() -> a.get("b").asStringArray());
    t(() -> a.get("e").asIntArray());
    t(() -> a.get("e").asFloatArray());
    t(() -> a.get("b").asDoubleArray());
    t(() -> a.get("b").asLongArray());
    t(() -> a.get("b").asBooleanArray());
    t(() -> a.get("b").asByteArray());
    t(() -> a.get("b").asShortArray());
    t(() -> a.get("b").asCharArray());
    t(() -> a.require(9));
    t(() -> a.require("zz"));
    t(() -> a.getString("zz"));
    t(() -> a.getInt("zz"));
    t(() -> a.getFloat("zz"));
    t(() -> a.getDouble("zz"));
    t(() -> a.getLong("zz"));
    t(() -> a.getBoolean("zz"));
    t(() -> a.getByte("zz"));
    t(() -> a.getShort("zz"));
    t(() -> a.getChar("zz"));
    t(() -> a.getString(9));
    t(() -> a.getInt(9));
    t(() -> a.getFloat(9));
    t(() -> a.getDouble(9));
    t(() -> a.getLong(9));
    t(() -> a.getBoolean(9));
    t(() -> a.getByte(9));
    t(() -> a.getShort(9));
    t(() -> a.getChar(9));
    t(() -> a.get("a").getChild("x"));
    t(() -> a.addChild(new JsonValue(3)));
    t(() -> a.setType(null));
    t(() -> a.iterator().remove());
    t(() -> a.get("e").asString());
    t(() -> a.get("a").get("x"));
  }

  static void jsonErrors() throws Exception {
    name = "Json";
    at = 0;
    Json a = new Json();
    t(() -> a.fromJson(Plain.class, "{zz:3}"));
    t(() -> a.fromJson(Plain.class, "{n:abc}"));
    t(() -> a.fromJson(Plain.class, "{n:[1]}"));
    t(() -> new JsonReader().parse("{a:[1,2"));
    t(() -> new JsonReader().parse("\"a\\qb\""));
    t(() -> a.fromJson(Plain.class, "[1,2]"));
    t(() -> a.fromJson(Picky.class, "{}"));
    t(() -> a.getSerializer(Plain.class).toString());
    t(() -> a.writeObjectEnd());
    t(() -> a.getWriter().toString());
  }

  static void xmlReaderErrors() throws Exception {
    name = "XmlReader";
    at = 0;
    XmlReader.Element a = new XmlReader().parse("<r k='v'><c n='1'>t</c></r>");
    t(() -> a.getAttribute("zz"));
    t(() -> a.getInt("zz"));
    t(() -> a.getFloat("zz"));
    t(() -> a.getBoolean("zz"));
    t(() -> a.getIntAttribute("zz"));
    t(() -> a.getFloatAttribute("zz"));
    t(() -> a.getBooleanAttribute("zz"));
    t(() -> a.get("zz"));
    t(() -> a.getChild(3));
    t(() -> a.removeChild(3));
    t(() -> new XmlReader().parse("<a><b></a>"));
    t(() -> new XmlReader().parse("<a"));
    t(() -> a.getIntAttribute("k"));
  }

  static void base64Errors() throws Exception {
    name = "Base64";
    at = 0;
    String a = "";
    t(() -> Base64Coder.decode("abc"));
    t(() -> Base64Coder.decode("ab*="));
    t(() -> Base64Coder.decodeString("a"));
  }

  static void selectErrors() throws Exception {
    name = "Select";
    at = 0;
    Array<String> a = Array.with("a", "b");
    t(() -> Select.instance().select(a.items, String::compareTo, 3, 2));
    t(() -> Select.instance().selectIndex(a.items, String::compareTo, 1, 0));
  }

  static void mathsErrors() throws Exception {
    name = "Maths";
    at = 0;
    Polygon p = new Polygon();
    t(() -> new Polygon(new float[] {1, 2, 3, 4}));
    t(() -> new Polygon(new float[] {1, 2, 3, 4, 5, 6, 7}));
    t(() -> p.setVertices(new float[2]));
    t(() -> p.setVertex(4, 1, 1));
    t(() -> p.getVertex(5, new Vector2()));
    t(() -> new Polyline(new float[] {1, 2}));
    t(() -> new Polyline(new float[] {1, 2, 3}));
    t(() -> new Matrix3(new float[9]).inv());
    t(() -> new Matrix4(new float[16]).inv());
    t(() -> new Affine2().scale(0, 1).inv());
    t(() -> new Interpolation.BounceOut(1));
    t(() -> new Interpolation.BounceOut(6));
    t(() -> new Interpolation.Bounce(1));
    t(() -> new EarClippingTriangulator().computeTriangles(new float[3]).clear());
    t(() -> GeometryUtils.polygonCentroid(new float[4], 0, 4, new Vector2()));
    t(() -> GeometryUtils.ensureCCW(new float[] {1, 2, 3}));
    t(() -> new Plane(new Vector3(), 2).toString().length());
    t(() -> new Quaternion().set((Quaternion) null));
    t(() -> new RandomXS128(1).nextInt(0));
    t(() -> new RandomXS128(1).nextLong(-1));
    t(() -> MathUtils.log2(-1));
    t(() -> new Bezier<Vector2>(new Vector2(), new Vector2(), new Vector2(), new Vector2(), new Vector2()));
    t(() -> new Bezier<Vector2>(new Vector2()));
    t(() -> new ConvexHull().computePolygon(new float[0], false).clear());
    t(() -> new DelaunayTriangulator().computeTriangles(new float[65536], false).clear());
  }

  static void actorErrors() throws Exception {
    name = "Actor";
    at = 0;
    Actor a = new Actor();
    Group gr = new Group();
    t(() -> a.setZIndex(-1));
    t(() -> a.fire(null));
    t(() -> a.notify(null, false));
    t(() -> a.addListener(null));
    t(() -> a.removeListener(null));
    t(() -> a.addCaptureListener(null));
    t(() -> a.removeCaptureListener(null));
    t(() -> a.hasActions());
    t(() -> a.localToAscendantCoordinates(gr, new Vector2()));
    t(() -> a.localToActorCoordinates(gr, new Vector2()));
    t(() -> gr.localToDescendantCoordinates(a, new Vector2()));
    t(() -> gr.addActorAt(3, null));
    t(() -> gr.getChild(2));
    t(() -> gr.swapActor(1, 2));
    t(() -> gr.removeActorAt(3, true));
    t(() -> a.setScale(Float.NaN));
    t(() -> a.firstAscendant(null));
    t(() -> a.isDescendantOf(null));
    t(() -> a.isAscendantOf(null));
  }

  static void tableErrors() throws Exception {
    name = "Table";
    at = 0;
    Table a = new Table();
    Cell<?> k = a.add();
    t(() -> a.pad((Value) null));
    t(() -> a.padTop((Value) null));
    t(() -> a.padLeft((Value) null));
    t(() -> a.padBottom((Value) null));
    t(() -> a.padRight((Value) null));
    t(() -> a.pad(null, null, null, null));
    t(() -> a.add("text"));
    t(() -> a.add("text", "style"));
    t(() -> a.add("t", "f", Color.RED));
    t(() -> a.add("t", "f", "c"));
    t(() -> a.getRowHeight(3));
    t(() -> a.getColumnWidth(3));
    t(() -> a.setRound(true));
    t(() -> a.getCell(null));
    t(() -> a.setSkin(null));
    t(() -> a.stack((Actor[]) null));
    t(() -> a.background("x"));
    t(() -> k.size((Value) null));
    t(() -> k.width((Value) null));
    t(() -> k.height((Value) null));
    t(() -> k.minSize((Value) null));
    t(() -> k.minWidth((Value) null));
    t(() -> k.minHeight((Value) null));
    t(() -> k.prefSize((Value) null));
    t(() -> k.prefWidth((Value) null));
    t(() -> k.prefHeight((Value) null));
    t(() -> k.maxSize((Value) null));
    t(() -> k.maxWidth((Value) null));
    t(() -> k.maxHeight((Value) null));
    t(() -> k.space((Value) null));
    t(() -> k.spaceTop((Value) null));
    t(() -> k.spaceLeft((Value) null));
    t(() -> k.spaceBottom((Value) null));
    t(() -> k.spaceRight((Value) null));
    t(() -> k.pad((Value) null));
    t(() -> k.padTop((Value) null));
    t(() -> k.padLeft((Value) null));
    t(() -> k.padBottom((Value) null));
    t(() -> k.padRight((Value) null));
    t(() -> k.size(null, Value.zero));
    t(() -> k.minSize(null, Value.zero));
    t(() -> k.prefSize(null, Value.zero));
    t(() -> k.maxSize(null, Value.zero));
    t(() -> k.size(Value.zero, null));
    t(() -> k.minSize(Value.zero, null));
    t(() -> k.prefSize(Value.zero, null));
    t(() -> k.maxSize(Value.zero, null));
    t(() -> k.space(-1));
    t(() -> k.spaceTop(-1));
    t(() -> k.spaceLeft(-1));
    t(() -> k.spaceBottom(-1));
    t(() -> k.spaceRight(-1));
    t(() -> k.space(-1, 0, 0, 0));
    t(() -> k.space(0, -1, 0, 0));
    t(() -> k.space(0, 0, -1, 0));
    t(() -> k.space(0, 0, 0, -1));
    t(() -> k.space(null, Value.zero, Value.zero, Value.zero));
    t(() -> k.space(Value.zero, null, Value.zero, Value.zero));
    t(() -> k.space(Value.zero, Value.zero, null, Value.zero));
    t(() -> k.space(Value.zero, Value.zero, Value.zero, null));
    t(() -> k.pad(null, Value.zero, Value.zero, Value.zero));
    t(() -> k.pad(Value.zero, null, Value.zero, Value.zero));
    t(() -> k.pad(Value.zero, Value.zero, null, Value.zero));
    t(() -> k.pad(Value.zero, Value.zero, Value.zero, null));
  }

  static void containerErrors() throws Exception {
    name = "Container";
    at = 0;
    Container<Actor> a = new Container<>();
    t(() -> a.size((Value) null));
    t(() -> a.width((Value) null));
    t(() -> a.height((Value) null));
    t(() -> a.minSize((Value) null));
    t(() -> a.minWidth((Value) null));
    t(() -> a.minHeight((Value) null));
    t(() -> a.prefSize((Value) null));
    t(() -> a.prefWidth((Value) null));
    t(() -> a.prefHeight((Value) null));
    t(() -> a.maxSize((Value) null));
    t(() -> a.maxWidth((Value) null));
    t(() -> a.maxHeight((Value) null));
    t(() -> a.pad((Value) null));
    t(() -> a.padTop((Value) null));
    t(() -> a.padLeft((Value) null));
    t(() -> a.padBottom((Value) null));
    t(() -> a.padRight((Value) null));
    t(() -> a.size(null, Value.zero));
    t(() -> a.minSize(null, Value.zero));
    t(() -> a.prefSize(null, Value.zero));
    t(() -> a.maxSize(null, Value.zero));
    t(() -> a.size(Value.zero, null));
    t(() -> a.minSize(Value.zero, null));
    t(() -> a.prefSize(Value.zero, null));
    t(() -> a.maxSize(Value.zero, null));
    t(() -> a.pad(null, Value.zero, Value.zero, Value.zero));
    t(() -> a.pad(Value.zero, null, Value.zero, Value.zero));
    t(() -> a.pad(Value.zero, Value.zero, null, Value.zero));
    t(() -> a.pad(Value.zero, Value.zero, Value.zero, null));
    t(() -> a.setActor(a));
    t(() -> a.addActor(new Actor()));
    t(() -> a.addActorAt(0, new Actor()));
    t(() -> a.addActorBefore(null, null));
    t(() -> a.addActorAfter(null, null));
    t(() -> a.removeActor(null));
    t(() -> a.removeActorAt(1, true));
  }

  static void widgetsErrors() throws Exception {
    name = "Widgets";
    at = 0;
    ButtonGroup<Button> a = new ButtonGroup<>();
    ScrollPane s = new ScrollPane(new Actor(), new ScrollPane.ScrollPaneStyle());
    Stack st = new Stack();
    Tree<?, ?> t = null;
    t(() -> a.add((Button) null));
    t(() -> a.remove((Button) null));
    t(() -> a.setMinCheckCount(-1));
    t(() -> a.setMaxCheckCount(-1));
    t(() -> a.setChecked(null));
    t(() -> s.addActor(null));
    t(() -> s.addActorAt(0, null));
    t(() -> s.addActorBefore(null, null));
    t(() -> s.addActorAfter(null, null));
    t(() -> s.removeActor(null));
    t(() -> s.removeActorAt(0, true));
    t(() -> s.setStyle(null));
    t(() -> new ScrollPane(new Actor(), (ScrollPane.ScrollPaneStyle) null));
    t(() -> new SplitPane(null, null, false, (SplitPane.SplitPaneStyle) null));
    t(() -> new ProgressBar(5, 1, 1, false, new ProgressBar.ProgressBarStyle()));
    t(() -> new ProgressBar(0, 1, 0, false, new ProgressBar.ProgressBarStyle()));
    t(() -> new ProgressBar(0, 1, 1, false, new ProgressBar.ProgressBarStyle()).setRange(3, 2));
    t(() -> new ProgressBar(0, 1, 1, false, new ProgressBar.ProgressBarStyle()).setStepSize(0));
    t(() -> new ProgressBar(0, 1, 1, false, new ProgressBar.ProgressBarStyle()).setStyle(null));
    t(() -> new Slider(0, 1, 1, false, new Slider.SliderStyle()).setStyle(new ProgressBar.ProgressBarStyle()));
    t(() -> new Touchpad(-1, new Touchpad.TouchpadStyle()));
    t(() -> new Touchpad(1, new Touchpad.TouchpadStyle()).setDeadzone(-1));
    t(() -> new Button(new Button.ButtonStyle()).setStyle(null));
    t(() -> new Window("a", new Window.WindowStyle()));
    t(() -> new Window(null, new Window.WindowStyle()));
    t(() -> new Label("a", new Label.LabelStyle()));
    t(() -> new HorizontalGroup().space(1).getSpace());
    t(() -> new ParticleEffectActor((com.badlogic.gdx.graphics.g2d.ParticleEffect) null, true));
  }

  static void actionsErrors() throws Exception {
    name = "Actions";
    at = 0;
    SequenceAction a = Actions.sequence();
    t(() -> Actions.run(null).act(1));
    t(() -> Actions.repeat(1, null).act(1));
    t(() -> new Skin().get("x", Button.ButtonStyle.class));
    t(() -> new Skin().get(Button.ButtonStyle.class));
    t(() -> new Skin().add("a", null));
    t(() -> new Skin().add(null, "a"));
    t(() -> new Skin().getDrawable("x"));
    t(() -> new Skin().getColor("x"));
    t(() -> new Skin().getFont("x"));
    t(() -> new Skin().getRegion("x"));
    t(() -> new Skin().newDrawable("x"));
    t(() -> new Skin().has(null, Color.class));
    t(() -> new Skin().remove("a", null));
    t(() -> new Skin().optional(null, Color.class));
    t(() -> new NinePatchDrawable().draw(null, 0, 0, 1, 1));
  }

  static void graphicsErrors() throws Exception {
    name = "Graphics";
    at = 0;
    PixmapIO q = null;
    t(() -> Color.valueOf("x"));
    t(() -> Color.valueOf("#1122"));
    t(() -> Colors.get(null));
    t(() -> new VertexAttributes());
    t(() -> new VertexAttributes(new VertexAttribute(1, 3, "a")).get(3));
    t(() -> new VertexAttribute(1, 5, "a"));
    t(() -> new VertexAttribute(4, 5, "a").toString());
    t(() -> Input.Keys.toString(-1));
    t(() -> Input.Keys.toString(300));
    t(() -> new com.badlogic.gdx.graphics.g2d.TextureRegion((Texture) null));
    t(() -> new com.badlogic.gdx.graphics.g2d.TextureRegion().setRegion(0, 0, 1, 1));
    t(() -> new NinePatch(new com.badlogic.gdx.graphics.g2d.TextureRegion[3]));
    t(() -> new NinePatch((com.badlogic.gdx.graphics.g2d.TextureRegion) null));
    t(() -> new com.badlogic.gdx.graphics.g3d.Environment().add(new com.badlogic.gdx.graphics.g3d.environment.BaseLight[] {null}));
    t(() -> new com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute(1));
    t(() -> new com.badlogic.gdx.graphics.g3d.attributes.TextureAttribute(1));
    t(() -> new com.badlogic.gdx.graphics.g3d.attributes.DepthTestAttribute(1));
    t(() -> new com.badlogic.gdx.graphics.g3d.attributes.CubemapAttribute(1));
    t(() -> new com.badlogic.gdx.graphics.g3d.Model().getNode("x").toString());
  }

  static void nodesErrors() throws Exception {
    name = "Nodes";
    at = 0;
    Node a = new Node();
    Node b = new Node();
    a.addChild(b);
    t(() -> b.addChild(a));
    t(() -> a.addChild(a));
    t(() -> b.insertChild(0, a));
    t(() -> a.getChild(3));
    t(() -> a.detach());
    t(() -> b.attachTo(b));
  }

  static void filesErrors() throws Exception {
    name = "Files";
    at = 0;
    FileHandle a = new FileHandle("/no/such/file.txt");
    FileHandle d = new FileHandle("/");
    t(() -> a.read());
    t(() -> a.readString());
    t(() -> a.readBytes());
    t(() -> a.reader());
    t(() -> a.reader("UTF-8"));
    t(() -> a.reader(4));
    t(() -> a.reader(4, "UTF-8"));
    t(() -> a.read(4));
    t(() -> a.map());
    t(() -> a.write(false));
    t(() -> a.writer(false));
    t(() -> a.writeString("x", false));
    t(() -> a.writeBytes(new byte[1], false));
    t(() -> a.copyTo(new FileHandle("/no/such/b")));
    t(() -> a.moveTo(new FileHandle("/no/such/b")));
    t(() -> d.sibling("x"));
    t(() -> d.copyTo(a));
    t(() -> d.readString());
    t(() -> a.length());
    t(() -> new FileHandle("").child("x").path());
    t(() -> d.readBytes(new byte[2], 0, 9));
    t(() -> d.write(false));
  }

  static void languageErrors() throws Exception {
    name = "Language";
    at = 0;
    I18NBundle a = null;
    t(() -> I18NBundle.createBundle(new FileHandle("/no/such")));
    t(() -> new ObjectMap<String, String>().get(null));
    t(() -> PropertiesUtils.load(new ObjectMap<>(), new java.io.StringReader("a=\\uZZ")));
  }

  static class Fi implements com.badlogic.gdx.Files {
    public com.badlogic.gdx.files.FileHandle getFileHandle(String p, com.badlogic.gdx.Files.FileType t) {
      return null;
    }
    public com.badlogic.gdx.files.FileHandle classpath(String p) { return null; }
    public com.badlogic.gdx.files.FileHandle internal(String p) { return null; }
    public com.badlogic.gdx.files.FileHandle external(String p) { return null; }
    public com.badlogic.gdx.files.FileHandle absolute(String p) { return null; }
    public com.badlogic.gdx.files.FileHandle local(String p) { return null; }
    public String getExternalStoragePath() { return ""; }
    public boolean isExternalStorageAvailable() { return false; }
    public String getLocalStoragePath() { return ""; }
    public boolean isLocalStorageAvailable() { return false; }
  }

  public static void main(String[] args) throws Exception {
    Gdx.files = new Fi();
    Gdx.app = new App();
    arrayErrors();
    intArrayErrors();
    floatArrayErrors();
    longArrayErrors();
    shortArrayErrors();
    byteArrayErrors();
    charArrayErrors();
    booleanArrayErrors();
    charArrayTextErrors();
    queueErrors();
    longQueueErrors();
    arrayMapErrors();
    objectMapErrors();
    orderedMapErrors();
    intMapErrors();
    longMapErrors();
    intIntMapErrors();
    intFloatMapErrors();
    objectIntMapErrors();
    objectFloatMapErrors();
    objectLongMapErrors();
    objectSetErrors();
    orderedSetErrors();
    intSetErrors();
    longSetErrors();
    intSetAddErrors();
    orderedSetOrderErrors();
    delayedRemovalArrayErrors();
    sortedIntListErrors();
    bitsErrors();
    poolErrors();
    atomicQueueErrors();
    jsonValueErrors();
    jsonErrors();
    xmlReaderErrors();
    base64Errors();
    selectErrors();
    mathsErrors();
    actorErrors();
    tableErrors();
    containerErrors();
    widgetsErrors();
    actionsErrors();
    graphicsErrors();
    nodesErrors();
    filesErrors();
    languageErrors();
  }
}
