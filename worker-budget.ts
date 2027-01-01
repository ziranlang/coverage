import fs from "node:fs";
import type { Worker } from "node:worker_threads";

const budgetPath =
  process.platform === "linux"
    ? `/run/user/${process.getuid!()}/omega-build-budget.json`
    : undefined;

export function workerLimit(maximum: number, browser: boolean, file = budgetPath) {
  if (!file) {
    return maximum;
  }
  try {
    const stat = fs.statSync(file);
    if (Date.now() - stat.mtimeMs > 10000) {
      return maximum;
    }
    const { mode, jobs } = JSON.parse(fs.readFileSync(file, "utf8"));
    if (!Number.isSafeInteger(jobs) || jobs < 1) {
      return maximum;
    }
    let limit = Math.min(maximum, jobs);
    if (browser && mode === "Interactive") {
      limit = 1;
    }
    if (browser && mode === "Balanced") {
      limit = Math.min(limit, 3);
    }
    return limit;
  } catch {
    // Outside Omega, retain the suite's configured parallelism.
    return maximum;
  }
}

// A permit covers one complete case. Park idle threads on their message ports,
// rotating through the batches so even a long interactive session makes progress.
export function caseQueue(maximum: number, browser: boolean, file = budgetPath) {
  const waiting: Pick<Worker, "postMessage">[] = [];
  let active = 0;
  function dispatch() {
    if (!waiting.length) {
      return;
    }
    const limit = workerLimit(maximum, browser, file);
    while (waiting.length && active < limit) {
      active++;
      waiting.shift()!.postMessage(null);
    }
  }
  // Capacity can increase even while all admitted workers are in long cases.
  const timer = setInterval(dispatch, 1000);
  return {
    enqueue(worker: Pick<Worker, "postMessage">) {
      waiting.push(worker);
      dispatch();
    },
    completed() {
      active--;
      dispatch();
    },
    close() {
      clearInterval(timer);
      waiting.length = 0;
    }
  };
}
