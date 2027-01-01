package drawables;

import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.scenes.scene2d.utils.Drawable;
/** The methods with a body in the interface Drawable. */
public class Main {
  static class Own implements Drawable {
    float l, r, t, b, w, h;
    public void draw(Batch batch, float x, float y, float width, float height) {}
    public float getLeftWidth() { return l; } public void setLeftWidth(float v) { l = v; }
    public float getRightWidth() { return r; } public void setRightWidth(float v) { r = v; }
    public float getTopHeight() { return t; } public void setTopHeight(float v) { t = v; }
    public float getBottomHeight() { return b; } public void setBottomHeight(float v) { b = v; }
    public float getMinWidth() { return w; } public void setMinWidth(float v) { w = v; }
    public float getMinHeight() { return h; } public void setMinHeight(float v) { h = v; }
    public void setMinSize(float x, float y) { Drawable.super.setMinSize(x + 1, y); }
    public String toString() { return l + " " + r + " " + t + " " + b + " " + w + " " + h; }
  }
  static class More extends Own { public void setPadding(float p) { System.out.println("mine " + p); } }
  public static void main(String[] args) {
    Own a = new Own(), c = new Own();
    a.setPadding(1, 2, 3, 4); a.setMinSize(7, 8); System.out.println(a);
    c.setPadding(a); System.out.println(c); c.setPadding(5); System.out.println(c);
    Drawable z = new Own() { public void setPadding(Drawable o) { System.out.println("own"); } }; z.setPadding(a); z.setPadding(3); System.out.println(z);
    Drawable d = new Own(); d.setMinSize(2, 3); System.out.println(d); d = new More(); d.setPadding(6); d.setMinSize(1, 2); System.out.println(d);
    try { c.setPadding((Drawable) null); } catch (NullPointerException e) { System.out.println("null"); }
  }
}
