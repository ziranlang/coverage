package staticBlocks;

public class Main {
  static String look(Inside.Deep d) { return d.text; }
  public static void main(String[] a) {
    System.out.println(Later.list.size() + " " + Later.count + " " + Later.NAME + " " + Later.LIMIT);
    Later.count++;
    System.out.println(Later.count + " " + new Later().own + " " + Inside.Deep.made);
    System.out.println(look(new Inside.Deep()) + Inside.Deep.made);
    Later.items[1] = 5;
    System.out.println(Later.items[1] + Here.total + " " + Here.Sub.letters.charAt(0));
  }
}
class Here { static int total; static { for (int i = 0; i < 4; i++) total += i; } static class Sub extends Here { static String letters; static { letters = "q" + total; } } }
