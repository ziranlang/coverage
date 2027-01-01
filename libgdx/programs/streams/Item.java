package streams;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/** A file of the program that names no class of libGDX, but gets its collections. */
class Item {
  enum Kind { ROCK, TREE, WATER, GRASS }

  final String name;
  final int price;
  final Kind kind;

  Item(String name, int price, Kind kind) {
    this.name = name;
    this.price = price;
    this.kind = kind;
  }

  String getName() {
    return name;
  }

  int getPrice() {
    return price;
  }

  Kind getKind() {
    return kind;
  }

  public String toString() {
    return name + "/" + price;
  }

  static int total(List<Item> items) {
    return items.stream().mapToInt(Item::getPrice).sum();
  }

  static String cheapest(List<Item> items) {
    return items.stream().sorted(Comparator.comparingInt(Item::getPrice)).limit(2).map(x -> x.name).collect(Collectors.joining("+"));
  }
}
