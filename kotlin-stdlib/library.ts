// Each statement uses the receiver and argument types of its declaration.
export const library: [string, string][] = [];

function test(id: string, expression: string) {
  library.push([`fun kotlin.${id}`, `println(${expression})`]);
}

function property(id: string, expression: string) {
  library.push([`property kotlin.${id}`, `println(${expression})`]);
}

const literals: Record<string, (n: number) => string> = {
  Int: (n) => String(n),
  Long: (n) => `${n}L`,
  Byte: (n) => `${n}.toByte()`,
  Short: (n) => `${n}.toShort()`,
  Float: (n) => `${n}.5f`,
  Double: (n) => `${n}.5`,
  Boolean: (n) => String(n === 2),
  Char: (n) => `'${"abcd"[n]}'`
};
const join = '.joinToString("|")';

function operations(
  prefix: string,
  receiver: string,
  item: string,
  key: string,
  sequence = false
) {
  const probe = (signature: string, call: string) =>
    test(`${prefix}.${signature}`, `${receiver}.${call}`);
  const predicate = `kotlin.Function1<${item},kotlin.Boolean>`;
  for (const method of ["any", "none", "singleOrNull"]) {
    probe(`${method}()`, `${method}()`);
  }
  for (const method of [
    "all",
    "any",
    "none",
    "count",
    "first",
    "firstOrNull",
    "last",
    "lastOrNull",
    "find",
    "findLast",
    "indexOfFirst",
    "indexOfLast",
    "single",
    "singleOrNull"
  ]) {
    probe(`${method}(${predicate})`, `${method} { it == ${key} }`);
  }
  for (const method of ["filter", "filterNot", "takeWhile", "dropWhile"]) {
    probe(`${method}(${predicate})`, `${method} { it != ${key} }${join}`);
  }
  for (const method of ["take", "drop"]) {
    probe(`${method}(kotlin.Int)`, `${method}(2)${join}`);
  }
  for (const method of ["elementAt", "elementAtOrNull"]) {
    probe(`${method}(kotlin.Int)`, `${method}(${method === "elementAt" ? 1 : 9})`);
  }
  for (const method of [
    "distinct",
    "toList",
    "toMutableList",
    "asIterable",
    "asSequence"
  ]) {
    probe(`${method}()`, `${method}()${join}`);
  }
  probe(
    `joinToString(kotlin.CharSequence,kotlin.CharSequence,kotlin.CharSequence,kotlin.Int,kotlin.CharSequence,kotlin.Function1<${item},kotlin.CharSequence>?)`,
    join.slice(1)
  );
  const result = sequence ? "T1" : "T0";
  probe(`map(kotlin.Function1<${item},${result}>)`, `map { it == ${key} }${join}`);
  for (const method of ["fold", "runningFold"]) {
    probe(
      `${method}(${result},kotlin.Function2<${result},${item},${result}>)`,
      `${method}(0) { acc, v -> acc + if (v == ${key}) 3 else 1 }${method === "fold" ? "" : join}`
    );
  }
  if (!["kotlin.Double", "kotlin.Float"].includes(item)) {
    for (const method of ["contains", "indexOf", "lastIndexOf"]) {
      probe(`${method}(${item})`, `${method}(${key})`);
    }
  }
  if (item !== "kotlin.Boolean") {
    for (const method of ["max", "min"]) {
      probe(`${method}()`, `${method}()`);
    }
    for (const method of ["sorted", "sortedDescending"]) {
      probe(`${method}()`, `${method}()${join}`);
    }
  }
}

