import assert from "node:assert/strict";
import fs from "node:fs";
import os from "node:os";
import path from "node:path";
import test from "node:test";
import { launchPlatformBrowser, runInBrowser } from "./browser.ts";

test("platform programs share Chromium but discard cookies and failed pages", async (t) => {
  const directory = fs.mkdtempSync(path.join(os.tmpdir(), "platform-browser-"));
  t.after(() => fs.rmSync(directory, { recursive: true, force: true }));
  const browser = await launchPlatformBrowser();
  t.after(() => browser.close());
  // Cookies span both loopback ports. A fresh tab alone would leak this value.
  fs.writeFileSync(
    path.join(directory, "first.html"),
    `<script>
    document.cookie = 'fixture=dirty';
    console.log('CASE ' + document.cookie);
    throw Error('fixture failure');
  </script>`
  );
  fs.writeFileSync(
    path.join(directory, "second.html"),
    `<script>
    console.log('CASE ' + (document.cookie || 'clean'));
    console.log('DONE');
  </script>`
  );
  const first = await runInBrowser(directory, "first", browser, 10000);
  assert.match(first.error ?? "", /fixture failure/);
  assert.deepEqual(first.lines, ["CASE fixture=dirty"]);
  assert.equal(browser.contexts().length, 0);
  const second = await runInBrowser(directory, "second", browser, 10000);
  assert.equal(second.error, undefined);
  assert.deepEqual(second.lines, ["CASE clean", "DONE"]);
  assert.equal(browser.contexts().length, 0);
  assert.ok(browser.isConnected());
});
