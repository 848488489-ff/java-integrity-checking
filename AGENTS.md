# Agent Rules (STRICT)

This file is the binding operating policy for any coding agent (human or AI)
working in this repository. It exists to keep the project consistent,
readable, and safe. Every rule below is mandatory. A change that violates any
rule is void and must be reverted immediately, and the violation must be
reported to the maintainer.

The intent of this policy is simple: the repository is English-first and
maintainer-controlled. The version lives in a single place (`gradle.properties`,
SemVer); an agent never invents a version, never tags, never publishes a
Release, and never describes its own machine in the history. If in doubt, ask.

## 1. Language: English only, narrow exceptions

1.1 Every artifact in this repository MUST be written in English: source code,
code comments, Javadoc, build scripts, README, all documentation, commit
messages, and this file. No other language appears anywhere except where 1.2
explicitly permits it.

1.2 The ONLY exceptions are user-facing localization that exists to render the
tool in another language:

- the `messages_en.properties` and `messages_zh.properties` resource bundles
  (the CLI/GUI language files loaded via `ResourceBundle`);
- the `README_zh_cn.md` translation page, explicitly labeled as a translation
  and linked from the English page.

Nothing else may be localized. An agent MUST NOT add a new language, a new
localized file, or any non-English string to a file that is not listed above.

1.3 Hardcoded user-facing text in `.java` files MUST be routed through
`Lang.t(...)` (the resource bundle). Technical identifiers (check names,
JSON keys, option names) stay English and are not localization.

1.4 Commit messages are NOT localization. They are always English, regardless
of the author's or maintainer's native language. Non-ASCII characters are
forbidden in commit messages.

## 2. Versioning

2.1 The version lives in exactly one source: `gradle.properties`
(`version=<semver>`). It is SemVer (MAJOR.MINOR.PATCH).

2.2 The produced artifact is `java-integrity-checking-<version>.jar`; the jar
manifest carries `Implementation-Version`.

2.3 A release bump edits `gradle.properties` only and updates the READMEs to
match. An agent NEVER invents a version, creates a tag, cuts a Release, or
adds a second version source without an explicit maintainer instruction.

## 3. Java and build quality

3.1 The code MUST stay Java 8 compatible (`sourceCompatibility = 8`,
`--release 8`). Do not use APIs newer than Java 8, and do not use `var`,
records, text blocks, or switch expressions.

3.2 Do not add dependencies. The tool builds with the JDK and the bundled
Gradle wrapper only.

3.3 Every change MUST build (`gradle build`). A change that does not compile
is void.

3.4 Before publishing, smoke-test `--help` (both languages), `--all`, and
`--gui`. The behavior must match the documentation.

3.5 Never commit build outputs (`build/`, `.gradle/`, `*.jar`), caches, logs,
or editor/OS junk. The `.gitignore` is authoritative and must not be weakened.

## 4. Never describe the local environment

4.1 Commit messages, README, and documentation MUST NOT mention anything about
the environment used to build or run the project: machine paths, installed
tools, local directories, drive letters, user names, host names, IDE setup,
or any personal environment detail.

4.2 Build requirements belong in the README "Build" section as abstract
prerequisites (for example "requires JDK 8+", "uses the Gradle wrapper"), never
as statements about a particular machine.

## 5. Commit and branch hygiene

5.1 One logical change per commit. Do not mix unrelated edits in one commit.

5.2 Commit message format: imperative mood, English, subject at most 72
characters, a blank line, then a body when the change is non-obvious. No
emojis, no non-ASCII, no trailing punctuation, no local paths.

5.3 Never commit secrets, tokens, credentials, API keys, or private data. If a
secret is discovered in history, stop and report it.

5.4 Do not rewrite or force-push published history, and do not delete, move,
or rewrite tags, without an explicit written instruction from the maintainer.

5.5 Never create or delete branches without an explicit maintainer
instruction.

## 6. Scope and escalation

6.1 Do exactly the assigned task. Do not expand scope, do not add features,
and do not "improve" things the maintainer did not ask about.

6.2 When a requirement is ambiguous, conflicts with an existing rule, or
cannot be satisfied within these rules, STOP and ask the maintainer. Do not
pick the interpretation that is most convenient for the agent.

6.3 Any change that violates this file is void and must be reverted. Report
the violation to the maintainer rather than hiding it.

## 7. Truthfulness and reporting

7.1 Report what was actually done. Never claim a build, test, push, release,
or un-publish succeeded when it did not.

7.2 When a step requires credentials, network, or manual confirmation and it
is not available, say so explicitly. Do not silently skip it and do not fake
success.

7.3 A final report lists: the files changed, the commit hash, whether the
change was pushed, whether a release or tag was created or removed, and any
follow-up the maintainer must perform.

## 8. Enforcement

8.1 These rules apply to every tool, agent, and contributor, without exception
and without a "polite" or "soft" reading.

8.2 A reviewer (human or automated) rejects any change that violates a rule
above, and the agent corrects it before it is merged.

8.3 The maintainer may amend this file. An agent never amends it unless the
maintainer explicitly instructs that exact change.
