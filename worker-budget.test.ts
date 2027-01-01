import assert from "node:assert/strict";
import { once } from "node:events";
import fs from "node:fs";
import os from "node:os";
import path from "node:path";
import test, { type TestContext } from "node:test";
import { Worker } from "node:worker_threads";
import { caseQueue, workerLimit } from "./worker-budget.ts";

function budget(t: TestContext) {
  const directory = fs.mkdtempSync(path.join(os.tmpdir(), "coverage-budget-"));
  t.after(() => fs.rmSync(directory, { recursive: true, force: true }));
  const file = path.join(directory, "omega-build-budget.json");
  return {
    file,
    set(mode: string, jobs: number) {
      fs.writeFileSync(file, JSON.stringify({ mode, jobs }));
    }
  };
}

test("live jobs and browser mode never increase configured concurrency", (t) => {
  const { file, set } = budget(t);
  assert.equal(workerLimit(2, true, file), 2);
  set("Idle", 8);
  assert.equal(workerLimit(2, true, file), 2);
  set("Balanced", 6);
  assert.equal(workerLimit(6, true, file), 3);
  set("Interactive", 4);
  assert.equal(workerLimit(6, true, file), 1);
  assert.equal(workerLimit(6, false, file), 4);
  set("Idle", 2);
  assert.equal(workerLimit(6, true, file), 2);
  fs.utimesSync(file, 1, 1);
  assert.equal(workerLimit(6, true, file), 6);
  set("Idle", 0);
  assert.equal(workerLimit(6, true, file), 6);
  fs.writeFileSync(file, "{");
  assert.equal(workerLimit(6, true, file), 6);
});
test(
  "busy cases drain, idle workers sleep and capacity wakes them without a completion",
  { timeout: 6000 },
  async (t) => {
    const { file, set } = budget(t);
    set("Idle", 2);
    const queue = caseQueue(3, true, file);
    t.after(() => queue.close());
    const starts: number[] = [];
    const workers = [0, 1, 2].map((index) => {
      const worker = new Worker(
        `const {parentPort} = require('node:worker_threads');
      parentPort.on('message', () => parentPort.postMessage('started'));`,
        { eval: true }
      );
      t.after(async () => {
        await worker.terminate();
      });
      return {
        worker,
        postMessage() {
          starts.push(index);
          worker.postMessage(null);
        }
      };
    });
    const ready = workers.map(({ worker }) => once(worker, "message"));
    workers.forEach(queue.enqueue);
    await Promise.all(ready.slice(0, 2));
    assert.deepEqual(starts, [0, 1]);
    set("Interactive", 4);
    queue.completed();
    queue.enqueue(workers[0]);
    assert.deepEqual(starts, [0, 1]);
    queue.completed();
    await ready[2];
    assert.deepEqual(starts, [0, 1, 2]);
    const resumed = once(workers[0].worker, "message");
    set("Idle", 2);
    await resumed;
    assert.deepEqual(starts, [0, 1, 2, 0]);
  }
);
