/* Run the cases of ../probe.tsx on a phone, and compare them with React Native's answers.
 *
 *   ZIRAN_DISTRIBUTION=direct ./ziran build tests/coverage/react-native/probe.tsx -o build/rn-own/probe.zx
 *   ZIRAN_ANDROID_MANIFEST=tests/coverage/react-native/android/probe.xml ZIRAN_ANDROID_ABIS=armeabi-v7a \
 *     ./ziran zx2apk build/rn-own/probe.zx -o build/rn-own/probe.apk
 *   ANDROID_SERIAL=... node --experimental-transform-types tests/coverage/react-native/android/probe.ts \
 *     build/rn-own/probe.apk [OUTPUT]
 *
 * The phone must be awake and unlocked. The app is removed at the end. */
import { execFileSync, spawn } from "node:child_process";
import fs from "node:fs";
import path from "node:path";
import { imageServer } from "../image-server.ts";

const app = "org.ziran.rnprobe";
const [apk, output] = process.argv.slice(2);
const serial = process.env.ANDROID_SERIAL;
if (!apk || !serial) {
  throw Error("Usage: ANDROID_SERIAL=... probe.ts APK [OUTPUT]");
}
const adb = (...words: string[]) =>
  execFileSync("adb", ["-s", serial, ...words], { encoding: "utf8", timeout: 180000 });
const here = import.meta.dirname;
const wanted: Record<string, string> = JSON.parse(
  fs.readFileSync(path.join(here, "../expected.json"), "utf8")
).cases;

const server = await imageServer("/phone");
const measured = new Map<string, string>();
let tail = "";
adb("install", "-r", apk);
try {
  adb("reverse", "tcp:8791", `tcp:${server.port}`);
  adb("logcat", "-c");
  const log = spawn("adb", ["-s", serial, "logcat", "-v", "raw"], {
    stdio: ["ignore", "pipe", "ignore"]
  });
  adb("shell", "am", "start", "-W", "-n", `${app}/com.ziran.app.ZxActivity`);
  await new Promise<void>((done, fail) => {
    let limit = setTimeout(done, 120000);
    let part = "";
    let parts = "";
    log.stdout.on("data", (data) => {
      part += data;
      const lines = part.split("\n");
      part = lines.pop()!;
      for (const printed of lines) {
        const [, kind, rest] = /^(part|last) (.*)$/.exec(printed) ?? [];
        if (kind === "part") {
          parts += rest;
          continue;
        }
        const line = kind ? parts + rest : printed;
        parts = kind ? "" : parts;
        if (line.startsWith('case ["')) {
          try {
            const [id, text] = JSON.parse(line.slice(5));
            measured.set(id, text);
          } catch (error) {
            fail(error);
            return;
          }
          clearTimeout(limit);
          limit = setTimeout(done, 90000);
        } else if (line.trim() === "complete") {
          clearTimeout(limit);
          done();
        } else {
          tail = (tail + line + "\n").slice(-6000);
        }
      }
    });
  });
  log.kill();
} finally {
  adb("reverse", "--remove", "tcp:8791");
  adb("uninstall", app);
  server.close();
}
for (const [name, hits] of server.seen) {
  const id = `${name} request`;
  const log = measured.get(id);
  if (log?.startsWith("[")) {
    measured.set(id, JSON.stringify([hits, JSON.parse(log)]));
  }
}
const ids = Object.keys(wanted);
const missing = ids.filter((id) => !measured.has(id));
const different = ids.filter(
  (id) => measured.has(id) && measured.get(id) !== wanted[id]
);
if (output) {
  fs.writeFileSync(
    output,
    JSON.stringify(
      {
        missing,
        different: different.map((id) => [id, wanted[id], measured.get(id)]),
        tail
      },
      null,
      1
    )
  );
}
console.log(
  `${ids.length} cases, ${measured.size} measured, ${different.length} differ, ${missing.length} missing`
);