for (const [type, value] of Object.entries(literals)) {
  const factory = `${type.toLowerCase()}ArrayOf`;
  const array = `${factory}(${[3, 2, 1, 3, 1].map(value).join(",")})`;
  const prefix = `collections.[kotlin.${type}Array]`;
  const item = `kotlin.${type}`;
  const probe = (signature: string, call: string) =>
    test(`${prefix}.${signature}`, `${array}.${call}`);
  operations(prefix, array, item, value(2));
  test(`${prefix}.single()`, `${factory}(${value(2)}).single()`);
  property(`${prefix}.lastIndex`, `${array}.lastIndex`);
  property(`${prefix}.indices`, `${array}.indices${join}`);
  for (let i = 1; i <= 5; i++) {
    probe(`component${i}()`, `component${i}()`);
  }
  for (const method of [
    "asList",
    "reversed",
    "reversedArray",
    "copyOf",
    "toTypedArray",
    ...(type === "Boolean" ? [] : ["sortedArray", "sortedArrayDescending"])
  ]) {
    probe(`${method}()`, `${method}()${join}`);
  }
  for (const method of ["takeLast", "dropLast", "copyOf"]) {
    probe(`${method}(kotlin.Int)`, `${method}(3)${join}`);
  }
  probe("getOrNull(kotlin.Int)", "getOrNull(2)");
  probe("copyOfRange(kotlin.Int,kotlin.Int)", `copyOfRange(1,4)${join}`);
  for (const method of ["takeLastWhile", "dropLastWhile"]) {
    probe(
      `${method}(kotlin.Function1<${item},kotlin.Boolean>)`,
      `${method} { it != ${value(2)} }${join}`
    );
  }
  for (const method of ["slice", "sliceArray"]) {
    probe(`${method}(kotlin.ranges.IntRange)`, `${method}(1..3)${join}`);
  }
}
const seq = "sequences.[kotlin.sequences.Sequence<T0>]";
const sequence = "sequenceOf(3,2,1,3,1)";
operations(seq, sequence, "T0", "2", true);
for (const method of [
  "first",
  "last",
  "firstOrNull",
  "lastOrNull",
  "count",
  "maxOrNull",
  "minOrNull"
]) {
  test(`${seq}.${method}()`, `${sequence}.${method}()`);
}
test(`${seq}.single()`, "sequenceOf(7).single()");
test("sequences.sequenceOf(kotlin.Array<OUT T0>)", `${sequence}${join}`);
test("sequences.sequenceOf(T0)", "sequenceOf(8).first()");
for (const type of ["Int", "Long", "Byte", "Short", "Char"]) {
  const left = literals[type];
  for (const right of type === "Char" ? ["Char"] : ["Int", "Long", "Byte", "Short"]) {
    const end = literals[right];
    for (const [method, op] of [
      ["rangeTo", ".."],
      ["rangeUntil", "..<"],
      ["until", "until"],
      ["downTo", "downTo"]
    ]) {
      const owner = method.startsWith("range") ? type : `ranges.[kotlin.${type}]`;
      const down = method === "downTo";
      test(
        `${owner}.${method}(kotlin.${right})`,
        `(${left(down ? 3 : 1)} ${op} ${end(down ? 1 : 3)})${join}`
      );
    }
  }
}
for (const type of ["Int", "Long", "Short", "Byte", "Float", "Double"]) {
  const lit = literals[type],
    t = `kotlin.${type}`;
  for (const method of ["coerceAtLeast", "coerceAtMost"]) {
    test(
      `ranges.[${t}].${method}(${t})`,
      `${lit(2)}.${method}(${lit(method === "coerceAtLeast" ? 3 : 1)})`
    );
  }
  test(`ranges.[${t}].coerceIn(${t},${t})`, `${lit(5)}.coerceIn(${lit(1)},${lit(3)})`);
}
for (const type of ["Float", "Double"]) {
  const t = `kotlin.${type}`,
    f = type === "Float" ? "f" : "";
  for (const method of [
    "acos",
    "asin",
    "atan",
    "acosh",
    "asinh",
    "atanh",
    "cbrt",
    "cosh",
    "sinh",
    "tanh",
    "expm1",
    "ln1p"
  ]) {
    const arg = method === "acosh" ? "2.0" : method === "cbrt" ? "27.0" : "0.5";
    test(`math.${method}(${t})`, `kotlin.math.${method}(${arg}${f})`);
  }
  for (const method of ["atan2", "hypot", "log"]) {
    test(`math.${method}(${t},${t})`, `kotlin.math.${method}(3.0${f},4.0${f})`);
  }
}
const str = "text.[kotlin.String]",
  chars = "text.[kotlin.CharSequence]";
