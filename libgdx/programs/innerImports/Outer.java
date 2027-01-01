package innerImports;

public class Outer {
  public static class Part { public int x = 4; public static int made; public Part() { made++; } public static class Deep { public String s = "deep"; } }
  public interface Face { class Hit { public int n = 7; } int look(Hit h); }
  public enum Way { UP, DOWN }
  static class Base { protected static class Inside { int v = 9; } }
}
