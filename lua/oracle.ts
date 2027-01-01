// Builds the pinned official Lua interpreter once in the build folder of the SDK.
import fs from "node:fs";
import path from "node:path";
import { createHash } from "node:crypto";
import { spawnSync } from "node:child_process";

const TOOLS = path.resolve(import.meta.dirname, "../../../build/tools/lua");

type Source = { version: string; url: string; sha256: string };

function run(executable: string, argv: string[], cwd: string) {
  const result = spawnSync(executable, argv, { cwd, encoding: "utf8" });
  if (result.error) {
    throw result.error;
  }
  if (result.status !== 0) {
    throw Error(`${executable} ${argv.join(" ")}\n${result.stderr.slice(-3000)}`);
  }
}

async function download(source: Source) {
  const response = await fetch(source.url);
  if (!response.ok) {
    throw Error(`${source.url}: HTTP ${response.status}`);
  }
  const bytes = Buffer.from(await response.arrayBuffer());
  const digest = createHash("sha256").update(bytes).digest("hex");
  if (digest !== source.sha256) {
    throw Error(
      `${source.url}: SHA-256 ${digest} does not match the pinned ${source.sha256}`
    );
  }
  return bytes;
}

export async function luaOracle(source: Source) {
  const directory = path.join(
    TOOLS,
    `lua-${source.version}-${source.sha256.slice(0, 12)}`
  );
  const executable = path.join(directory, "lua");
  if (fs.existsSync(executable)) {
    return executable;
  }
  fs.mkdirSync(TOOLS, { recursive: true });
  const staging = fs.mkdtempSync(path.join(TOOLS, "staging-"));
  try {
    const archive = path.join(staging, "lua.tar.gz");
    fs.writeFileSync(archive, await download(source));
    run("tar", ["-xzf", archive], staging);
    const sources = path.join(staging, `lua-${source.version}`, "src");
    const files = fs
      .readdirSync(sources)
      .filter((name) => name.endsWith(".c") && !["luac.c", "print.c"].includes(name));
    run(
      process.env.CC ?? "cc",
      ["-std=gnu99", "-O2", "-DLUA_USE_POSIX", "-w", ...files, "-lm", "-o", "lua"],
      sources
    );
    fs.mkdirSync(directory, { recursive: true });
    fs.renameSync(path.join(sources, "lua"), executable);
    return executable;
  } finally {
    fs.rmSync(staging, { recursive: true, force: true });
  }
}
