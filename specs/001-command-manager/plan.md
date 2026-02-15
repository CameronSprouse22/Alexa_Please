# Implementation Plan: Command Manager & NFC Writer

**Branch**: `001-command-manager` | **Date**: 2026-02-14 | **Spec**: [spec.md](spec.md)
**Input**: Feature specification from `/specs/001-command-manager/spec.md`

**Note**: This template is filled in by the `/speckit.plan` command. See `.specify/templates/commands/plan.md` for the execution workflow.

## Summary

Build an Android application that displays a list of preconfigured Alexa commands with nicknames, allows users to edit commands, write command references to NFC tags with confirmation sound, and export/import command sets via JSON. The app provides modal NFC write workflow, settings interface, and validates all user inputs. Technical approach uses Android standard architecture with local JSON storage, NFC API integration, and Material Design UI components.

## Technical Context

**Language/Version**: Java (Android-compatible, targeting Java 8+ language features via Android desugaring)  
**Primary Dependencies**: Android SDK, AndroidX libraries, Material Design Components, Gson (JSON serialization), android.nfc package  
**Storage**: SharedPreferences for app settings, JSON files in app internal storage for command sets, Android file system for import/export  
**Testing**: JUnit 4 for unit tests, Espresso for UI/integration tests, Mockito for mocking, Robolectric for Android unit tests without emulator  
**Target Platform**: Android API 21+ (Lollipop 5.0+) for broad compatibility, NFC features require NFC-capable devices
**Project Type**: Mobile (Android single-module app)  
**Performance Goals**: App launch <3 seconds, command list render <1 second, NFC write operation <5 seconds, UI responsiveness <100ms, export/import <3 seconds for 100 commands  
**Constraints**: <200MB memory usage, <50MB app size, offline-capable (no network required for core features), NFC hardware dependency for write features, battery-efficient (no background services)  
**Scale/Scope**: 5-8 screens (MainActivity, EditActivity, SettingsActivity, dialogs), support 100+ commands per set, multiple command sets, single user (no cloud sync), <10K lines of code

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

### Initial Evaluation (Pre-Research)

#### Principle I: Android-First Development
**Status**: ✅ PASS  
**Rationale**: Feature is explicitly an Android app following platform conventions with Material Design UI, proper Activity lifecycle, NFC permission handling, and resource optimization.

#### Principle II: Alexa CLI Integration
**Status**: ⚠️ RESEARCH NEEDED  
**Question**: How will Alexa CLI be invoked on Android? Are NFC tags meant to trigger the CLI directly when scanned, or does this app only store command references for later use?

**Action**: Phase 0 research must clarify Alexa CLI integration architecture and execution model.

#### Principle III: Test-First (NON-NEGOTIABLE)
**Status**: ✅ PASS  
**Rationale**: Implementation will follow TDD with unit tests written first for all models, services, and data operations. UI tests via Espresso for user journeys. Mockito for NFC and storage mocks.

#### Principle IV: NFC Reliability & Security
**Status**: ✅ PASS  
**Rationale**: Feature explicitly requires standardized NFC tag format with validation, write verification, error handling, runtime permissions, command sanitization, and clear error messages.

#### Principle V: Simplicity & Maintainability
**Status**: ✅ PASS  
**Rationale**: Architecture remains simple: standard Android single-module structure, minimal dependencies (AndroidX, Material, Gson), local-only storage (no cloud complexity), straightforward UI flow. No premature optimization. YAGNI principle followed.

**INITIAL GATE RESULT**: ⚠️ **CONDITIONAL PASS** - Proceeded to Phase 0 research.

---

### Post-Design Re-Evaluation (After Phase 0 & Phase 1)

#### Principle II: Alexa CLI Integration (RESOLVED)
**Status**: ✅ PASS  
**Resolution**: Research determined hybrid approach (see [research.md](research.md) Section 1):
  - NFC tags store self-contained command data (nickname + full Alexa command text)
  - NDEF JSON format enables offline functionality
  - Optional Alexa CLI execution via Runtime.exec() if CLI installed on device
  - App works without CLI dependency - displays commands for user to speak manually
  - Tags readable by both app and potential future Alexa NFC devices
  
