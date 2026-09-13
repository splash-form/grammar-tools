# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

grammar-tools holds ANTLR grammar sources and a small expression/constraint-language parser
framework shared by [`bmm-tools`](../bmm-tools) and [`amm-tools`](../amm-tools). It used to live
inside `bmm-tools` (as `grammar-core` and `elParser`) but was extracted here — via `git subtree
split`, so history/blame are preserved — once `amm-tools` needed the same grammars.

This repo builds standalone (`./gradlew build`) and is also consumed by both `bmm-tools` and
`amm-tools` as a Gradle **composite build** (`includeBuild("../grammar-tools")` in their
`settings.gradle.kts`), not copied into either repo. Grammar reuse across `.g4` files is a
source-level concern — ANTLR needs the raw grammar text at generation time, not a compiled jar —
which is why this is a composite build rather than a plain binary Maven dependency for the pieces
that expose `.g4` sources.

## Modules

- **`grammar-core`** — no Kotlin code. Foundational lexer/parser grammars
  (`PrimitiveTypesLexer`, `GeneralIdsLexer`, `OpenehrIdsLexer`, `SymbolsLexer`,
  `PrimitiveValuesLexer`, `PrimitiveValuesParser`) imported by both `elParser`'s own grammars and
  consumers' grammars (`bmmParser`'s `BmmlLexer.g4`, `ammParser`'s `Adl2Lexer.g4`). Exposes
  `src/main/antlr/` via the custom `antlr-grammar-source` Gradle configuration; never published to
  Maven (there's nothing to publish — no compiled output).
- **`elParser`** — real Kotlin module: base ANTLR parser framework (`SyntaxReader`, ANTLR error
  handling) plus the EL (Expression Language) and cADL (constraint) readers/grammars. Published to
  Maven (`org.splashform:elParser`) for its compiled classes, *and* exposes its own `.g4` sources
  the same way `grammar-core` does, via the `grammarElements` configuration, since consumers'
  grammars import `ElLexer.g4`/`Cadl2Lexer.g4` directly.

`elParser` depends on `org.splashform:bmmUtils` (published from `bmm-tools`) as an ordinary binary
Maven dependency, not a project reference — this repo doesn't need `bmm-tools`' full module tree to
build. Run `./gradlew :bmmUtils:publishToMavenLocal` in `bmm-tools` at least once (and again
whenever `bmmUtils` changes) before building this repo or anything that includes it.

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
    libGrammars("org.splashform:elParser:0.1.0")
    implementation("org.splashform:elParser:0.1.0")
}
```

Gradle substitutes these coordinates with the real projects here because group/name match (the
version string is required syntactically but doesn't drive substitution). Because of `includeBuild`,
**the consuming repo's own `dependencyResolutionManagement.repositories` governs resolution for the
whole composite**, including this repo's `bmmUtils` dependency — that's why both `bmm-tools` and
`amm-tools` list `mavenLocal()` ahead of `mavenCentral()` in their settings.

## Making a change

Edit here directly (or via the `../grammar-tools` sibling checkout from a consumer repo — with
`includeBuild`, changes are picked up immediately, no publish step needed for local iteration).
Commit and push from this repo to share a change with the other consumer or with CI. There's no
version-pinning between repos yet (`includeBuild` always builds the sibling checkout's current
working tree) — if `bmm-tools` and `amm-tools` ever need to move independently, the next step would
be replacing `includeBuild` with a `sourceControl { gitRepository(...) }` mapping in each
consumer's `settings.gradle.kts`, pinned by git tag.
