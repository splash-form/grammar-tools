# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

grammar-tools holds shared ANTLR grammar sources and utilities used by [`bmm-tools`](../bmm-tools)
and [`amm-tools`](../amm-tools). It used to live inside `bmm-tools` (as `grammar-core`, `elParser`,
`bmmUtils`, and `testFixtures`) but was extracted here — via `git subtree split`, so history/blame
are preserved — once `amm-tools` needed the same grammars (and test infrastructure). `elParser`
itself was later moved on to `bmm-tools` (again via `git subtree split`) to simplify the BMM/EL
metamodel interdependencies; `amm-tools` now consumes it from there instead.

This repo builds standalone (`./gradlew build`) and is also consumed by both `bmm-tools` and
`amm-tools` as a Gradle **composite build** (`includeBuild("../grammar-tools")` in their
`settings.gradle.kts`), not copied into either repo. Grammar reuse across `.g4` files is a
source-level concern — ANTLR needs the raw grammar text at generation time, not a compiled jar —
which is why this is a composite build rather than a plain binary Maven dependency for the pieces
that expose `.g4` sources.

## Modules

- **`grammar-core`** — no Kotlin code. Foundational lexer/parser grammars
  (`PrimitiveTypesLexer`, `GeneralIdsLexer`, `OpenehrIdsLexer`, `SymbolsLexer`,
  `PrimitiveValuesLexer`, `PrimitiveValuesParser`) imported by `bmm-tools`' `elParser` grammars and
  consumers' grammars (`bmmParser`'s `BmmlLexer.g4`, `ammParser`'s `Adl2Lexer.g4`). Exposes
  `src/main/antlr/` via the custom `antlr-grammar-source` Gradle configuration; never published to
  Maven (there's nothing to publish — no compiled output).
- **`odinParser`** — real Kotlin module for the ODIN data-notation grammar/reader. Depends on
  `grammar-core` and `grammarUtils` via plain `project()` references (same repo).
- **`grammarUtils`** — generic utilities (`Interval`, `MultiplicityInterval`, logging/collection
  helpers, ANTLR-support classes like `SyntaxReader`/`SyntaxUtils`/`CommonErrorListener`), and
  the config of the SPLASH tools (package `config`: `AppConfigFileReader`, and `SplashConfig`, the
  location and layout of `~/.config/splash/splash-wb.cfg.json`, the one config file of all the
  SPLASH tools, with the migration from the files of earlier versions, `bmmwb.cfg.json` and
  `awb.cfg.json`). All the keys of that file are defined in `SplashConfig`, and only there (the
  top level and sections; `Terminology`, `Window`, `Publishing`, `Outputs`, `ArchetypeTools`
  below them); the classes reading and writing the file refer to them. Files of earlier versions
  are upgraded when read (`SplashConfig.upgraded`), so they keep working: keys renamed
  (`logging-level` → `global_logging_level`, `models` → `reference_model_settings`, `libraries` →
  `archetype_libraries`, `library_windows`/`archetype_library_windows` →
  `archetype_library_settings`, its `outputs` → `generation_settings`, `home` → `home_window`), the
  Knowledge Resources window moved into `knowledge`'s `windows` (one item), and `terminology` made
  an object (`repository`, from the former string `terminology`; `units_repository`, from the
  former top-level `units`; `namespaces` and `url_templates`, from `archetype_tools`, which is
  dropped if left empty).
  Originally `bmm-tools`' own `bmmUtils` module; moved here (and renamed, since it's no longer
  BMM-specific) because `elParser` (at the time still in this repo) depended on it and needed to
  build standalone without pulling in `bmm-tools`' whole module tree. Published to Maven
  (`org.splashform:grammarUtils`) for consumers that only want it directly, but within this repo
  it's a same-repo source dependency — no publish step involved in normal development.
- **`testFixtures`** — test-only helper (`ReaderTestUtil`, package `org.splashform.antlr4`) that
  runs a `SyntaxReader` against pass/fail groups of resource files under a test module's
  classpath. Originally `bmm-tools`' own `testFixtures` module; moved here because both
  `bmmParser` (in `bmm-tools`) and `ammParser` (in `amm-tools`) need it for their grammar reader
  tests. Depends only on `grammarUtils` (for `SyntaxReader`) — it has no dependency on `elParser`,
  even though `elParser`'s own tests (now in `bmm-tools`) depend on `testFixtures`; that's a
  one-directional edge, not a cycle.

`elParser` (base ANTLR parser framework, EL/cADL readers and grammars) used to live here too, but
has moved to [`bmm-tools`](../bmm-tools) — see that repo's `CLAUDE.md`. `amm-tools` now consumes it
from `bmm-tools` instead of from here, by the same coordinate (`org.splashform:elParser`).

## Consuming this repo

From `bmm-tools` or `amm-tools`:

```kotlin
// settings.gradle.kts
includeBuild("../grammar-tools")
```

```kotlin
// a consuming module's build.gradle.kts
val libGrammars by configurations.creating { /* antlr-grammar-source attribute, as elsewhere */ }
dependencies {
    libGrammars("org.splashform:grammar-core:0.1.0")
    implementation("org.splashform:grammarUtils:0.1.0")  // if the consumer needs it directly
    testImplementation("org.splashform:testFixtures:0.1.0")  // for reader/grammar tests
}
```

Gradle substitutes these coordinates with the real projects here because group/name match (the
version string is required syntactically but doesn't drive substitution). This resolves entirely
at source level, so consuming `bmm-tools`/`amm-tools` need no `mavenLocal()` entry or publish step
for any of it.

## Making a change

Edit here directly (or via the `../grammar-tools` sibling checkout from a consumer repo — with
`includeBuild`, changes are picked up immediately, no publish step needed for local iteration).
Commit and push from this repo to share a change with the other consumer or with CI. There's no
version-pinning between repos yet (`includeBuild` always builds the sibling checkout's current
working tree) — if `bmm-tools` and `amm-tools` ever need to move independently, the next step would
be replacing `includeBuild` with a `sourceControl { gitRepository(...) }` mapping in each
consumer's `settings.gradle.kts`, pinned by git tag.
