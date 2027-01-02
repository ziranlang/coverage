# Rust coverage

Regenerate `inventory.json` with `python3 -B tests/coverage/rust/refresh.py` from the SDK root. Use `--check` to compare a new extraction with the checked-in inventory. The refresh verifies the Rust 1.95.0 documentation archive and reads the Reference grammar and stable rustdoc paths for core, alloc and std. Distinct public paths count separately, including re-exports. A single path never receives repeated credit for multiple examples. This inventory reflects the pinned Linux x86-64 documentation build.

Build the current Rust frontend and ZX compiler first, as described in `src/compiler/frontends/rust`. The runner uses the toolchain and core sources from that frontend’s `tests/programs.py`. It requires rustc 1.95.0.

```sh
python3 tests/coverage/rust/run.py --output /tmp/rust-report.json
python3 website/scripts/site_reports.py update --report /tmp/rust-report.json --inputs /tmp/rust-report.inputs.json
```

`run.py` assigns Reference productions and core APIs to existing frontend examples. `numbers_probes.py` also generates one executable per integer type and operation group. It reads the operand through a volatile pointer, prints every result as 32 low-to-high hexadecimal digits encoded by A through P, and prints each overflow flag. Every assigned program must match rustc stdout bytes and process exit status on generated C and ZX. A compiler failure, timeout or mismatch fails the assignment. Missing assignments remain untested. Failure to build the reference stops measurement.
