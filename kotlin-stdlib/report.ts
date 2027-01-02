import fs from "node:fs";
import path from "node:path";

const file = (name: string) => path.join(import.meta.dirname, name);
export const inventory = JSON.parse(fs.readFileSync(file("inventory.json"), "utf8"));
type Result = {
  feature: string;
  status: "pass" | "fail";
  backends: Record<string, string>;
};
export function report(results: Result[], measurement?: unknown) {
  const byId = new Map(results.map((r) => [r.feature, r]));
  const features = inventory.features.map((f: { id: string }) => ({
    ...f,
    status: byId.get(f.id)?.status ?? "untested"
  }));
  const tested = features.filter(
    (f: { status: string }) => f.status !== "untested"
  ).length;
  if (tested !== results.length || byId.size !== tested)
    throw Error("Unknown or duplicate case");
  for (const result of results) {
    if (
      result.status === "pass" &&
      !["compile", "zx", "portable", "native"].every(
        (k) => result.backends[k] === "pass"
      )
    )
      throw Error("Missing backend result");
  }
  const passed = results.filter((r) => r.status === "pass").length;
  const summary = {
    features: features.length,
    tested_features: tested,
    untested_features: features.length - tested,
    cases: tested,
    passed,
    failed: tested - passed,
    inventory_complete: passed === features.length
  };
  const suite = {
    name: inventory.suite,
    sources: inventory.sources,
    summary,
    features,
    results,
    measurement
  };
  fs.writeFileSync(
    file("report.json"),
    JSON.stringify({ suites: [suite] }, null, 2) + "\n"
  );
  console.log(summary);
}
if (import.meta.main && process.argv[2] === "--baseline") {
  if (
    fs.existsSync(file("report.json")) &&
    JSON.parse(fs.readFileSync(file("report.json"), "utf8")).suites[0].results.length
  )
    throw Error("Remove measured report before resetting");
  report([]);
}
