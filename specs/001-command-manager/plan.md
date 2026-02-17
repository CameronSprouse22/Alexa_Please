# Implementation Plan: Command Manager & NFC Writer

**Branch**: `001-command-manager` | **Date**: 2026-02-14 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/001-command-manager/spec.md`

## Summary

Build an Android app that displays a list of Alexa commands with user-friendly nicknames, allows writing command references to NFC tags with audio confirmation, supports editing command configurations, and provides export/import of command sets via JSON files. The technical approach uses JSON files in internal storage (via Gson), the Android NFC NDEF API for tag operations, Material Design 3 components for UI, and a layered testing strategy (JUnit + Mockito unit tests, Espresso integration tests, manual NFC E2E tests).

## Technical Context

**Language/Version**: Java 8 (with desugaring via `coreLibraryDesugaringEnabled`), JDK 18 for build tooling  
**Primary Dependencies**: AndroidX (appcompat 1.6.1, core 1.12.0, constraintlayout 2.1.4, recyclerview 1.3.2), Material Components 1.11.0, Gson 2.10.1, desugar_jdk_libs 2.0.4  
**Storage**: JSON files in `context.getFilesDir()` for command sets; SharedPreferences for app settings  
**Testing**: JUnit 4.13.2, Mockito 5.8.0, Robolectric 4.11.1, Espresso 3.5.1  
**Target Platform**: Android API 21+ (minSdk 21, targetSdk 34, compileSdk 34)  
**Project Type**: Mobile (single-module Android app)  
**Performance Goals**: App launch <3s, command list render <1s, NFC write <5s, export/import <3s for 100 commands  
**Constraints**: Offline-capable (no network required for core features), NFC hardware optional (graceful degradation), <100ms UI feedback latency  
**Scale/Scope**: Single-user app, ~5 screens (main list, edit, settings, NFC write dialog, about), up to 500 commands per set

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### Principle I: Android-First Development — ✅ PASS
- Target SDK and min API level defined in build.gradle (minSdk 21, targetSdk 34)
- Material Design 3 theme applied via `Theme.Material3.DayNight.DarkActionBar`
- Activities use proper lifecycle management; NFC foreground dispatch in `onResume`/`onPause`
- NFC permissions declared in AndroidManifest with `<uses-feature>` and `<uses-permission>`
- RecyclerView for efficient list rendering, ConstraintLayout for responsive layouts

### Principle II: Alexa CLI Integration — ✅ PASS (with justified deviation)
- **Deviation**: CLI execution is deferred to a future phase. Current scope writes command text to NFC tags and stores commands locally. Research resolved this (see research.md §1): hybrid approach where tags are self-contained with full command text. App works without Alexa CLI installed.
- Command text validation enforces "Alexa" prefix requirement
- Error handling through service layer with user-friendly messages

### Principle III: Test-First (NON-NEGOTIABLE) — ✅ PASS
- Unit tests exist for all models (Command, CommandSet, NFCTagData, AppSettings)
- Unit tests for services (StorageService, NFCService, ExportService, ImportService)
- Unit tests for utilities (JsonValidator)
- Espresso instrumentation tests for UI workflows (MainActivityTest, NFCWriteDialogTest)
- Mockito used for isolated NFC and service mocking
- TDD workflow enforced in tasks.md phases

### Principle IV: NFC Reliability & Security — ✅ PASS
- NDEF Text Record format with JSON payload documented in contracts/storage-schema.json
- `appId` field ("com.alexaplease") enables tag ownership verification on read
- Version field in tag data enables future format migration
- Tag content validation on read (schema check, appId check)
- No sensitive credentials stored on tags
- Error handling for: corrupted tags, read-only tags, write interruptions, foreign tags

### Principle V: Simplicity & Maintainability — ✅ PASS
- YAGNI applied: Only specified features implemented (list, write, edit, export/import)
- JSON file storage chosen over Room/SQLite (simpler, sufficient for scale)
- Minimal dependency set (AndroidX core, Material, Gson — all justified)
- Standard Java patterns, no advanced architecture frameworks
- Repository pattern adds one layer of abstraction (justified: separates storage concerns from UI)

**GATE RESULT: ✅ ALL PRINCIPLES PASS — Proceed to Phase 0**

## Project Structure

### Documentation (this feature)

```text
specs/001-command-manager/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
│   └── storage-schema.json
└── tasks.md             # Phase 2 output (/speckit.tasks command)
```

### Source Code (repository root)

```text
app/src/main/java/com/alexaplease/
├── models/
│   ├── Command.java           # Single Alexa command entity
│   ├── CommandSet.java        # Collection of commands
│   ├── NFCTagData.java        # NDEF payload data structure
│   └── AppSettings.java       # Singleton app configuration
├── repository/
│   ├── CommandRepository.java # CRUD for command sets (JSON files)
│   └── SettingsRepository.java # Read/write app settings
├── repositories/
│   └── CommandRepository.java # (duplicate — to be consolidated)
├── services/
│   ├── StorageService.java    # Low-level file I/O
│   ├── NFCService.java        # NFC read/write operations
│   ├── ExportService.java     # Export command sets to JSON
│   └── ImportService.java     # Import command sets from JSON
├── ui/
│   ├── main/
│   │   ├── MainActivity.java          # Command list + NFC dispatch
│   │   └── CommandListAdapter.java    # RecyclerView adapter
│   ├── edit/
│   │   └── EditCommandActivity.java   # Edit command screen
│   ├── settings/
│   │   └── SettingsActivity.java      # Export/import settings
│   └── dialogs/
│       └── NFCWriteDialogFragment.java # NFC write modal
└── utils/
    └── JsonValidator.java     # JSON schema validation

app/src/main/res/
├── layout/
│   ├── activity_main.xml
│   ├── activity_edit_command.xml
│   ├── activity_settings.xml
│   ├── item_command.xml
│   └── dialog_nfc_write.xml
├── values/
│   ├── strings.xml
│   └── themes.xml
└── raw/
    └── write_success.mp3

app/src/main/assets/
└── default.json               # Default command set seed data

app/src/test/java/com/alexaplease/   # Unit tests (JUnit + Mockito + Robolectric)
├── models/
│   ├── CommandTest.java
│   ├── CommandSetTest.java
│   ├── NFCTagDataTest.java
│   └── AppSettingsTest.java
├── services/
│   ├── StorageServiceTest.java
│   ├── NFCServiceTest.java
│   ├── ExportServiceTest.java
│   └── ImportServiceTest.java
├── ui/
│   └── main/
│       └── CommandListAdapterTest.java
└── utils/
    └── JsonValidatorTest.java

app/src/androidTest/java/com/alexaplease/   # Instrumentation tests (Espresso)
└── ui/
    ├── MainActivityTest.java
    └── NFCWriteDialogTest.java
```

**Structure Decision**: Android single-module mobile project. Source follows standard Android package conventions with feature-based sub-packages under `com.alexaplease`. Tests mirror the main source structure. This matches the implemented codebase.

## Complexity Tracking

> No constitution violations requiring justification. Architecture is appropriately simple for scope.

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| *None* | — | — |
