# Pascal Script

`python3 tests/coverage/pascalscript/refresh.py` regenerates the inventory from
the checksum-pinned RemObjects `TPSPasToken` declaration. It includes trivia,
literals, punctuation, operators and keywords, including reserved tokens.
EOF and commented-out entries are excluded. The same revision supplies the
standard functions, procedures, types, enumeration values and constants from
`DefineStandardTypes` and `DefineStandardProcedures`. Public registrations in
`RegisterStandardProcs` must resolve to these declarations. Conditional variants
share one case-insensitive name. Private dispatch helpers and host plug-ins are
outside the public library.

`node tests/coverage/run.ts pascalscript` runs each hand-written fixture as
both `.ps` and `.script`. `WriteLn` is the console probe. The expected stdout
in `cases.ts` is independent of Ziran and includes a final newline added by
the runner. Each fixture must build a fresh image and match stdout and zero
exit status on both `ziran run image.zx` and `ziran run source`. A failed
build skips the image stage. Each assigned entry gets one result per suffix.
A failure on either suffix fails the token. Tokens without fixtures receive
no credit. Use `--only block,names` for a sample, `--inventory-only` for no
observations or `--require-complete` to reject any gap.

To refresh the local site, run these commands from the repository root.
The runner saves JSON before returning a nonzero status for new failures.

```sh
python3 scripts/site_coverage.py capture pascalscript --output "$TMPDIR/ps-inputs.json"
node tests/coverage/run.ts pascalscript --output "$TMPDIR/ps-report.json"
python3 website/scripts/site_reports.py update --inputs "$TMPDIR/ps-inputs.json" --report "$TMPDIR/ps-report.json"
```

The standard library fixtures use the declarations and runtime at the pinned
revision in `inventory.json`. They check scalar round trips, array and string
mutation, numeric conversions, variant tags, exception ordinals and handlers.
The variant tag probes use Delphi `TVarType` values. Conditional registrations
remain in the suite even when a host lacks the corresponding service. For
example, a nil dispatch receiver must raise an exception. A compile error
fails that probe. Passing a scalar round trip only demonstrates the values
tested and does not establish storage width or ABI compatibility.
