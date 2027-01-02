import java.util.*;
import java.util.jar.JarFile;
import java.util.stream.Collectors;
import kotlin.Metadata;
import kotlin.metadata.*;
import kotlin.metadata.internal.common.KotlinCommonMetadata;
import kotlin.metadata.jvm.KotlinClassMetadata;
import static kotlin.metadata.Attributes.*;

// Use Kotlin signatures so a JVM facade, bridge or default helper adds no API.
class Inventory {
    static final Set<String> rows = new TreeSet<>();
    static final List<KmClass> classes = new ArrayList<>();
    static final Set<String> hidden = new HashSet<>();

    static String type(KmType t) {
        String name = switch (t.getClassifier()) {
            case KmClassifier.Class c -> c.getName().replace('/', '.');
            case KmClassifier.TypeAlias a -> a.getName().replace('/', '.');
            case KmClassifier.TypeParameter p -> "T" + p.getId();
            default -> throw new IllegalArgumentException("Unknown classifier");
        };
        if (!t.getArguments().isEmpty()) {
            name += t.getArguments().stream().map(a -> a.getType() == null ? "*" :
                (a.getVariance() == KmVariance.INVARIANT ? "" : a.getVariance() + " ") + type(a.getType()))
                .collect(Collectors.joining(",", "<", ">"));
        }
        return name + (isNullable(t) ? "?" : "");
    }

    static String args(List<KmValueParameter> params) {
        return params.stream().map(p -> type(p.getType())).collect(Collectors.joining(",", "(", ")"));
    }

    static String receiver(KmType t) {
        return t == null ? "" : "[" + type(t) + "].";
    }

    static void members(String pkg, String owner, KmDeclarationContainer container) {
        String prefix = pkg + "\t";
        for (var f : container.getFunctions())
            if (getVisibility(f) == Visibility.PUBLIC && getKind(f) != MemberKind.FAKE_OVERRIDE)
                rows.add(prefix + "fun " + owner + receiver(f.getReceiverParameterType()) + f.getName() + args(f.getValueParameters()));
        for (var p : container.getProperties())
            if (getVisibility(p) == Visibility.PUBLIC && getKind(p) != MemberKind.FAKE_OVERRIDE)
                rows.add(prefix + "property " + owner + receiver(p.getReceiverParameterType()) + p.getName());
        for (var a : container.getTypeAliases())
            if (getVisibility(a) == Visibility.PUBLIC) rows.add(prefix + "alias " + owner + a.getName());
    }

    public static void main(String[] args) throws Exception {
        try (var jar = new JarFile(args[0])) {
            for (var entry : Collections.list(jar.entries())) {
                String file = entry.getName();
                if (!file.startsWith("kotlin/")) continue;
                String pkg = file.substring(0, file.lastIndexOf('/')).replace('/', '.');
                if (file.endsWith(".kotlin_builtins")) {
                    var fragment = KotlinCommonMetadata.read(jar.getInputStream(entry).readAllBytes()).getKmModuleFragment();
                    classes.addAll(fragment.getClasses());
                    if (fragment.getPkg() != null) members(pkg, pkg + ".", fragment.getPkg());
                } else if (file.endsWith(".class")) {
                    String name = file.substring(0, file.length() - 6).replace('/', '.');
                    var annotation = Class.forName(name, false, Inventory.class.getClassLoader()).getAnnotation(Metadata.class);
                    if (annotation == null) continue;
                    var metadata = KotlinClassMetadata.readStrict(annotation);
                    if (!annotation.pn().isEmpty()) pkg = annotation.pn();
                    if (metadata instanceof KotlinClassMetadata.Class c) classes.add(c.getKmClass());
                    if (metadata instanceof KotlinClassMetadata.FileFacade f) members(pkg, pkg + ".", f.getKmPackage());
                    if (metadata instanceof KotlinClassMetadata.MultiFileClassPart f) members(pkg, pkg + ".", f.getKmPackage());
                }
            }
        }
        for (var c : classes) if (getVisibility(c) != Visibility.PUBLIC) hidden.add(c.getName());
        outer: for (var c : classes) {
            String raw = c.getName();
            for (String n = raw; ; n = n.substring(0, n.lastIndexOf('.'))) {
                if (hidden.contains(n) || n.startsWith(".")) continue outer;
                if (!n.contains(".")) break;
            }
            String pkg = raw.substring(0, raw.lastIndexOf('/')).replace('/', '.');
            String owner = raw.replace('/', '.');
            rows.add(pkg + "\ttype " + owner);
            members(pkg, owner + ".", c);
            for (var ctor : c.getConstructors())
                if (getVisibility(ctor) == Visibility.PUBLIC) rows.add(pkg + "\tconstructor " + owner + args(ctor.getValueParameters()));
            for (var item : c.getEnumEntries()) rows.add(pkg + "\tentry " + owner + "." + item);
        }
        rows.forEach(System.out::println);
    }
}
