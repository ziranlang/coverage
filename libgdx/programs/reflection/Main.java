package reflection;

import com.badlogic.gdx.graphics.*;
import com.badlogic.gdx.math.*;
import com.badlogic.gdx.scenes.scene2d.*;
import com.badlogic.gdx.scenes.scene2d.actions.*;
import com.badlogic.gdx.utils.*;
import com.badlogic.gdx.utils.reflect.*;
/** Reflection on the classes of the program itself, and pools, actions and events that find them. */
public class Main {
  static void p(Object o) { System.out.println(o); }
  public static class Bullet implements Pool.Poolable { public int x; public int resets; @Override public void reset() { x = 0; resets++; } }
  public static class Hit extends Event { public int power; }
  public static class Grow extends TemporalAction { public int n; @Override protected void update(float f) { n++; } }
  public static class Hero extends Actor { public int lives = 3; private String nick = "h"; public Hero() { setName("hero"); } public Hero(String nick, int lives) { this.nick = nick; this.lives = lives; } public Hero(int lives) { this.lives = -lives; } public String nick() { return nick; } public int nick(int a) { return a; } public static Hero make(int n) { Hero h = new Hero(); h.lives = n; return h; } public static final int MAX = 9; public static String title = "t"; private int secret(int a) { return a + lives; } }
  abstract static class Shape { public abstract int sides(); }
  public class Inner { public int v; public Inner() { v = k; } public Inner(int a) { v = a + k; } }
  public int k = 5;
  interface Walks { int STEP = 4; void walk(int n); default int twice(int n) { return 2 * n; } }
  static class Cat implements Walks { public Array<String> names = new Array<>(); public int[] marks; protected float w; transient int t; volatile int vo; public void walk(int n) { } void quiet(String... a) { } }
  public static void fail(Runnable r) { try { r.run(); } catch (Exception e) { p(e.getClass().getSimpleName() + ": " + e.getMessage()); } }
  interface Try { void run() throws Exception; }
  public static void t(Try r) { try { r.run(); } catch (Exception e) { p(e.getClass().getSimpleName() + ": " + e.getMessage() + (e.getCause() == null ? "" : " / " + e.getCause().getClass().getSimpleName())); } }
  static String names(Class[] c) { String s = ""; for (Class k : c) s += k.getSimpleName() + " "; return s; }
  static String rows(Class c) { Array<String> l = new Array<>(); for (Method m : ClassReflection.getDeclaredMethods(c)) l.add(m.getName() + "(" + names(m.getParameterTypes()) + ")" + m.getReturnType().getSimpleName() + (m.isPublic() ? "+" : m.isPrivate() ? "-" : m.isProtected() ? "#" : "~") + (m.isStatic() ? "s" : "") + (m.isAbstract() ? "a" : "") + (m.isVarArgs() ? "v" : "")); l.sort(); return l.toString(); }
  static String vars(Class c) { Array<String> l = new Array<>(); for (Field m : ClassReflection.getDeclaredFields(c)) l.add(m.getName() + ":" + m.getType().getSimpleName() + (m.isPublic() ? "+" : m.isPrivate() ? "-" : m.isProtected() ? "#" : "~") + (m.isStatic() ? "s" : "") + (m.isFinal() ? "f" : "") + (m.isTransient() ? "t" : "") + (m.isVolatile() ? "v" : "") + (m.isDefaultAccess() ? "d" : "")); return l.toString(); }
  public static void main(String[] s) throws Exception {
    Pool<Bullet> pool = Pools.get(Bullet.class);
    Bullet a = pool.obtain();
    a.x = 4;
    Pools.free(a);
    Bullet b = Pools.obtain(Bullet.class);
    p((a == b) + " " + b.x + " " + b.resets);
    PoolManager pm = new PoolManager();
    pm.addPool(Bullet.class, new ReflectionPool<>(Bullet.class));
    Bullet c = pm.obtain(Bullet.class);
    pm.free(c);
    p(pm.obtain(Bullet.class) == c);
    p(pm.hasPool(Bullet.class));
    p(pm.getPool(Bullet.class).getFree());
    PoolManager pn = new PoolManager();
    pn.addPool(Bullet.class, Bullet::new);
    p(pn.obtain(Bullet.class).resets);
    Actions.registerAction(Grow.class, Grow::new);
    Grow g = Actions.action(Grow.class);
    g.setDuration(1);
    Actor ac = new Actor();
    ac.addAction(g);
    ac.act(0.5f);
    ac.act(0.6f);
    p(g.n);
    p(ac.getActions().size);
    Hero h = new Hero("z", 2);
    p(ClassReflection.getSimpleName(Hero.class) + ClassReflection.isInstance(Actor.class, h) + ClassReflection.isInstance(Hero.class, new Actor()) + ClassReflection.isAssignableFrom(Actor.class, Hero.class) + ClassReflection.isAssignableFrom(Hero.class, Actor.class) + ClassReflection.isAssignableFrom(Object.class, Hero.class));
    p(ClassReflection.newInstance(Hero.class).getName());
    p(((Hero) ClassReflection.getConstructor(Hero.class, String.class, int.class).newInstance("q", 8)).nick());
    p(((Hero) ClassReflection.getConstructor(Hero.class, int.class).newInstance(8)).lives);
    p(ClassReflection.getConstructors(Hero.class).length);
    p(ClassReflection.getMethod(Hero.class, "nick").invoke(h));
    p(ClassReflection.getMethod(Hero.class, "nick", int.class).invoke(h, 7));
    p(((Hero) ClassReflection.getMethod(Hero.class, "make", int.class).invoke(null, 6)).lives);
    Method se = ClassReflection.getDeclaredMethod(Hero.class, "secret", int.class);
    t(() -> se.invoke(h, 1));
    se.setAccessible(true);
    p(se.invoke(h, 1));
    p(se.isAccessible());
    p(ClassReflection.getField(Hero.class, "MAX").get(null));
    Field ti = ClassReflection.getField(Hero.class, "title");
    ti.set(null, "new");
    p(Hero.title);
    t(() -> ClassReflection.getField(Hero.class, "MAX").set(null, 3));
    t(() -> ClassReflection.getField(Cat.class, "w"));
    t(() -> ClassReflection.getMethod(Cat.class, "walk", float.class));
    t(() -> ClassReflection.getConstructor(Hero.class, float.class));
    t(() -> ClassReflection.forName("no.Such"));
    t(() -> ClassReflection.newInstance(Shape.class));
    Field li = ClassReflection.getField(Hero.class, "lives"); t(() -> li.get(new Actor())); t(() -> li.set(h, "x")); try { li.get(null); } catch (NullPointerException e) { p(e.getClass().getSimpleName()); } p(li.getDeclaringClass() == Hero.class); p(li.getType() == int.class); t(() -> ClassReflection.getMethod(Hero.class, "nick", int.class).invoke(h)); t(() -> ClassReflection.getMethod(Hero.class, "nick").invoke(new Actor()));
    p(rows(Hero.class));
    p(vars(Hero.class));
    p(rows(Cat.class));
    p(vars(Cat.class));
    p(rows(Walks.class));
    p(vars(Walks.class));
    Main o = new Main();
    Constructor ic = ClassReflection.getConstructor(Inner.class, Main.class, int.class);
    p(((Inner) ic.newInstance(o, 3)).v);
    p(names(ic.getParameterTypes()));
    p(ClassReflection.isAbstract(Shape.class) + " " + ClassReflection.isAbstract(Hero.class) + ClassReflection.isInterface(Walks.class) + ClassReflection.isMemberClass(Hero.class) + ClassReflection.isStaticClass(Hero.class) + ClassReflection.isStaticClass(Inner.class) + ClassReflection.isEnum(Hero.class) + ClassReflection.isArray(int[].class) + ClassReflection.isPrimitive(int.class));
    p(names(ClassReflection.getInterfaces(Cat.class)) + ClassReflection.getComponentType(Hero[].class).getSimpleName());
    Field nf = ClassReflection.getField(Cat.class, "names");
    p(nf.getElementType(0).getSimpleName() + nf.getType().getName());
    p(ClassReflection.getField(Cat.class, "marks").getType().getSimpleName());
    p(ClassReflection.forName("reflection.Main$Hero") == Hero.class);
    p(ClassReflection.forName("com.badlogic.gdx.scenes.scene2d.Actor") == Actor.class);
    int[] counts = new int[1]; Actor target = new Actor(); target.addListener(new EventListener() { @Override public boolean handle(Event e) { if (e instanceof Hit) counts[0] += ((Hit) e).power; return false; } }); Hit hit = Pools.obtain(Hit.class); hit.power = 5; target.fire(hit); Pools.free(hit); p(counts[0]);
    Object arr = ArrayReflection.newInstance(Hero.class, 3);
    p(ArrayReflection.getLength(arr));
    ArrayReflection.set(arr, 1, h);
    p(ArrayReflection.get(arr, 1) == h);
  }
}