**Design Impact**:
  - NFCTagData entity includes both nickname reference AND full command text
  - No hard dependency on external Alexa CLI
  - Graceful degradation: CLI missing → display command for manual voice activation
  - Aligns with Constitution Principles (offline-first, simple, no unnecessary dependencies)

**FINAL GATE RESULT**: ✅ **FULL PASS** - All constitutional principles satisfied. Ready for Phase 2 (tasks generation).

## Project Structure

### Documentation (this feature)

```text
specs/001-command-manager/
├── plan.md              # This file (/speckit.plan command output)
├── research.md          # Phase 0 output (/speckit.plan command)
├── data-model.md        # Phase 1 output (/speckit.plan command)
├── quickstart.md        # Phase 1 output (/speckit.plan command)
├── contracts/           # Phase 1 output (/speckit.plan command)
│   └── storage-schema.json  # JSON schema for command sets storage format
└── tasks.md             # Phase 2 output (/speckit.tasks command - NOT created by /speckit.plan)
```

### Source Code (repository root)

```text
app/
├── src/
│   ├── main/
│   │   ├── java/com/alexaplease/
│   │   │   ├── models/
│   │   │   │   ├── Command.java
│   │   │   │   ├── CommandSet.java
│   │   │   │   ├── NFCTagData.java
│   │   │   │   └── AppSettings.java
│   │   │   ├── ui/
│   │   │   │   ├── main/
│   │   │   │   │   ├── MainActivity.java
│   │   │   │   │   └── CommandListAdapter.java
│   │   │   │   ├── edit/
│   │   │   │   │   └── EditCommandActivity.java
│   │   │   │   ├── settings/
│   │   │   │   │   └── SettingsActivity.java
│   │   │   │   └── dialogs/
│   │   │   │       └── NFCWriteDialogFragment.java
│   │   │   ├── repository/
│   │   │   │   ├── CommandRepository.java
│   │   │   │   └── SettingsRepository.java
│   │   │   ├── services/
│   │   │   │   ├── NFCService.java
│   │   │   │   ├── StorageService.java
│   │   │   │   ├── ExportService.java
│   │   │   │   └── ImportService.java
│   │   │   └── utils/
│   │   │       ├── JsonValidator.java
│   │   │       ├── NFCHelper.java
│   │   │       └── AudioHelper.java
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml
│   │   │   │   ├── activity_edit_command.xml
│   │   │   │   ├── activity_settings.xml
│   │   │   │   ├── dialog_nfc_write.xml
│   │   │   │   └── item_command.xml
│   │   │   ├── values/
│   │   │   │   ├── strings.xml
│   │   │   │   ├── colors.xml
│   │   │   │   └── themes.xml
│   │   │   ├── drawable/
│   │   │   ├── menu/
│   │   │   └── raw/
│   │   │       └── write_success.mp3
│   │   └── AndroidManifest.xml
│   ├── test/  # Unit tests (JUnit + Mockito + Robolectric)
│   │   └── java/com/alexaplease/
│   │       ├── models/
│   │       ├── repository/
│   │       ├── services/
│   │       └── utils/
│   └── androidTest/  # Instrumentation tests (Espresso)
│       └── java/com/alexaplease/
│           ├── ui/
│           └── integration/
├── build.gradle
└── proguard-rules.pro

gradle/
build.gradle  # Root build file
settings.gradle
gradle.properties
```

**Structure Decision**: Android single-module application structure following standard conventions. The `app/` module contains all source code organized by feature layer (models, ui, repository, services, utils). UI is organized by feature screens (main, edit, settings) rather than all Activities in one folder, promoting feature-based organization. Tests are separated into `test/` (unit tests that don't require Android framework or can use Robolectric) and `androidTest/` (instrumentation tests using Espresso for UI and integration testing). This structure aligns with Constitution Principle I (Android-First Development) and Principle V (Simplicity).

## Complexity Tracking

No constitution violations requiring justification. The architecture follows standard Android patterns with appropriate simplicity for the feature scope.
