package imports;

import static com.badlogic.gdx.math.MathUtils.*;
import static com.badlogic.gdx.scenes.scene2d.actions.Actions.*;

import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;

/** One name as a static import and as a class. */
public class Main {
  static String log = "";
  public static void main(String[] s) {
    Actor a = new Actor();
    a.addAction(Actions.sequence(moveTo(3, 4), Actions.alpha(0.5f)));
    a.act(1);
    a.act(1);
    a.act(1);
    System.out.println(
        a.getX() + " " + a.getY() + " " + a.getColor().a + " " + clamp(5, 1, 3) + MathUtils.clamp(5, 1, 4));
  }
}
