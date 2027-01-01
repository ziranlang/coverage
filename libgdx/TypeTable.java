import java.io.*;
import java.lang.reflect.*;
import java.util.*;
import java.util.jar.JarFile;
import java.util.regex.*;
import java.util.spi.ToolProvider;
import java.util.stream.Collectors;

/**
 * Write the member types of a Java library for the Java frontend: every class that a
 * program or an inherited signature can name, with its public and protected members.
 * "~" stands for the package prefix on the second line. The classes of the JDK that the
 * library makes itself follow. A class with "l" has a constructor that calls methods of
 * the new object which a subclass can replace.
 */
class TypeTable {
    static final Class<?>[] JDK = {java.io.File.class, java.io.FileFilter.class,
        java.io.FilenameFilter.class, java.nio.Buffer.class, java.nio.ByteBuffer.class,
        java.nio.CharBuffer.class, java.nio.DoubleBuffer.class, java.nio.FloatBuffer.class,
        java.nio.IntBuffer.class, java.nio.LongBuffer.class, java.nio.ShortBuffer.class,
        java.nio.channels.FileChannel.MapMode.class,
        java.net.URLConnection.class, java.net.HttpURLConnection.class};
    static final Pattern CALL =
        Pattern.compile("invokevirtual.*// Method ([\\w/$.]+):");
    static final Map<String, Set<String>> calls = new HashMap<>();
    static String prefix;

    /** Find the methods that the constructors of each class call. */
    static void constructors(String jar, List<String> classes) {
        var code = new StringWriter();
        var options = new ArrayList<>(List.of("-c", "-p", "-classpath", jar));
        options.addAll(classes);
        ToolProvider.findFirst("javap").get().run(new PrintWriter(code),
            new PrintWriter(System.err), options.toArray(String[] ::new));
        String type = "";
        boolean constructor = false;
        for (String line : code.toString().split("\n")) {
            Matcher call = CALL.matcher(line);
            if (line.endsWith("{") && !line.startsWith(" ")) {
                type = Pattern.compile("(?:class|interface) ([^ <]+)")
                           .matcher(line)
                           .results()
                           .findFirst()
                           .get()
                           .group(1);
            } else if (line.startsWith("  ") && line.charAt(2) != ' ') {
                constructor = line.contains(" " + type + "(");
            } else if (constructor && call.find()) {
                calls.computeIfAbsent(type, k -> new TreeSet<>()).add(call.group(1));
            }
        }
    }

    static boolean replaceable(Class<?> c, String method) {
        for (; c != null && c != Object.class; c = c.getSuperclass())
            for (Method m : c.getDeclaredMethods())
                if (m.getName().equals(method) && visible(m.getModifiers())
                    && (m.getModifiers() & (Modifier.FINAL | Modifier.STATIC)) == 0)
                    return true;
        return false;
    }

    static boolean callsReplaceable(Class<?> c) throws Exception {
        if (c == null || !c.getName().startsWith(prefix)
            || Modifier.isFinal(c.getModifiers()))
            return false;
        for (String call : calls.getOrDefault(c.getName(), Set.of())) {
            int dot = call.lastIndexOf('.');
            Class<?> owner = dot < 0
                ? c
                : Class.forName(call.substring(0, dot).replace('/', '.'), false,
                      TypeTable.class.getClassLoader());
            if (owner.isAssignableFrom(c)
                && replaceable(owner, call.substring(dot + 1)))
                return true;
        }
        return callsReplaceable(c.getSuperclass());
    }

    static String name(Class<?> c) {
        String n = c.getCanonicalName();
        return n.startsWith(prefix) ? "~" + n.substring(prefix.length()) : n;
    }

    static String type(Type t) {
        if (t instanceof Class<?> c)
            return c.isArray() ? type(c.getComponentType()) + "[]"
                               : c.isPrimitive() ? c.getName() : name(c);
        if (t instanceof ParameterizedType p)
            return type(p.getRawType())
                + Arrays.stream(p.getActualTypeArguments())
                      .map(TypeTable::type)
                      .collect(Collectors.joining(",", "<", ">"));
        if (t instanceof GenericArrayType a)
            return type(a.getGenericComponentType()) + "[]";
        if (t instanceof WildcardType w) {
            Type[] lower = w.getLowerBounds();
            return type(lower.length > 0 ? lower[0] : w.getUpperBounds()[0]);
        }
        return ((TypeVariable<?>) t).getName();
    }

    static String variables(GenericDeclaration d) {
        return d.getTypeParameters().length == 0 ? "" : Arrays.stream(d.getTypeParameters())
            .map(v -> v.getBounds()[0] == Object.class ? v.getName()
                                                        : v.getName() + ":" + type(v.getBounds()[0]))
            .collect(Collectors.joining(",", "<", ">"));
    }

