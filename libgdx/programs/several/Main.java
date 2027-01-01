package several;

import com.badlogic.gdx.*;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.assets.loaders.resolvers.*;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Mesh;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.TextureArray;
import com.badlogic.gdx.graphics.TextureArrayData;
import com.badlogic.gdx.graphics.VertexAttribute;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g2d.*;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.NinePatch;
import com.badlogic.gdx.graphics.g2d.ParticleEffect;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g3d.*;
import com.badlogic.gdx.graphics.g3d.attributes.*;
import com.badlogic.gdx.graphics.g3d.environment.*;
import com.badlogic.gdx.graphics.g3d.particles.*;
import com.badlogic.gdx.graphics.g3d.particles.emitters.*;
import com.badlogic.gdx.graphics.g3d.particles.influencers.*;
import com.badlogic.gdx.graphics.g3d.utils.*;
import com.badlogic.gdx.graphics.glutils.*;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.math.BSpline;
import com.badlogic.gdx.math.Bezier;
import com.badlogic.gdx.math.CatmullRomSpline;
import com.badlogic.gdx.math.Matrix4;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.actions.*;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.actions.SequenceAction;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.ui.Button;
import com.badlogic.gdx.scenes.scene2d.ui.ButtonGroup;
import com.badlogic.gdx.scenes.scene2d.ui.List;
import com.badlogic.gdx.scenes.scene2d.ui.SelectBox;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.ui.Stack;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.WidgetGroup;
import com.badlogic.gdx.utils.*;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.BooleanArray;
import com.badlogic.gdx.utils.ByteArray;
import com.badlogic.gdx.utils.CharArray;
import com.badlogic.gdx.utils.DelayedRemovalArray;
import com.badlogic.gdx.utils.FloatArray;
import com.badlogic.gdx.utils.I18NBundle;
import com.badlogic.gdx.utils.IdentitySet;
import com.badlogic.gdx.utils.IntArray;
import com.badlogic.gdx.utils.IntSet;
import com.badlogic.gdx.utils.JsonMatcher;
import com.badlogic.gdx.utils.LongArray;
import com.badlogic.gdx.utils.LongSet;
import com.badlogic.gdx.utils.ObjectSet;
import com.badlogic.gdx.utils.OrderedSet;
import com.badlogic.gdx.utils.ShortArray;
import com.badlogic.gdx.utils.SnapshotArray;
import java.util.Random;

