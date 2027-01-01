package annotations;

import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import com.badlogic.gdx.utils.reflect.Annotation;
import com.badlogic.gdx.utils.reflect.ClassReflection;
import com.badlogic.gdx.utils.reflect.Field;
import com.badlogic.gdx.utils.reflect.Method;

public class Main {
  public enum Kind { A, B }
  static final int LIMIT = 7;
  @Retention(RetentionPolicy.RUNTIME)
  static public @interface Note { String name(); int[] values() default {1, 2, 3}; Kind kind() default Kind.A; float size() default 2; Class type() default String.class; }
  @Retention(RetentionPolicy.RUNTIME) @Inherited
  public @interface Kept { }
  @Retention(RetentionPolicy.RUNTIME)
  public @interface Level { int value(); }
  @Retention(RetentionPolicy.RUNTIME)
  public @interface Box { Level[] levels(); Note note() default @Note(name = "inner", values = 9); }
  public @interface Silent { String value() default "x"; }

  @Note(name = "Class" + "!", kind = Kind.B) @Kept @Silent
  static public class Plain {
    public int free;
    @Note(name = "Field", values = {4, LIMIT}, size = 1.5f) @Level(LIMIT * 2) public int marked;
    @Note(name = "Method", values = {}, type = Main.class) public int work(int a) { return a; }
    @Box(levels = {@Level(1), @Level(2)}) public void box() { }
  }
  @Level(3) static public class Child extends Plain { }

  static void show(Note n) throws Exception {
    StringBuilder text = new StringBuilder(n.name()).append(" [");
    for (int v : n.values()) text.append(v).append(' ');
    System.out.println(text + "] " + n.kind() + " " + n.size() + " " + n.type().getName());
  }

  public static void main(String[] args) throws Exception {
    show(ClassReflection.getDeclaredAnnotation(Plain.class, Note.class).getAnnotation(Note.class));
    Field field = ClassReflection.getDeclaredField(Plain.class, "marked");
    for (Annotation a : field.getDeclaredAnnotations()) System.out.println(a.getAnnotationType().getName());
    show(field.getDeclaredAnnotation(Note.class).getAnnotation(Note.class));
    System.out.println(field.getDeclaredAnnotation(Level.class).getAnnotation(Level.class).value());
    Method method = ClassReflection.getMethod(Plain.class, "work", int.class);
    show(method.getDeclaredAnnotation(Note.class).getAnnotation(Note.class));
    System.out.println(method.getDeclaredAnnotation(Level.class) + " " + method.isAnnotationPresent(Note.class));
    Box box = ClassReflection.getMethod(Plain.class, "box").getDeclaredAnnotation(Box.class).getAnnotation(Box.class);
    for (Level level : box.levels()) System.out.println("level " + level.value());
    show(box.note());
    Annotation[] all = ClassReflection.getAnnotations(Child.class);
    for (Annotation a : all) System.out.println(a.getAnnotationType().getSimpleName() + " " + (a.getAnnotation(Kept.class) != null));
    System.out.println(ClassReflection.isAnnotationPresent(Child.class, Kept.class) + " " + ClassReflection.isAnnotationPresent(Child.class, Note.class)
        + " " + ClassReflection.isAnnotation(Note.class) + " " + ClassReflection.isInterface(Note.class));
    System.out.println(ClassReflection.getDeclaredAnnotation(Plain.class, Silent.class));
  }
}