    static boolean visible(int modifiers) {
        return (modifiers & (Modifier.PUBLIC | Modifier.PROTECTED)) != 0;
    }

    static String flags(int modifiers) {
        return (Modifier.isStatic(modifiers) ? "s" : "")
            + (Modifier.isAbstract(modifiers) ? "a" : "");
    }

    static String parameters(Executable e) {
        Type[] types = e.getGenericParameterTypes();
        Class<?>[] raw = e.getParameterTypes();
        var out = new StringJoiner(",", "(", ")");
        for (int i = 0; i < raw.length; i++) {
            String t = type(types.length == raw.length ? types[i] : raw[i]);
            boolean last = e.isVarArgs() && i == raw.length - 1;
            out.add(last ? t.substring(0, t.length() - 2) + "..." : t);
        }
        return out.toString();
    }

    /** Fields of one type share a row. The class itself is spelled ".". The last row has
     *  the names of the other fields, which a method of a subclass can also have. */
    static void members(Class<?> c, String self, StringBuilder out) {
        var fields = new TreeMap<String, TreeSet<String>>();
        var methods = new TreeSet<String>();
        var hidden = new TreeSet<String>();
        for (Field f : c.getDeclaredFields())
            if (visible(f.getModifiers()) && !f.isSynthetic())
                fields
                    .computeIfAbsent("=" + flags(f.getModifiers()) + " " + type(f.getGenericType()),
                        k -> new TreeSet<>())
                    .add(f.getName());
            else if (!Modifier.isStatic(f.getModifiers()) && !f.isSynthetic())
                hidden.add(f.getName());
        for (Method m : c.getDeclaredMethods())
            if (visible(m.getModifiers()) && !m.isSynthetic() && !m.isBridge())
                methods.add(m.getName() + parameters(m) + " " + flags(m.getModifiers())
                    + variables(m) + " " + type(m.getGenericReturnType()));
        for (Constructor<?> k : c.getDeclaredConstructors())
            if (visible(k.getModifiers()) && !k.isSynthetic())
                methods.add("new" + parameters(k) + "  void");
        fields.forEach((type, names) -> methods.add(type + " " + String.join(" ", names)));
        for (String row : methods) {
            String[] parts = row.split(" ", 3);
            if (parts[2].equals(self))
                parts[2] = ".";
            out.append(String.join(" ", parts)).append('\n');
        }
        if (!hidden.isEmpty() && !Modifier.isFinal(c.getModifiers()))
            out.append("- ").append(String.join(" ", hidden)).append('\n');
    }

    static String rows(Class<?> c) throws Exception {
        String self = name(c)
            + (c.getTypeParameters().length == 0 ? ""
                                                 : Arrays.stream(c.getTypeParameters())
                                                       .map(TypeVariable::getName)
                                                       .collect(Collectors.joining(
                                                           ",", "<", ">")));
        var row = new StringBuilder("@")
                      .append(c.isInterface() ? "i" : c.isEnum() ? "e" : "c")
                      .append(flags(c.getModifiers()))
                      .append(callsReplaceable(c) ? "l" : "")
                      .append(" ").append(name(c)).append(variables(c)).append("|");
        if (c.getGenericSuperclass() != null && c.getSuperclass() != Object.class)
            row.append(type(c.getGenericSuperclass()));
        for (Type t : c.getGenericInterfaces())
            row.append("|").append(type(t));
        row.append('\n');
        members(c, self, row);
        return row.toString();
    }

    public static void main(String[] args) throws Exception {
        prefix = args[1];
        var out = new TreeMap<String, String>();
        try (JarFile jar = new JarFile(args[0])) {
            List<String> names =
                jar.stream()
                    .map(e -> e.getName())
                    .filter(f
                        -> f.endsWith(".class")
                            && f.startsWith(prefix.replace('.', '/')))
                    .map(f -> f.substring(0, f.length() - 6).replace('/', '.'))
                    .toList();
            constructors(args[0], names);
            for (String name : names) {
                Class<?> c =
                    Class.forName(name, false, TypeTable.class.getClassLoader());
                if (c.isSynthetic() || c.isAnonymousClass() || c.isLocalClass()
                    || (Modifier.isPrivate(c.getModifiers()) && c.isMemberClass()))
                    continue;
                // A private base passes its public members on.
                for (; c != null && c.getName().startsWith(prefix); c = c.getSuperclass())
                    out.put(name(c), rows(c));
            }
        }
        for (Class<?> c : JDK)
            out.put("~~" + name(c), rows(c));
        // Only its nested class is there.
        out.put("~~java.nio.channels.FileChannel", "@ca java.nio.channels.FileChannel|\n");
        System.out.print("# " + args[2] + "\n" + prefix + "\n" + String.join("", out.values()));
    }
}
