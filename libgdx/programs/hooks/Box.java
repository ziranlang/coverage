package hooks;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.utils.BaseDrawable;

/** A drawable that tells where it is drawn. */
public class Box extends BaseDrawable {
  Box(String name, float width, float height, float pad) {
    setName(name);
    setMinWidth(width);
    setMinHeight(height);
    setLeftWidth(pad);
    setRightWidth(pad + 1);
    setTopHeight(pad);
    setBottomHeight(pad + 2);
  }

  @Override
  public void draw(Batch batch, float x, float y, float width, float height) {
    Main.note(getName() + " " + x + " " + y + " " + width + " " + height);
  }
}
