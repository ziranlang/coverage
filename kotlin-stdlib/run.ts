import fs from "node:fs";
import os from "node:os";
import path from "node:path";
import { createHash } from "node:crypto";
import { grammar } from "../grammar.ts";
import { reference } from "../kotlin/oracle.ts";
import { probes } from "./cases.ts";
import { inventory, report } from "./report.ts";

const root = path.resolve(import.meta.dirname, "../../..");
const ids = new Set(inventory.features.map((f: { id: string }) => f.id));
const unknown = probes.filter(([id]) => !ids.has(id));
if (unknown.length) {
  throw Error(JSON.stringify(unknown));
}
const scratch = fs.mkdtempSync(path.join(os.tmpdir(), "kotlin-library-"));
try {
  // Batch the independent expressions only on the JVM. Keep every ZX image isolated.
  let expected: string[] = [];
  const results = grammar("kotlin", root, scratch, process.env, (dir) => {
    const delimiter = "|END-OF-KOTLIN-PROBE|";
    // Keep JVM main methods below the class-file method size limit.
    const batches: string[][] = [];
    for (let i = 0; i < probes.length; i += 100) {
      const body = probes
        .slice(i, i + 100)
        .map(([, statement]) => `${statement}\nprint("${delimiter}")`)
        .join("\n");
      batches.push([`stdlib${i}`, "stdlib", body]);
    }
    const outputs = reference(dir, batches)
      .map((o) => o.expected)
      .join("")
      .split(delimiter);
    if (
      outputs.pop() !== "" ||
      outputs.length !== probes.length ||
      outputs.some((s) => !s)
    ) {
      throw Error("Invalid JVM oracle output");
    }
    expected = outputs;
    return probes.map(([, statement], i) => ({
      id: `probe${i}`,
      rules: [String(i)],
      input: `fun main() {\n${statement}\n}\n`,
      expected: outputs[i]
    }));
  });
  const { capture, ...measurement } = results.measurement;
  report(
    results.map(({ feature, ...result }, i) => {
      if (feature !== `grammar/${i}`) {
        throw Error("Program order changed");
      }
      return {
        ...result,
        feature: probes[i][0],
        statement: probes[i][1],
        expected: expected[i]
      };
    }),
    {
      ...measurement,
      measured_at: new Date().toISOString(),
      probes_sha256: createHash("sha256").update(JSON.stringify(probes)).digest("hex")
    }
  );
} finally {
  fs.rmSync(scratch, { recursive: true, force: true });
}
