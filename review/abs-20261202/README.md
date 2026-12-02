# ABS local verification, 2026-12-02

Related changes:
- https://github.com/abstools/abstools/pull/481 — shared AST normalization and Maude compatibility (published head 5180986d8d67dd2c68300fbc77885ed3564609e0)
- https://github.com/abstools/abstools/pull/483 — weak-value map repair (published head a725d3fc4c05283ce02d61c231dc3403c20cb2cd)

These are local verification records, not upstream CI results. The combined selected run on base 7ec2237ab42efe04a118239eea3d2f20337f2f2f plus the three patches had 1033 dispositions: 1007 passes, 26 skips, no failures/errors. The 24 AST permutations are cases inside one test method. Thirty additional unchanged 1000-COG executions each returned the expected result and exited zero. All 32 positive Java child exits in the combined run were checked separately.

## Reproduce the combined run

Requirements: Linux, Python 3, JDK 25 (set JAVA_HOME), Erlang/OTP >=26, C build tools, Maude 3.4, Git and network access for Gradle/Hex. Ensure java, erl, erlc, escript and maude are on PATH.

```sh
git clone https://github.com/abstools/abstools.git abs-review
cd abs-review
git checkout 7ec2237ab42efe04a118239eea3d2f20337f2f2f
git apply /absolute/path/to/this-directory/01-shared-ast.patch
git apply /absolute/path/to/this-directory/02-maude-compatibility.patch
git apply /absolute/path/to/this-directory/03-java-weak-reference.patch
python /absolute/path/to/this-directory/run_verified.py "$PWD" --mode full
python /absolute/path/to/this-directory/run_verified.py "$PWD" --mode repeat
```

`--mode single` runs the unchanged 1000-COG case once. The strict launcher checks process exit and output independently of JUnit, because printed True alone did not establish successful termination. A forced 90-second Java timeout is a failure, not a pass. The original shutdown failures are in ORIGINAL_FAILURES.json. The standard Erlang deadlock regression may legitimately wait for its own 120-second timeout.

The published await PR additionally contains the permanent MaudeAwaitGuardTest adapter so the corresponding checks can be run without this external harness. Its focused publication check, together with MaudeBuiltinMaxTest, completed with 14 passes and one unsupported-exception skip. The production sources are unchanged from the combined run; this adds a repository-visible test entry point. Do not add that repeated focused run to the 1007 count.

All files here are public reproduction material. No private engine or private project source is included. The Java map patch is separate from the requested await semantics. General map thread safety, malformed duration semantics and full repository CI are not claimed as verified by these selected runs.
