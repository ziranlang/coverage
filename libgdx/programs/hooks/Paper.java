package hooks;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.math.Affine2;
import com.badlogic.gdx.math.Matrix4;

/** A batch that writes down what it is asked to draw. */
public class Paper implements Batch {
  final Color color = new Color(1, 1, 1, 1);
  final Matrix4 projection = new Matrix4(), transform = new Matrix4();
  boolean drawing;

  static void note(String text) { Main.note(text); }
  public void begin() { drawing = true; note("begin"); }
  public void end() { drawing = false; note("end"); }
  public void setColor(Color c) { color.set(c); note("color " + color); }
  public void setColor(float r, float g, float b, float a) { color.set(r, g, b, a); note("color " + color); }
  public Color getColor() { return color; }
  public void setPackedColor(float c) { Color.abgr8888ToColor(color, c); }
  public float getPackedColor() { return color.toFloatBits(); }
  public void draw(Texture t, float x, float y, float ox, float oy, float w, float h, float sx, float sy, float turn,
      int a, int b, int c, int d, boolean fx, boolean fy) { note("picture " + x + " " + y); }
  public void draw(Texture t, float x, float y, float w, float h, int a, int b, int c, int d, boolean fx, boolean fy) {
    note("picture " + x + " " + y);
  }
  public void draw(Texture t, float x, float y, int a, int b, int c, int d) { note("picture " + x + " " + y); }
  public void draw(Texture t, float x, float y, float w, float h, float u, float v, float u2, float v2) {
    note("picture " + x + " " + y);
  }
  public void draw(Texture t, float x, float y) { note("picture " + x + " " + y); }
  public void draw(Texture t, float x, float y, float w, float h) { note("picture " + x + " " + y); }
  public void draw(Texture t, float[] vertices, int from, int count) {
    String line = "letters " + count / 20;
    if (count > 0) line += " " + vertices[from] + " " + vertices[from + 1] + " " + vertices[from + count - 5];
    note(line);
  }
  public void draw(TextureRegion r, float x, float y) { note("region " + x + " " + y); }
  public void draw(TextureRegion r, float x, float y, float w, float h) { note("region " + x + " " + y); }
  public void draw(TextureRegion r, float x, float y, float ox, float oy, float w, float h, float sx, float sy,
      float turn) { note("region " + x + " " + y); }
  public void draw(TextureRegion r, float x, float y, float ox, float oy, float w, float h, float sx, float sy,
      float turn, boolean clockwise) { note("region " + x + " " + y); }
  public void draw(TextureRegion r, float w, float h, Affine2 move) { note("region " + w + " " + h); }
  public void flush() {}
  public void disableBlending() {}
  public void enableBlending() {}
  public void setBlendFunction(int a, int b) {}
  public void setBlendFunctionSeparate(int a, int b, int c, int d) {}
  public int getBlendSrcFunc() { return 0; }
  public int getBlendDstFunc() { return 0; }
  public int getBlendSrcFuncAlpha() { return 0; }
  public int getBlendDstFuncAlpha() { return 0; }
  public Matrix4 getProjectionMatrix() { return projection; }
  public Matrix4 getTransformMatrix() { return transform; }
  public void setProjectionMatrix(Matrix4 m) { projection.set(m); }
  public void setTransformMatrix(Matrix4 m) {
    transform.set(m);
    note("moved " + m.val[Matrix4.M03] + " " + m.val[Matrix4.M13]);
  }
  public void setShader(ShaderProgram s) {}
  public ShaderProgram getShader() { return null; }
  public boolean isBlendingEnabled() { return true; }
  public boolean isDrawing() { return drawing; }
  public void dispose() {}
}
