import { library } from "./library.ts";
// Each program targets one exact overload. Keep infrastructure calls uncredited.
export const probes: [string, string][] = [];

function probe(signature: string, expression: string) {
  probes.push(["fun kotlin." + signature, `println(${expression})`]);
}

const numbers: Record<string, string> = {
  Int: "17",
  Long: "17L",
  Double: "17.5",
  Float: "17.5f",
  Byte: "17.toByte()",
  Short: "17.toShort()"
};
for (const [left, a] of Object.entries(numbers)) {
  for (const [right, b] of Object.entries(numbers)) {
    for (const [method, op] of Object.entries({
      plus: "+",
      minus: "-",
      times: "*",
      div: "/",
      rem: "%",
      compareTo: "<"
    })) {
      const rhs = b.replace("17", "3");
      probe(`${left}.${method}(kotlin.${right})`, `${a} ${op} ${rhs}`);
    }
  }
  for (const method of [
    "inc",
    "dec",
    "toInt",
    "toLong",
    "toFloat",
    "toDouble",
    "toByte",
    "toShort",
    "toString"
  ]) {
    if (["Double", "Float"].includes(left) && ["toByte", "toShort"].includes(method)) {
      continue;
    }
    probe(`${left}.${method}()`, `${a}.${method}()`);
  }
  for (const [method, op] of [
    ["unaryMinus", "-"],
    ["unaryPlus", "+"]
  ]) {
    probe(`${left}.${method}()`, op + a);
  }
}
for (const type of ["Int", "Long"]) {
  const suffix = type === "Int" ? "" : "L";
  for (const method of ["and", "or", "xor", "shl", "shr", "ushr"]) {
    const shift = method.includes("sh");
    probe(
      `${type}.${method}(kotlin.${shift ? "Int" : type})`,
      `19${suffix} ${method} 2${shift ? "" : suffix}`
    );
  }
  probe(`${type}.inv()`, `19${suffix}.inv()`);
}
for (const type of ["Double", "Float", "Int", "Long"]) {
  const value = numbers[type];
  probe(`math.abs(kotlin.${type})`, `kotlin.math.abs(-${value})`);
  for (const method of ["min", "max"]) {
    probe(
      `math.${method}(kotlin.${type},kotlin.${type})`,
      `kotlin.math.${method}(-${value},${value})`
    );
  }
}
for (const method of [
  "sqrt",
  "ceil",
  "floor",
  "round",
  "truncate",
  "sign",
  "sin",
  "cos",
  "tan",
  "exp",
  "ln",
  "log10",
  "log2"
]) {
  for (const type of ["Double", "Float"]) {
    probe(`math.${method}(kotlin.${type})`, `kotlin.math.${method}(${numbers[type]})`);
  }
}
for (const method of [
  "trim",
  "trimStart",
  "trimEnd",
  "uppercase",
  "lowercase",
  "reversed"
]) {
  probe(`text.[kotlin.String].${method}()`, `" Abc ".${method}()`);
}
for (const method of ["take", "drop", "takeLast", "dropLast", "substring"]) {
  probe(`text.[kotlin.String].${method}(kotlin.Int)`, `"abcdef".${method}(2)`);
}
for (const method of [
  "toInt",
  "toLong",
  "toFloat",
  "toDouble",
  "toShort",
  "toByte",
  "toIntOrNull",
  "toDoubleOrNull"
]) {
  probe(`text.[kotlin.String].${method}()`, `"-42".${method}()`);
}
for (const method of [
  "isBlank",
  "isNotBlank",
  "isEmpty",
  "isNotEmpty",
  "first",
  "last",
  "firstOrNull",
  "lastOrNull",
  "count"
]) {
  probe(`text.[kotlin.CharSequence].${method}()`, `" Z ".${method}()`);
}
probe("String.get(kotlin.Int)", '"abc"[1]');
probe("String.plus(kotlin.Any?)", '"item" + 4');
probe(
  "text.[kotlin.String].substring(kotlin.Int,kotlin.Int)",
  '"abcdef".substring(1,4)'
);
probes.push(["property kotlin.String.length", 'println("abcd".length)']);
for (const [type, value] of Object.entries({
  ...numbers,
  Boolean: "true",
  Char: "'Z'"
})) {
  for (const method of ["print", "println"]) {
    probes.push([`fun kotlin.io.${method}(kotlin.${type})`, `${method}(${value})`]);
  }
  const array = `${type.toLowerCase()}ArrayOf(${value},${value})`;
  probe(`${type}Array.get(kotlin.Int)`, `${array}[1]`);
  probes.push([`property kotlin.${type}Array.size`, `println(${array}.size)`]);
  for (const method of [
    "first",
    "last",
    "count",
    "isEmpty",
    "isNotEmpty",
    "firstOrNull",
    "lastOrNull",
    ...(type in numbers ? ["average", "sum", "minOrNull", "maxOrNull"] : [])
  ]) {
    probe(`collections.[kotlin.${type}Array].${method}()`, `${array}.${method}()`);
  }
}
probes.push(...library);
