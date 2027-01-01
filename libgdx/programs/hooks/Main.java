package hooks;

import com.badlogic.gdx.Application.ApplicationType;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

import shaders.App;
import shaders.Calls;
import shaders.Screen;

/** Subclasses of the actors of scene2d that replace the protected methods of libGDX. */
public class Main {
  static final boolean[] quiet = new boolean[1];
  static BitmapFont font;
  static Paper paper;

  static class Desktop extends App {
    @Override
    public ApplicationType getType() { return ApplicationType.Desktop; }
  }

  static class Window extends Screen {
    @Override
    public void requestRendering() { note("frame"); }
  }

  static void note(String text) { if (!quiet[0]) System.out.println(text); }

  static BitmapFont font() {
    Texture texture = new Texture(new Pixmap(64, 64, Pixmap.Format.RGBA8888));
    BitmapFont.BitmapFontData data = new BitmapFont.BitmapFontData();
    for (int i = 0; i < 95; i++) {
      BitmapFont.Glyph glyph = new BitmapFont.Glyph();
      glyph.id = 32 + i;
      glyph.srcX = i % 8 * 8;
      glyph.srcY = i / 8 % 8 * 8;
      glyph.width = i == 0 ? 0 : 4 + i % 3;
      glyph.height = i == 0 ? 0 : 7;
      glyph.xadvance = 5 + i % 3;
      glyph.yoffset = -7;
      data.setGlyph(glyph.id, glyph);
    }
    data.lineHeight = 10;
    data.capHeight = 7;
    data.xHeight = 5;
    data.ascent = 1;
    data.descent = -2;
    data.down = -10;
    data.spaceXadvance = 5;
    data.missingGlyph = null;
    BitmapFont made = new BitmapFont(data, new TextureRegion(texture), false);
    return made;
  }

  static void part(String name) { System.out.println("-- " + name); }

  static Stage stage() { return new Stage(new ScreenViewport(), paper); }

  static void draw(Stage stage) {
    stage.act(0.125f);
    stage.draw();
  }

  public static void main(String[] args) {
    com.badlogic.gdx.utils.GdxNativesLoader.load();
    Gdx.gl = Gdx.gl20 = new Calls();
    Gdx.app = new Desktop();
    Gdx.graphics = new Window();
    Gdx.input = new Pointers();
    Gdx.files = new Folders();
    paper = new Paper();
    font = font();
    Actors.run();
    Bars.run();
    Buttons.run();
    Fields.run();
    Moves.run();
    Skins.run();
    Labels.run();
    Lists.run();
    Panes.run();
    Titles.run();
    Trees.run();
    Windows.run();
  }
}
