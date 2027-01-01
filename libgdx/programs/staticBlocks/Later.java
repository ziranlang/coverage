package staticBlocks;

import java.util.ArrayList;
import java.util.List;
public class Later {
  static int count = 4; static List<String> list = new ArrayList<String>(); static int[] items = new int[3];
  static final String NAME = "later", LIMIT; final int own;
  static { list.add("x"); LIMIT = "l" + list.size(); count += 2; }
  Later() { own = count; }
}
