package streams;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.JsonWriter;
import com.badlogic.gdx.utils.ObjectMap;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.DoubleSummaryStatistics;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.DoubleStream;
import java.util.stream.IntStream;
import java.util.stream.LongStream;
import java.util.stream.Stream;

/** Classes of the JDK that programs on libGDX use beside its own collections. */
public class Main {
  interface Try {
    void run() throws Exception;
  }

  static void error(Try action) {
    try {
      action.run();
      System.out.println("fine");
    } catch (Exception e) {
      // The JVM describes the expression that was null.
      boolean empty = e instanceof NullPointerException;
      System.out.println(e.getClass().getSimpleName() + (empty ? "" : " " + e.getMessage()));
    }
  }

  static List<Item> items() {
    List<Item> items = new ArrayList<>();
    items.add(new Item("sword", 30, Item.Kind.ROCK));
    items.add(new Item("bow", 20, Item.Kind.TREE));
    items.add(new Item("axe", 25, Item.Kind.ROCK));
    items.add(new Item("boat", 90, Item.Kind.WATER));
    items.add(new Item("club", 5, Item.Kind.TREE));
    return items;
  }

  static void steps() {
    List<Item> items = items();
    System.out.println(items.stream().filter(x -> x.getPrice() > 20).map(Item::getName).collect(Collectors.toList()));
    System.out.println(items.stream().sorted(Comparator.comparing(Item::getPrice)).map(x -> x.name).collect(Collectors.joining(", ", "<", ">")));
    System.out.println(items.stream().mapToInt(Item::getPrice).sum() + " " + items.stream().mapToInt(x -> x.price).max().getAsInt());
    System.out.println(items.stream().peek(x -> System.out.print(x.name + " ")).anyMatch(x -> x.price == 25));
    System.out.println(items.stream().allMatch(x -> x.price > 5) + " " + items.stream().noneMatch(x -> x.price > 90));
    System.out.println(items.stream().skip(1).limit(2).toList() + " " + items.stream().count());
    System.out.println(items.stream().min(Comparator.comparing(x -> x.name)).get() + " " + items.stream().max(Comparator.comparingInt(x -> x.price)).get());
    System.out.println(Stream.of(5, 3, 5, 1, 3).distinct().sorted().map(String::valueOf).collect(Collectors.joining("-")));
    System.out.println(Stream.of(1, 2, 3, 4, 1).takeWhile(x -> x < 4).toList() + " " + Stream.of(1, 2, 3, 4, 1).dropWhile(x -> x < 3).toList());
    System.out.println(Stream.iterate(1, x -> x * 3).limit(6).toList() + " " + Stream.iterate(1, x -> x < 50, x -> x * 3).count());
    System.out.println(Stream.of(List.of(1, 2), List.of(3)).flatMap(x -> x.stream()).map(x -> x * 2).reduce(0, Integer::sum));
    System.out.println(Stream.concat(Stream.of("a"), Stream.of("b", "c")).reduce((a, b) -> b + a).get());
    System.out.println(Arrays.toString(Stream.of("b", "a").sorted().toArray(String[]::new)));
    System.out.println(Stream.of("x", "yy").mapToInt(String::length).boxed().collect(Collectors.toList()));
    Stream.of("one", "two").map(String::toUpperCase).forEach(System.out::println);
    int[] calls = {0};
    System.out.println(Stream.generate(() -> calls[0]++).filter(x -> x % 7 == 6).findFirst().get() + " " + calls[0]);
    try (Stream<String> s = Stream.of("closed").onClose(() -> System.out.println("close"))) {
      System.out.println(s.findFirst().get());
    }
    error(() -> Stream.of(1).limit(-1));
    error(() -> {
      Stream<Integer> s = Stream.of(1);
      s.count();
      s.count();
    });
    error(() -> Stream.of(1, 2).toList().add(3));
    System.out.println(Stream.builder().add("rope").build().toList());
  }