/** Methods that take any number of values. */
public class Main {
  static String log = "";
  static void p(Object o) { System.out.println(o); }
  public static void main(String[] s) throws Exception {
    Array<String> a = new Array<>();
    a.addAll("a", "b");
    a.addAll("c");
    a.addAll(new String[] {"d", "e"});
    a.addAll();
    a.addAll(new String[] {"x", "y", "z"}, 1, 2);
    a.addAll(Array.with("q", "r"), 1, 1);
    p(a);
    IntArray ia = new IntArray();
    ia.addAll(1, 2, 3);
    ia.addAll(4);
    ia.addAll(new int[] {5, 6});
    ia.addAll(new int[] {7, 8, 9}, 1, 1);
    ia.addAll(IntArray.with(3, 4));
    p(ia + " " + IntArray.with(1, 2) + IntArray.with(new int[] {3}));
    FloatArray fa = new FloatArray();
    fa.addAll(1f, 2f, 3f);
    fa.addAll(4f);
    fa.addAll(new float[] {5, 6});
    p(fa.size + " " + fa.get(4) + FloatArray.with(1, 2).size);
    LongArray la = new LongArray();
    la.addAll(1L, 2L, 3L);
    la.addAll(new long[] {5});
    p(la + " " + LongArray.with(1, 2));
    ShortArray sa = new ShortArray();
    sa.addAll((short) 1, (short) 2, (short) 3);
    sa.addAll(new short[] {5});
    p(sa + " " + ShortArray.with((short) 1, (short) 2));
    ByteArray ba = new ByteArray();
    ba.addAll((byte) 1, (byte) 2, (byte) 3);
    ba.addAll(new byte[] {5});
    p(ba + " " + ByteArray.with((byte) 1, (byte) 2));
    CharArray ca = new CharArray();
    ca.addAll('a', 'b', 'c');
    ca.addAll(new char[] {'d'});
    p(ca + " " + CharArray.with('x', 'y'));
    CharArray cb = new CharArray();
    cb.appendAll("k", "l", 3);
    p(cb);
    BooleanArray bo = new BooleanArray();
    bo.addAll(true, false, true);
    bo.addAll(new boolean[] {true});
    p(bo + " " + BooleanArray.with(true, false));
    ObjectSet<String> os = new ObjectSet<>();
    os.addAll("a", "b", "c");
    os.addAll(new String[] {"d"});
    p(os.size + " " + ObjectSet.with("a", "b").size + ObjectSet.with(new String[] {"a"}).size);
    IntSet is = new IntSet();
    is.addAll(1, 2, 3);
    is.addAll(new int[] {4});
    p(is.size + " " + IntSet.with(1, 2).size + IntSet.with(new int[] {1}).size);
    LongSet ls = new LongSet();
    ls.addAll(1L, 2L, 3L);
    ls.addAll(new long[] {4});
    p(ls.size + " " + LongSet.with(1, 2).size);
    p(OrderedSet.with("b", "a") + " " + SnapshotArray.with("b", "a") + DelayedRemovalArray.with("b", "a")
        + IdentitySet.with("b", "a").size);
    OrderedSet<String> od = new OrderedSet<>();
    od.addAll("z", "y");
    p(od);
    SnapshotArray<String> sn = new SnapshotArray<>();
    sn.addAll("z", "y");
    p(sn);
    InputMultiplexer im = new InputMultiplexer(new InputAdapter(), new InputAdapter());
    p(im.size());
    im.setProcessors(new InputAdapter(), new InputAdapter(), new InputAdapter());
    p(im.size());
    im.setProcessors(new InputProcessor[] {new InputAdapter()});
    p(im.size());
    p(new InputMultiplexer().size());
    Animation<String> an = new Animation<>(1f, "a", "b", "c");
    p(an.getKeyFrame(1.5f) + an.getKeyFrames().length);
    Animation<String> ao = new Animation<>(1f, new String[] {"u", "v"});
    p(ao.getKeyFrames().length);
    VertexAttributes va = new VertexAttributes(VertexAttribute.Position(), VertexAttribute.ColorPacked());
    p(va.size() + " " + va.vertexSize);
    VertexAttributes vb = new VertexAttributes(new VertexAttribute[] {VertexAttribute.Position()});
    p(vb.size());
    Material mt = new Material(ColorAttribute.createDiffuse(Color.RED), IntAttribute.createCullFace(1));
    p(mt.size());
    Material mu =
        new Material("name", ColorAttribute.createDiffuse(Color.RED), IntAttribute.createCullFace(1));
    p(mu.size() + mu.id);
    mu.set(FloatAttribute.createShininess(1), FloatAttribute.createAlphaTest(2), new BlendingAttribute(1f),
        DepthTestAttribute.class.cast(new DepthTestAttribute()), FloatAttribute.createShininess(3));
    p(mu.size());
    mu.set(new Attribute[] {FloatAttribute.createShininess(1)});
    p(mu.size());
    Environment en = new Environment();
    en.add(new DirectionalLight().set(1, 1, 1, 0, 1, 0), new PointLight().set(1, 1, 1, 0, 1, 0, 1));
    BaseLight bl = new DirectionalLight();
    en.add(bl);
    en.add(new BaseLight[] {new SpotLight()});
    p(en.size());
    en.remove(bl, new PointLight());
    p(en.size());
    BSpline<Vector2> bs = new BSpline<>();
    CatmullRomSpline<Vector2> cr = new CatmullRomSpline<>();
    Bezier<Vector2> bz = new Bezier<>(new Vector2(0, 0), new Vector2(1, 1), new Vector2(2, 0));
    p(bz.valueAt(new Vector2(), 0.5f));
    bz.set(new Vector2(0, 0), new Vector2(4, 4));
    p(bz.valueAt(new Vector2(), 0.5f));
    Bezier<Vector2> by = new Bezier<>(new Vector2[] {new Vector2(0, 0), new Vector2(2, 2)});
    p(by.points.size);
    SequenceAction sq = Actions.sequence(Actions.delay(1), Actions.delay(2), Actions.delay(3),
        Actions.delay(4), Actions.delay(5), Actions.delay(6));
    p(sq.getActions().size);
    p(Actions.sequence(new Action[] {Actions.delay(1), Actions.delay(2)}).getActions().size);
    p(Actions
            .parallel(Actions.delay(1), Actions.delay(2), Actions.delay(3), Actions.delay(4),
                Actions.delay(5), Actions.delay(6))
            .getActions()
            .size);
    p(Actions.sequence().getActions().size);
    WidgetGroup wg = new WidgetGroup(new Actor(), new Actor());
    p(wg.getChildren().size);
    Stack st = new Stack(new Actor(), new Actor(), new Actor());
    p(st.getChildren().size);
    p(new Stack().getChildren().size);
    p(new WidgetGroup(new Actor[] {new Actor()}).getChildren().size);
    JsonMatcher jm = new JsonMatcher("(a)", "(c)");
    p(jm != null);

    ResolutionFileResolver.Resolution r1 = new ResolutionFileResolver.Resolution(1, 2, "a"),
                                      r2 = new ResolutionFileResolver.Resolution(3, 4, "b");
    ResolutionFileResolver rr = new ResolutionFileResolver(new AbsoluteFileHandleResolver(), r1, r2);
    p(rr != null);
    ParallelArray pa = new ParallelArray(4);
    ParallelArray.FloatChannel fc = pa.addChannel(new ParallelArray.ChannelDescriptor(1, float.class, 2));
    pa.addElement(1f, 2f);
    pa.addElement(new Object[] {3f, 4f});
    p(pa.size + " " + fc.data[2]);
    ParallelArray.ObjectChannel<String> oc =
        pa.addChannel(new ParallelArray.ChannelDescriptor(2, String.class, 1));
    oc.add(0, "s");
    p(oc.data[0]);
    fc.add(0, 7f, 8f);
    p("" + fc.data[1]);
    ParallelArray.IntChannel ic = pa.addChannel(new ParallelArray.ChannelDescriptor(3, int.class, 2));
    ic.add(0, 7, 8);
    p(ic.data[1]);
    DynamicsInfluencer di = new DynamicsInfluencer(
        new DynamicsModifier.BrownianAcceleration(), new DynamicsModifier.CentripetalAcceleration());
    p(di.velocities.size);
    ModelInfluencer mi = new ModelInfluencer.Random(new Model(), new Model());
    p(mi.models.size);
    p(new ModelInfluencer.Single(new Model(), new Model()).models.size);
    ParticleController pc =
        new ParticleController("c", new RegularEmitter(), null, new ScaleInfluencer(), di);
    p(pc.influencers.size);
    ParticleControllerInfluencer pi = new ParticleControllerInfluencer.Random(pc, pc);
    p(pi.templates.size);
    p(new ParticleControllerInfluencer.Single(pc, pc).templates.size);
    com.badlogic.gdx.graphics.g3d.particles.ParticleEffect pe =
        new com.badlogic.gdx.graphics.g3d.particles.ParticleEffect(pc, pc);
    p(pe.getControllers().size);
    RegionInfluencer ri = new RegionInfluencer.Single(new TextureRegion());
    p(ri.regions.size);
    ri.add(new TextureRegion(), new TextureRegion());
    p(ri.regions.size);
    p(new RegionInfluencer.Random(new TextureRegion()).regions.size + " "
        + new RegionInfluencer.Animated(new TextureRegion()).regions.size);
    MipMapTextureData mm = null;
    if (s.length > 5) mm = new MipMapTextureData(null, null);
    Mesh me1 = null;
    if (s.length > 5) me1 = new Mesh(true, 3, 3, VertexAttribute.Position(), VertexAttribute.Normal());
    if (s.length > 5)
      me1.enableInstancedRendering(true, 2, VertexAttribute.Position(), VertexAttribute.Normal());
    if (s.length > 5)
      me1 = new Mesh(
          Mesh.VertexDataType.VertexArray, true, 3, 3, VertexAttribute.Position(), VertexAttribute.Normal());
    if (s.length > 5) new VertexArray(3, VertexAttribute.Position(), VertexAttribute.Normal());
    if (s.length > 5) new VertexBufferObject(true, 3, VertexAttribute.Position(), VertexAttribute.Normal());
    if (s.length > 5)
      new VertexBufferObjectSubData(true, 3, VertexAttribute.Position(), VertexAttribute.Normal());
    if (s.length > 5)
      new VertexBufferObjectWithVAO(true, 3, VertexAttribute.Position(), VertexAttribute.Normal());
    if (s.length > 5) new InstanceBufferObject(true, 3, VertexAttribute.Position(), VertexAttribute.Normal());
    if (s.length > 5)
      new InstanceBufferObjectSubData(true, 3, VertexAttribute.Position(), VertexAttribute.Normal());
    if (s.length > 5) new TextureArray("a", "b");
    if (s.length > 5) new TextureArray(Gdx.files.internal("a"), Gdx.files.internal("b"));
    if (s.length > 5) new TextureArray(true, Gdx.files.internal("a"), Gdx.files.internal("b"));
    if (s.length > 5)
      new TextureArray(true, Pixmap.Format.RGB565, Gdx.files.internal("a"), Gdx.files.internal("b"));
    if (s.length > 5)
      TextureArrayData.Factory.loadFromFiles(
          Pixmap.Format.RGB565, true, Gdx.files.internal("a"), Gdx.files.internal("b"));
    ModelInstance m3 = null;
    if (s.length > 5) m3 = new ModelInstance(new Model(), "a", "b");
    if (s.length > 5) m3 = new ModelInstance(new Model(), new Matrix4(), "a", "b");
    if (s.length > 5) new NinePatch(new TextureRegion(), new TextureRegion(), new TextureRegion());
    MeshBuilder mb = null;
    if (s.length > 5) mb = new MeshBuilder();
    if (s.length > 5) mb.vertex(1f, 2f, 3f);
    Skin sk = null;
    if (s.length > 5) sk = new Skin();
    Table tb = null;
    if (s.length > 5) tb = new Table();
    if (s.length > 5) tb.add(new Actor(), new Actor());
    if (s.length > 5) tb.stack(new Actor(), new Actor());
    if (s.length > 5) tb.add(new Actor[] {new Actor()});
    ButtonGroup<Button> bg = null;
    if (s.length > 5) bg = new ButtonGroup<>(new Button(), new Button());
    if (s.length > 5) bg.add(new Button(), new Button());
    if (s.length > 5) bg.remove(new Button(), new Button());
    List<String> li = null;
    if (s.length > 5) li = new List<>(sk);
    if (s.length > 5) li.setItems("a", "b");
    SelectBox<String> sb = null;
    if (s.length > 5) sb = new SelectBox<String>(sk);
    if (s.length > 5) sb.setItems("a", "b");
    if (s.length > 5) sb.setItems(new String[] {"a"});
    Slider sl = null;
    if (s.length > 5) sl = new Slider(0, 1, 1, false, sk);
    if (s.length > 5) sl.setSnapToValues(0.1f, 1f, 2f);
    I18NBundle ib = null;
    if (s.length > 5) ib = I18NBundle.createBundle(Gdx.files.internal("x"));
    if (s.length > 5) ib.format("k", "a", 1);
    if (s.length > 5) ResolutionFileResolver.choose(r1, r2);
  }
}
