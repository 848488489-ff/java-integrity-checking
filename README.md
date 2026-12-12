# Java Integrity Checking

![PackSquash protection rejected](packsquash-rejected2.svg)

[![English](https://raw.githubusercontent.com/848488489-ff/svg-assets/main/lang/english.svg)](README.md)
[![Chinese](https://raw.githubusercontent.com/848488489-ff/svg-assets/main/lang/zh-cn.svg)](README_zh_cn.md)

A Java command-line and Swing GUI tool for **testing a Java obfuscator**. It is
obfuscated together with your real application: if the obfuscated copy still
passes every check below, the obfuscator kept the program **usable**. A broken
runtime (a bad obfuscation pass) shows up as FAIL.

The tool is versioned in a single source (`gradle.properties`, SemVer,
currently **0.1.0**); the artifact is `java-integrity-checking-0.1.0.jar`.

## What it does

- **Deep environment checks** (`--env`) — OS, architecture, JVM vendor and
  version, heap and GC, memory, encodings, locale, temp-dir writability,
  free disk, thread count, fonts, headless state, security manager,
  classpath and class-loader basics.
- **Functional self-tests** (`--selftest`) — every core Java capability is
  exercised with a real assertion (strings, regex, collections, math,
  deterministic random, SHA-256/MD5 vectors, Base64, big integers, file I/O,
  serialization, ZIP round-trip, reflection, executor threads, exceptions,
  date/time, parallel streams, Optional) **plus a full JDK standard-library
  load probe** that enumerates every standard library class (rt.jar on Java 8,
  the jrt file system on 9+) and loads them all — the class list is never
  hardcoded.
- **Interactive Swing GUI** (`--gui`) — a real desktop window with a language
  selector (Auto / English / Chinese, Auto follows the system locale) and
  buttons that run the environment checks and the functional self-tests,
  showing results live. The window stays open; closing it exits.
- **Bilingual output** — English by default, Chinese with `--lang chinese`.
  All text comes from Java resource bundles (`messages_en.properties` /
  `messages_zh.properties`); nothing is hardcoded.
- **Machine-readable output** — `--json` emits a structured report for scripts.

## Usage

```
java -jar java-integrity-checking.jar [options]

options:
  --lang <english|chinese>   output language (default english)
  --env                      run deep environment checks
  --selftest                 run functional self-tests (incl. loading all JDK stdlib classes)
  --gui                      open the interactive Swing GUI
  --all                      run env + selftest (default)
  --json                     machine-readable JSON output
  -v, --version              print the version and exit
  --help                     show this help

no options = --all
```

Exit code: `0` when every check passes, `1` when any check fails, `2` on a
usage error.

## Testing an obfuscator

1. Record a baseline on the plain build:

   ```
   java -jar java-integrity-checking.jar --all > before.txt
   ```

2. Obfuscate the jar with the tool under test.
3. Run the obfuscated jar the same way:

   ```
   java -jar obfuscated.jar --all > after.txt
   ```

4. Compare: `RESULT: PASS` in `after.txt` means the obfuscator kept the program
   usable. Any FAIL (or a check that disappears) means the runtime was broken.

Example output (English):

```
$ java -jar java-integrity-checking.jar --all
Java Integrity Checking
A tool to test a Java obfuscator: verify the program stays usable and check the environment deeply.
language: english

[env] os: OK os.name=Windows 11 os.version=10.0 os.arch=amd64
[env] processors: OK 18
[env] memory: OK total=240MB free=237MB max=3532MB
[env] temp-writable: OK
[env] headless: OK false
[selftest] string-concat: OK (1ms)
[selftest] crypto-sha256: OK (1ms)
[selftest] stdlib-load: OK loaded=19609/19609 (1855ms)

RESULT: PASS (env=20 selftest=20)
```

The GUI opens a window with a language selector and Run buttons; it auto-runs
all checks on start and shows the results live:

```
$ java -jar java-integrity-checking.jar --gui
```

Chinese output (only the user-facing text is localized; check names stay
English technical identifiers):

```
$ java -jar java-integrity-checking.jar --lang chinese --all
Java 完整性检查
一个用于测试 Java 混淆器的工具：验证程序是否仍然可用、并深度检查环境。
语言: chinese
...
结果: 通过 (env=20 selftest=20)
```

## Build

Requires JDK 8 or newer and the bundled Gradle wrapper.

- Windows: `gradlew.bat build`
- Linux / macOS: `./gradlew build`

Output: `build/libs/java-integrity-checking-0.1.0.jar`. The jar runs on Java 8
and newer; it is compiled with `--release 8` and depends only on the JDK.

## Release

The version has a single source: `gradle.properties` (SemVer). The in-app
version is shown by `java -jar java-integrity-checking-<version>.jar -v`.

To cut a release:

1. Bump `version` in `gradle.properties` (and update this README if it mentions
   the version).
2. Build, then `git tag v<version>` and `git push origin v<version>`.
3. Create a GitHub release from the tag, e.g.
   `gh release create v<version> --title "v<version>" --notes "<changes>"`.

## License

[Unlicense](LICENSE) — this software is released into the public domain.