  static void groups() {
    List<Item> items = items();
    Map<Item.Kind, List<Item>> byKind = items.stream().collect(Collectors.groupingBy(Item::getKind, () -> new TreeMap<>(), Collectors.toList()));
    System.out.println(byKind);
    Map<Boolean, Long> parts = items.stream().collect(Collectors.partitioningBy(x -> x.price > 22, Collectors.counting()));
    System.out.println(parts + " " + parts.get(true));
    Map<String, Integer> prices = items.stream().collect(Collectors.toMap(Item::getName, Item::getPrice));
    System.out.println(new TreeMap<>(prices));
    Map<Integer, Integer> sums = items.stream().collect(Collectors.toMap(x -> x.name.length(), x -> x.price, Integer::sum));
    System.out.println(sums);
    System.out.println(items.stream().collect(Collectors.averagingInt(x -> x.price)) + " " + items.stream().collect(Collectors.summingInt(x -> x.price)));
    System.out.println(items.stream().collect(Collectors.mapping(x -> x.name.charAt(0), Collectors.toSet())).size());
    System.out.println(items.stream().collect(Collectors.maxBy(Comparator.comparing(x -> x.price))).get());
    String both = items.stream().collect(Collectors.teeing(Collectors.counting(), Collectors.summingInt(x -> x.price), (a, b) -> a + ":" + b));
    System.out.println(both);
    int size = items.stream().collect(Collectors.collectingAndThen(Collectors.toList(), x -> x.size()));
    System.out.println(size);
    System.out.println(items.stream().collect(Collectors.summarizingInt(x -> x.price)));
    error(() -> Stream.of("aa", "bb").collect(Collectors.toMap(String::length, x -> x)));
  }

  static void numbers() {
    System.out.println(IntStream.range(0, 5).sum() + " " + IntStream.rangeClosed(1, 5).mapToObj(x -> "n" + x).collect(Collectors.toList()));
    System.out.println(Arrays.toString(IntStream.of(3, 1, 2).sorted().map(x -> x * x).toArray()));
    System.out.println(IntStream.range(0, 10).filter(x -> x % 3 == 0).average().getAsDouble() + " " + IntStream.empty().average());
    System.out.println(IntStream.of(1, 2, 3).summaryStatistics());
    System.out.println(DoubleStream.of(.1, .2, .3, .4, 1e9, -1e9).sum() + " " + DoubleStream.of(1, 2).map(x -> x / 4).max().getAsDouble());
    System.out.println(DoubleStream.of(.1, .2, .7).average().getAsDouble() + " " + IntStream.range(0, 4).asDoubleStream().sum());
    System.out.println(LongStream.rangeClosed(1, 15).reduce(1, (a, b) -> a * b) + " " + LongStream.of(4, 5).count());
    System.out.println(IntStream.iterate(1, x -> x * 2).limit(8).boxed().collect(Collectors.toList()));
    System.out.println(IntStream.of(Integer.MAX_VALUE, 1).sum() + " " + IntStream.range(0, 3).mapToDouble(x -> x * .5).sum());
    IntStream.range(0, 3).forEach(x -> System.out.print(x + ";"));
    System.out.println(IntStream.range(5, 2).count() + " " + IntStream.of(4, 9).anyMatch(x -> x == 9));
  }

  static void optionals() {
    Optional<String> some = Optional.of("a"), none = Optional.empty();
    System.out.println(some + " " + none + " " + some.isPresent() + none.isEmpty() + some.equals(Optional.of("a")));
    System.out.println(some.map(x -> x + "b").orElse("c") + none.map(x -> x + "b").orElse("c") + none.orElseGet(() -> "d"));
    System.out.println(some.filter(x -> x.isEmpty()).isPresent() + " " + some.flatMap(x -> Optional.of(x.length())).get());
    some.ifPresent(x -> System.out.println("has " + x));
    none.ifPresentOrElse(x -> System.out.println("has " + x), () -> System.out.println("none"));
    System.out.println(none.or(() -> Optional.of("other")).get() + Optional.ofNullable(null).isPresent());
    error(() -> none.get());
    error(() -> none.orElseThrow(() -> new IllegalStateException("gone")));
    error(() -> Optional.of(null));
    System.out.println(OptionalInt.of(4) + " " + OptionalInt.empty() + " " + OptionalDouble.of(1.5).getAsDouble() + " " + OptionalInt.empty().orElse(7));
  }

