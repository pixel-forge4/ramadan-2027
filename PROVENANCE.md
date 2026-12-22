# Where this source came from

The 5.x line (design system, mushaf reader, radio, downloads, player) was built in a task
sandbox and never committed, so this tree was reconstructed on 2026-12-21 from two sources:

1. `replay-commands.json` — the recorded command log of the build session, replayed in order
   to regenerate every hand-written class.
2. The shipped 5.6.1 APK — its `assets/` (fonts, `quran-uthmani.txt`) and its dex, from which
   the four generated data classes (`Cities`, `Sizes`, `TzRules`, `Quran`) were restored.

Verification: the tree compiles and produces a dex with the same header counts as the shipped
APK (5,070 strings, 202 types, 285 protos, 315 fields, 686 methods, 62 classes), and its
`resources.arsc`, `AndroidManifest.xml`, drawable, layout, xml and assets are byte-identical.
The only thing not reproduced is the APK signature: that key existed only in the sandbox and
is gone.