for (const method of ["startsWith", "endsWith"]) {
  test(`${str}.${method}(kotlin.String,kotlin.Boolean)`, `"level".${method}("l")`);
  test(`${chars}.${method}(kotlin.Char,kotlin.Boolean)`, `"level".${method}('l')`);
}
for (const type of ["Char", "String"]) {
  const key = type === "Char" ? "':'" : '":"',
    sub = type === "Char" ? "'+'" : '"+"';
  for (const method of [
    "substringAfter",
    "substringBefore",
    "substringAfterLast",
    "substringBeforeLast"
  ]) {
    test(`${str}.${method}(kotlin.${type},kotlin.String)`, `"a:b:c".${method}(${key})`);
  }
  for (const method of ["indexOf", "lastIndexOf"]) {
    test(
      `${chars}.${method}(kotlin.${type},kotlin.Int,kotlin.Boolean)`,
      `"a:b:c".${method}(${key})`
    );
  }
  for (const method of ["replace", "replaceFirst"]) {
    test(
      `${str}.${method}(kotlin.${type},kotlin.${type},kotlin.Boolean)`,
      `"a:b:c".${method}(${key},${sub})`
    );
  }
  test(
    `${chars}.contains(kotlin.${type === "String" ? "CharSequence" : type},kotlin.Boolean)`,
    `"a:b:c".contains(${key})`
  );
}
for (const method of ["padStart", "padEnd"]) {
  test(`${str}.${method}(kotlin.Int,kotlin.Char)`, `"abc".${method}(5,'_')`);
}
for (const method of ["removePrefix", "removeSuffix", "removeSurrounding"]) {
  test(`${str}.${method}(kotlin.CharSequence)`, `"*abc*".${method}("*")`);
}
for (const method of [
  "toLongOrNull",
  "toShortOrNull",
  "toByteOrNull",
  "toFloatOrNull"
]) {
  test(`${str}.${method}()`, `"-17".${method}()`);
}
for (const method of [
  "any",
  "none",
  "singleOrNull",
  "single",
  "max",
  "min",
  "maxOrNull",
  "minOrNull"
]) {
  test(`${chars}.${method}()`, `"${method === "single" ? "q" : "qrz"}".${method}()`);
}
for (const method of [
  "any",
  "all",
  "none",
  "count",
  "first",
  "last",
  "firstOrNull",
  "lastOrNull",
  "find",
  "findLast",
  "indexOfFirst",
  "indexOfLast",
  "single",
  "singleOrNull"
]) {
  test(
    `${chars}.${method}(kotlin.Function1<kotlin.Char,kotlin.Boolean>)`,
    `"alpha".${method} { it == 'p' }`
  );
}
for (const method of [
  "filter",
  "filterNot",
  "takeWhile",
  "dropWhile",
  "takeLastWhile",
  "dropLastWhile"
]) {
  test(
    `${str}.${method}(kotlin.Function1<kotlin.Char,kotlin.Boolean>)`,
    `"alpha".${method} { it != 'p' }`
  );
}
for (const method of ["toList", "asSequence", "asIterable", "toMutableList"]) {
  test(`${chars}.${method}()`, `"abc".${method}()${join}`);
}
for (const method of ["elementAt", "elementAtOrNull", "getOrNull"]) {
  test(`${chars}.${method}(kotlin.Int)`, `"abc".${method}(1)`);
}
property(`${chars}.lastIndex`, '"abc".lastIndex');
property(`${chars}.indices`, `"abc".indices${join}`);
test(`${chars}.repeat(kotlin.Int)`, '"ab".repeat(3)');
test(`${str}.toCharArray()`, `"xyz".toCharArray()${join}`);
test(`${str}.substring(kotlin.ranges.IntRange)`, '"abcdef".substring(2..4)');
