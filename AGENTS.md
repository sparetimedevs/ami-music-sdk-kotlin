# AGENTS.md

This file provides guidance to AI agents when working with code in this repository.

## Project Overview

Ami Music SDK is a **Kotlin Multiplatform** library for working with music data. It provides Common Data Models (CDM) for music domain concepts with serialization, deserialization, and validation support.

**Targets**: JVM (11+), JavaScript (browser), Native (macOS arm64, Linux x64, Windows x64)

## Build Commands

```bash
./gradlew build                        # Build all targets (use `-x jsBrowserTest` when no browser available) 
./gradlew test                         # Run unit tests only
./gradlew compatibility-tests:check    # Run backward and forwards compatibility tests only
./gradlew check                        # Run all tests (unit + compatibility)
./gradlew spotlessApply                # Auto-format code
./gradlew spotlessCheck                # Check formatting without modifying
./gradlew openApiGenerate              # Generate code from OpenAPI spec
./gradlew publishToMavenLocal          # Publish to local Maven repository
```

## Architecture

### Source Structure
- `src/commonMain/` - Shared multiplatform code
- `src/jvmMain/`, `src/jsMain/`, `src/nativeMain/` - Platform-specific implementations
- `src/commonTest/`, `src/jvmTest/` - Tests (compatibility tests in `backwardscompat.*` package)
- `generated/` - OpenAPI-generated models (regenerated, not manually edited)
- `compatibility-tests/` - Separate module for compatibility testing across SDK versions (see below)

### Key Packages (`com.sparetimedevs.ami`)
- `core/` - DomainError sealed interface, validation utilities, Either helpers
- `music/data/` - Data models: Note (Pitched/Chord/Rest/Unpitched), Score, Part, Measure, Pitch, Octave
- `music/serialization/` - JSON serialization via KotlinX Serialization
- `music/input/validation/` - Post-deserialization validation logic
- `music/example/` - Example scores and helper utilities

### Error Handling Pattern
Uses Arrow's `Either<DomainError, T>` for type-safe error handling. Validation accumulates all errors via `AccumulatedValidationErrors` rather than failing fast. Avoid throwing exceptions for expected errors.

```kotlin
sealed interface DomainError { val message: String }
data class ParseError(override val message: String) : DomainError
data class AccumulatedValidationErrors(...) : DomainError
```

### Compatibility Tests
The `compatibility-tests` module tests that serialized JSON remains usable across SDK versions, in two directions:
- **Backward compatibility**: the current SDK can deserialize JSON written by older SDK versions (tested against frozen JSON fixtures in `compatibility-tests/fixtures/vX.Y.Z/`).
- **Forward compatibility**: an older SDK version can deserialize JSON written by the current SDK (tested via Gradle test suites that pin older published SDK artifacts and read newer fixtures and the current JSON examples).

One Gradle test suite per SDK version (`compatibilitySdkCurrent`, `compatibilitySdkV0_0_1_Snapshot`, ...); each runs the same test via `AbstractCompatibilityTest` in `testFixtures`, reading its own version's fixtures (baseline), older ones (backward), and newer ones plus `openapi/examples` (forward).

Compatibility means JSON written by any version reads into the same `Score`, not that it is written back identically (the current SDK writes canonical JSON, an older SDK drops unknown fields). So for every file the test reads it into the expected `Score`, writes it, reads the result again and compares for an equal `Score`. Writer stability (the SDK writes exactly the JSON of `openapi/examples`) is tested in the main module, in `ExamplesTest`.

**Never edit or regenerate files under `compatibility-tests/fixtures/`** — they are frozen per-release snapshots and the immutable truth the tests check against. New `vX.Y.Z/` directories are only added when a release is cut. Until real immutable releases exist, the versioned suites all resolve the same snapshot artifact and the fixtures are placeholder copies of the current examples — the setup showcases the mechanism rather than testing genuinely different versions.

### Data Model Design
- Sealed interfaces for type safety (e.g., `Note` with `Pitched`, `Chord`, `Rest`, `Unpitched` variants)
- Strong value types for domain concepts (Pitch, Octave, NoteName, PartId, ScoreId)
- Models generated from OpenAPI spec in `openapi/ami-music-spec.yaml`

## Code Style

- **Formatter**: Spotless with KtLint (runs automatically before compilation)
- **Explicit API**: All public APIs must have explicit visibility modifiers
- **No wildcard imports**: Star imports disabled
- **License headers**: Auto-injected by Spotless (Apache 2.0)

## OpenAPI Workflow

When updating data models from the upstream [ami-music-spec](https://github.com/sparetimedevs/ami-music-spec):
1. Update TypeSpec in ami-music-spec repo and compile
2. Copy `openapi.yaml` to `openapi/ami-music-spec.yaml`
3. Run `./gradlew openApiGenerate`

## Key Dependencies

- **Arrow**: Functional programming (Either, NonEmptyList)
- **KotlinX Serialization**: JSON serialization
- **Kotest**: Test assertions