  static void others() {
    EnumSet<Item.Kind> some = EnumSet.of(Item.Kind.WATER, Item.Kind.ROCK);
    some.add(Item.Kind.GRASS);
    System.out.println(some + " " + EnumSet.complementOf(some) + " " + EnumSet.allOf(Item.Kind.class).size() + some.contains(Item.Kind.TREE));
    System.out.println(EnumSet.noneOf(Item.Kind.class) + " " + EnumSet.range(Item.Kind.TREE, Item.Kind.GRASS) + " " + EnumSet.copyOf(some).equals(some));
    for (Item.Kind kind : some) System.out.print(kind.ordinal());
    System.out.println();
    AtomicInteger count = new AtomicInteger(3);
    System.out.println(count.incrementAndGet() + " " + count.getAndAdd(5) + " " + count + " " + count.compareAndSet(9, 1) + count.get());
    System.out.println(count.updateAndGet(x -> x * 10) + " " + count.accumulateAndGet(4, (a, b) -> Math.max(a, b)) + " " + count.getAndUpdate(x -> 0) + count.intValue());
    AtomicLong wide = new AtomicLong(1L << 40);
    System.out.println(wide.addAndGet(5) + " " + wide.getAndIncrement() + " " + wide);
    AtomicBoolean flag = new AtomicBoolean();
    System.out.println(flag.getAndSet(true) + " " + flag + " " + flag.compareAndSet(false, true));
    AtomicReference<String> name = new AtomicReference<>("a");
    System.out.println(name.getAndSet("b") + name.updateAndGet(x -> x + "c") + name);
  }

  /** An order of its own class has the default methods of Comparator, too. */
  static class ByLength implements Comparator<String> {
    public int compare(String a, String b) {
      return Integer.compare(a.length(), b.length());
    }
  }

  static void besides() throws IOException {
    Array<String> names = new Array<>(items().stream().map(Item::getName).toArray(String[]::new));
    System.out.println(names + " " + Item.total(items()) + " " + Item.cheapest(items()));
    ObjectMap<String, Integer> prices = new ObjectMap<>();
    items().forEach(x -> prices.put(x.name, x.price));
    System.out.println(IntStream.range(0, names.size).map(x -> prices.get(names.get(x))).sum());
    System.out.println(MathUtils.round((float) items().stream().mapToDouble(x -> x.price * .5).sum()));
    List<String> words = new ArrayList<>(Arrays.asList("pear", "fig", "kiwi", "apple"));
    words.sort(new ByLength().thenComparing(Comparator.naturalOrder()));
    System.out.println(words);
    words.sort(new ByLength().reversed());
    System.out.println(words);
    StringWriter text = new StringWriter();
    JsonWriter json = new JsonWriter(text);
    json.append("[").append('1').append("x,2]y", 1, 4);
    json.flush();
    System.out.println(text);
    ByteArrayOutputStream bytes = new ByteArrayOutputStream(), copy = new ByteArrayOutputStream();
    bytes.write("h\u00e9!".getBytes("UTF-8"));
    bytes.writeTo(copy);
    System.out.println(copy.toString("UTF-8") + " " + copy.toString("ISO-8859-1") + " " + copy.toString("US-ASCII").length() + " " + copy.size());
  }

  static void together() {
    Map<String, Integer> counts = new ConcurrentHashMap<>();
    for (int i = 0; i < 40; i++) counts.merge("k" + i % 14, i, Integer::sum);
    System.out.println(counts);
    for (String key : counts.keySet()) if (counts.get(key) % 2 == 0) counts.remove(key);
    System.out.println(counts + " " + counts.getOrDefault("k0", -1) + " " + counts.computeIfAbsent("new", x -> 7));
    error(() -> counts.put("x", null));
    error(() -> counts.get(null));
    List<String> listeners = new CopyOnWriteArrayList<>();
    listeners.add("a");
    listeners.add("b");
    for (String x : listeners) listeners.add(x + x);
    System.out.println(listeners);
    ConcurrentLinkedQueue<Integer> queue = new ConcurrentLinkedQueue<>();
    queue.add(1);
    queue.offer(2);
    System.out.println(queue.poll() + " " + queue.peek() + " " + queue);
    UUID id = UUID.fromString("f81d4fae-7dec-11d0-a765-00a0c91e6bf6");
    System.out.println(id + " " + id.hashCode() + " " + id.version() + " " + id.equals(UUID.fromString(id.toString())));
    System.out.println(UUID.randomUUID().toString().length() + " " + UUID.randomUUID().version());
    error(() -> UUID.fromString("nothing"));
  }

  public static void main(String[] args) throws IOException {
    steps();
    groups();
    numbers();
    optionals();
    others();
    besides();
    together();
  }
}
