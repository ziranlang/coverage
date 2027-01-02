# Rust coverage

Regenerate `inventory.json` with `python3 -B tests/coverage/rust/refresh.py` from the SDK root. Use `--check` to compare a new extraction with the checked-in inventory. The refresh verifies the Rust 1.95.0 documentation archive and reads the Reference grammar and stable rustdoc paths for core, alloc and std. Distinct public paths count separately, including re-exports. A single path never receives repeated credit for multiple examples. This inventory reflects the pinned Linux x86-64 documentation build.

Build the current Rust frontend and ZX compiler first, as described in `src/compiler/frontends/rust`. The runner uses the toolchain and core sources from that frontend’s `tests/programs.py`. It requires rustc 1.95.0.

```sh
python3 tests/coverage/rust/run.py --output /tmp/rust-report.json
python3 website/scripts/site_reports.py update --report /tmp/rust-report.json --inputs /tmp/rust-report.inputs.json
```

`run.py` assigns Reference productions and core APIs to existing frontend examples. `numbers_probes.py` also generates one executable per integer type and operation group. It reads the operand through a volatile pointer, prints every result as 32 low-to-high hexadecimal digits encoded by A through P, and prints each overflow flag. Every assigned program must match rustc stdout bytes and process exit status on generated C and ZX. A compiler failure, timeout or mismatch fails the assignment. Missing assignments remain untested. Failure to build the reference stops measurement.

`library_probes.py` emits separate `core`, `alloc` and `std` assignments. It spells out the crate for primitive types, trait calls and type imports. Float comparisons include every bit. Files ending in `-std.rs` use the frontend test harness's full library and target configuration. Each expression emits a value in declaration order. Operations returning overflow flags also emit the flag before the result. All assignments in a program fail if any part of its output or its exit status differs. The optional `--jobs 2` runs two independent programs at a time in separate scratch directories.

The Linux runner holds the Rust and ZX executables open for the entire measurement and checks the compiler, reference, host and library digests before and after execution. If another build replaced a binary, use `update --archive` to retain the original dated measurement. Changes to fixtures or the inventory still invalidate the report.

`public_paths.py` checks primitive re-exports with associated calls and separate operands, the edition-specific preludes through explicit imports, atomic integer operations, and x86-64 SSE2 intrinsics using all 128 output bits. Definitions for other processor architectures stay in the inventory without receiving credit from x86-64 execution.
