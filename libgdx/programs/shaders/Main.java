package shaders;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.VertexAttributes.Usage;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g3d.Attributes;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.Renderable;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.environment.PointLight;
import com.badlogic.gdx.graphics.g3d.environment.SpotLight;
import com.badlogic.gdx.graphics.g3d.shaders.DefaultShader;
import com.badlogic.gdx.graphics.g3d.utils.DefaultTextureBinder;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.graphics.g3d.utils.RenderContext;
import com.badlogic.gdx.graphics.glutils.ShaderProgram;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/** A shader with a uniform of its own that changes how DefaultShader binds lights. */
public class Main {
  static class Own extends DefaultShader {
    final int u_extra = register(new Uniform("u_extra"));
    boolean plain;

    Own(Renderable renderable, Config config) {
      super(renderable, config);
    }

    String fields() {
      return dirLightsLoc + " " + dirLightsSize + " " + dirLightsColorOffset + " " + dirLightsDirectionOffset + " / "
          + pointLightsLoc + " " + pointLightsSize + " " + pointLightsColorOffset + " " + pointLightsPositionOffset + " "
          + pointLightsIntensityOffset + " / " + spotLightsLoc + " " + spotLightsSize + " " + spotLightsColorOffset + " "
          + spotLightsPositionOffset + " " + spotLightsDirectionOffset + " " + spotLightsIntensityOffset + " "
          + spotLightsCutoffAngleOffset + " " + spotLightsExponentOffset + " / " + lighting + environmentCubemap + shadowMap
          + " " + directionalLights.length + pointLights.length + spotLights.length + " " + (config.numSpotLights)
          + " " + (u_shadowTexture > u_fogColor) + (ambientCubemap.data.length) + " " + (attributesMask != 0);
    }

    @Override
    protected void bindMaterial(Attributes attributes) {
      System.out.println("material " + attributes.has(ColorAttribute.Diffuse));
      super.bindMaterial(attributes);
    }

    @Override
    protected void bindLights(Renderable renderable, Attributes attributes) {
      System.out.println("lights " + (renderable.environment != null));
      if (!plain) super.bindLights(renderable, attributes);
      System.out.println(set(u_extra, 0.5f, 2f) + " " + (loc(u_extra) >= 0) + " " + (program != null));
    }
  }

  public static void main(String[] args) {
    com.badlogic.gdx.utils.GdxNativesLoader.load();
    Calls calls = new Calls();
    Gdx.gl = Gdx.gl20 = calls;
    Gdx.app = new App();
    Gdx.graphics = new Screen();
    Model model = new ModelBuilder().createBox(1, 2, 3, new Material(ColorAttribute.createDiffuse(Color.RED)),
        Usage.Position | Usage.Normal);
    ModelInstance instance = new ModelInstance(model);
    Renderable renderable = instance.getRenderable(new Renderable());
    renderable.environment = new Environment();
    renderable.environment.set(new ColorAttribute(ColorAttribute.AmbientLight, 0.1f, 0.2f, 0.3f, 1));
    renderable.environment.add(new DirectionalLight().set(0.5f, 0.25f, 1, 0, -1, 0));
    renderable.environment.add(new PointLight().set(Color.GREEN, 1, 2, 3, 4));
    renderable.environment.add(new SpotLight().set(Color.BLUE, 1, 2, 3, 0, 0, 1, 5, 30, 2));
    DefaultShader.Config config = new DefaultShader.Config("vertex", "fragment");
    config.numSpotLights = 2;
    Own shader = new Own(renderable, config);
    System.out.println(shader.fields());
    shader.init();
    System.out.println(shader.fields());
    PerspectiveCamera camera = new PerspectiveCamera(60, 64, 48);
    camera.update();
    RenderContext context = new RenderContext(new DefaultTextureBinder(DefaultTextureBinder.ROUNDROBIN, 1));
    for (int i = 0; i < 3; i++) {
      shader.plain = i == 1;
      calls.log.setLength(0);
      context.begin();
      shader.begin(camera, context);
      shader.render(renderable);
      shader.end();
      context.end();
      System.out.println(calls.log);
    }
    regions();
    ShapeRenderer shapes = new ShapeRenderer(5000, new ShaderProgram("vertex", "fragment"));
    for (int i = 0; i < 2; i++) {
      calls.log.setLength(0);
      shapes.begin(ShapeRenderer.ShapeType.Line);
      if (i == 0) shapes.ellipse(1, 2, 10, 6, 30f);
      else shapes.ellipse(1, 2, 10, 6, 30);
      shapes.end();
      System.out.println(calls.log);
    }
  }

  /** Four floats are texture coordinates, and four ints are pixels. */
  static void regions() {
    Texture texture = new Texture(new Pixmap(8, 4, Pixmap.Format.RGBA8888));
    TextureRegion all = new TextureRegion(texture, 0f, 0f, 1f, 1f);
    TextureRegion one = new TextureRegion(texture, 0, 0, 1, 1);
    System.out.println(all.getRegionWidth() + " " + all.getRegionHeight() + " " + one.getRegionWidth() + " " + one.getU2());
    all.setRegion(0, 0, 1, 2);
    one.setRegion(0f, 0f, 1f, 1f);
    System.out.println(all.getV2() + " " + all.getRegionHeight() + " " + one.getV2() + " " + one.getRegionWidth());
  }
}
