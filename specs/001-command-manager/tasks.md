# Tasks: Command Manager & NFC Writer

**Feature**: 001-command-manager  
**Branch**: `001-command-manager`  
**Date**: 2026-02-14  

**Input**: Design documents from `/specs/001-command-manager/`  
**Prerequisites**: plan.md ✓, spec.md ✓, research.md ✓, data-model.md ✓, contracts/ ✓, quickstart.md ✓

**Tests**: This feature follows TDD (Constitution Principle III). All test tasks MUST be completed and FAILING before implementation tasks.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

---

## Format: `- [ ] [ID] [P?] [Story?] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2, US3, US4)
- Include exact file paths in descriptions

---

## Path Conventions

This is an Android single-module project. All paths relative to repository root:
- Source: `app/src/main/java/com/alexaplease/`
- Resources: `app/src/main/res/`
- Unit tests: `app/src/test/java/com/alexaplease/`
- Instrumentation tests: `app/src/androidTest/java/com/alexaplease/`

---

## Phase 1: Setup (Project Initialization)

**Purpose**: Initialize Android project structure and build configuration

- [X] T001 Create Android project structure with app module at repository root
- [X] T002 Configure build.gradle (root) with Gradle 8.0+, Android Gradle Plugin 8.1+
- [X] T003 Configure app/build.gradle with dependencies: AndroidX, Material Components, Gson, JUnit, Espresso, Mockito
- [X] T004 Set minSdkVersion=21, targetSdkVersion=34, compileSdkVersion=34 in app/build.gradle
- [X] T005 [P] Create package structure: models, ui, repository, services, utils in app/src/main/java/com/alexaplease/
- [X] T006 [P] Create test package structure mirroring main in app/src/test/java/com/alexaplease/
- [X] T007 [P] Create androidTest package structure in app/src/androidTest/java/com/alexaplease/
- [X] T008 Configure AndroidManifest.xml with NFC permissions and hardware requirements
- [X] T009 [P] Create app/src/main/res/values/strings.xml with placeholder strings
- [X] T010 [P] Create app/src/main/res/values/themes.xml with Material Design 3 theme
- [X] T011 [P] Add write_success.mp3 sound file to app/src/main/res/raw/
- [X] T012 Configure proguard-rules.pro for Gson JSON serialization (keep annotations)
- [X] T013 Verify project builds successfully with ./gradlew assembleDebug

**Checkpoint**: Basic project structure created and builds without errors

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core infrastructure that MUST be complete before ANY user story implementation

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

### Tests for Foundation (TDD - Write First, Ensure FAIL)

- [X] T014 [P] Write unit tests for Command model in app/src/test/java/com/alexaplease/models/CommandTest.java
- [X] T015 [P] Write unit tests for CommandSet model in app/src/test/java/com/alexaplease/models/CommandSetTest.java
- [X] T016 [P] Write unit tests for NFCTagData model in app/src/test/java/com/alexaplease/models/NFCTagDataTest.java
- [X] T017 [P] Write unit tests for AppSettings model in app/src/test/java/com/alexaplease/models/AppSettingsTest.java
- [X] T018 [P] Write unit tests for JsonValidator in app/src/test/java/com/alexaplease/utils/JsonValidatorTest.java
- [X] T019 [P] Write unit tests for StorageService in app/src/test/java/com/alexaplease/services/StorageServiceTest.java
- [X] T020 Run tests - verify ALL foundational tests FAIL (no implementation yet)

### Foundation Implementation

- [X] T021 [P] Implement Command model in app/src/main/java/com/alexaplease/models/Command.java with Gson annotations
- [X] T022 [P] Implement CommandSet model in app/src/main/java/com/alexaplease/models/CommandSet.java with Gson annotations
- [X] T023 [P] Implement NFCTagData model in app/src/main/java/com/alexaplease/models/NFCTagData.java with Gson annotations
- [X] T024 [P] Implement AppSettings model in app/src/main/java/com/alexaplease/models/AppSettings.java with Gson annotations
- [X] T025 [P] Implement JsonValidator utility in app/src/main/java/com/alexaplease/utils/JsonValidator.java (validate against schema)
- [X] T026 Implement StorageService in app/src/main/java/com/alexaplease/services/StorageService.java (read/write JSON files)
- [X] T027 [P] Implement CommandRepository in app/src/main/java/com/alexaplease/repository/CommandRepository.java (uses StorageService)
- [X] T028 [P] Implement SettingsRepository in app/src/main/java/com/alexaplease/repository/SettingsRepository.java
- [X] T029 Run foundational tests - verify ALL PASS (green)
- [X] T030 Create default.json command set seed data in app/src/main/assets/ with 5 sample commands

**Checkpoint**: Foundation ready - all models, storage, and repositories working. User story implementation can now begin in parallel.

---

## Phase 3: User Story 1 - View Preconfigured Commands (Priority: P1) 🎯 MVP

**Goal**: Display scrollable list of Alexa commands with nicknames on main screen

**Independent Test**: Launch app → verify command list displays with nicknames → scroll list → tap item

**Why MVP**: This is the foundational UI that all other features depend on. Delivers immediate value without external dependencies.

### Tests for User Story 1 (TDD - Write First, Ensure FAIL)

- [X] T031 [P] [US1] Write unit test for CommandListAdapter in app/src/test/java/com/alexaplease/ui/main/CommandListAdapterTest.java
- [X] T032 [US1] Write Espresso UI test for MainActivity command list display in app/src/androidTest/java/com/alexaplease/ui/MainActivityTest.java
- [X] T033 [US1] Write Espresso UI test for empty state display when no commands exist
- [X] T034 [US1] Write Espresso UI test for list scrolling and item tap behavior
- [X] T035 [US1] Run User Story 1 tests - verify ALL FAIL (no UI implementation yet)

### Implementation for User Story 1

- [X] T036 [P] [US1] Create activity_main.xml layout in app/src/main/res/layout/ with RecyclerView and Settings button
- [X] T037 [P] [US1] Create item_command.xml layout in app/src/main/res/layout/ with MaterialCardView for command items
- [X] T038 [P] [US1] Create empty state layout in app/src/main/res/layout/empty_state_commands.xml
- [X] T039 [US1] Implement CommandListAdapter in app/src/main/java/com/alexaplease/ui/main/CommandListAdapter.java
- [X] T040 [US1] Implement MainActivity in app/src/main/java/com/alexaplease/ui/main/MainActivity.java with RecyclerView setup
- [X] T041 [US1] Add logic to load default command set from CommandRepository in MainActivity.onCreate()
- [X] T042 [US1] Add empty state logic when command list is empty
- [X] T043 [US1] Add item click listener to highlight/select command items
- [X] T044 [US1] Run User Story 1 tests - verify ALL PASS (green)
- [X] T045 [US1] Manual test on device: Launch app, verify list displays, scroll works, tap highlights item

**Checkpoint**: User Story 1 complete and independently testable. App displays command list successfully.

---

## Phase 4: User Story 2 - Write Commands to NFC Tags (Priority: P2)

**Goal**: Write command data to NFC tags with modal dialog, audio confirmation, and error handling

**Independent Test**: Select command → tap "Write to Tag" → modal appears → place tag near device → hear sound → modal dismisses

**Why P2**: Core unique value proposition. Requires NFC hardware for testing but delivers key differentiation.

### Tests for User Story 2 (TDD - Write First, Ensure FAIL)

- [X] T046 [P] [US2] Write unit tests for NFCService in app/src/test/java/com/alexaplease/services/NFCServiceTest.java (mock NfcAdapter)
- [X] T047 [P] [US2] Write unit tests for NFCHelper in app/src/test/java/com/alexaplease/utils/NFCHelperTest.java
- [X] T048 [P] [US2] Write unit tests for AudioHelper in app/src/test/java/com/alexaplease/utils/AudioHelperTest.java
- [X] T049 [US2] Write Espresso UI test for NFC write dialog display in app/src/androidTest/java/com/alexaplease/ui/dialogs/NFCWriteDialogTest.java
- [X] T050 [US2] Write integration test for simulated NFC write success scenario
- [X] T051 [US2] Write integration test for NFC write failure (corrupted tag) scenario
- [X] T052 [US2] Write integration test for NFC disabled scenario
- [X] T053 [US2] Run User Story 2 tests - verify ALL FAIL (no NFC implementation yet)

### Implementation for User Story 2

- [X] T054 [P] [US2] Create dialog_nfc_write.xml layout in app/src/main/res/layout/ with progress indicator and Cancel button
- [X] T055 [P] [US2] Implement NFCHelper utility in app/src/main/java/com/alexaplease/utils/NFCHelper.java (NDEF serialization)
- [X] T056 [P] [US2] Implement AudioHelper utility in app/src/main/java/com/alexaplease/utils/AudioHelper.java (play confirmation sound)
- [X] T057 [US2] Implement NFCService in app/src/main/java/com/alexaplease/services/NFCService.java (write/read NDEF messages)
- [X] T058 [US2] Implement NFCWriteDialogFragment in app/src/main/java/com/alexaplease/ui/dialogs/NFCWriteDialogFragment.java
- [X] T059 [US2] Add "Write to Tag" button to item_command.xml layout
- [X] T060 [US2] Add write button click listener in CommandListAdapter to show NFCWriteDialogFragment
- [X] T061 [US2] Add NFC permission request logic in MainActivity (runtime permission)
- [X] T062 [US2] Add NFC availability check in MainActivity.onCreate() with user messaging
- [X] T063 [US2] Add NFC foreground dispatch in MainActivity to handle tag detection
- [X] T064 [US2] Implement tag write logic: serialize NFCTagData → write to tag → play sound → dismiss dialog
- [X] T065 [US2] Add error handling for write failures with retry option
- [X] T066 [US2] Add error handling for NFC disabled state with prompt to enable
- [X] T067 [US2] Run User Story 2 tests - verify ALL PASS (green)
- [ ] T068 [US2] Manual test with physical NFC tags: Write command, verify sound plays, validate tag data with NFC reader app

**Checkpoint**: User Story 2 complete and independently testable. NFC tag writing works with proper error handling.

---

## Phase 5: User Story 3 - Edit Command Configurations (Priority: P3)

**Goal**: Allow users to edit command nicknames and Alexa command text with validation

**Independent Test**: Select command → tap Edit → modify fields → save → verify changes persist

**Why P3**: Enhances usability through personalization. App functions without it using defaults.

### Tests for User Story 3 (TDD - Write First, Ensure FAIL)

- [X] T069 [P] [US3] Write Espresso UI tests for EditCommandActivity in app/src/androidTest/java/com/alexaplease/ui/edit/EditCommandActivityTest.java
- [X] T070 [US3] Write UI test for nickname validation (empty, duplicate)
- [X] T071 [US3] Write UI test for command text validation (empty, missing "Alexa")
- [X] T072 [US3] Write UI test for unsaved changes confirmation dialog
- [X] T073 [US3] Write integration test for edit-save-persist workflow
- [X] T074 [US3] Run User Story 3 tests - verify ALL FAIL (no edit UI implementation yet)

### Implementation for User Story 3

- [X] T075 [P] [US3] Create activity_edit_command.xml layout in app/src/main/res/layout/ with TextInputLayouts for nickname and command text
- [X] T076 [US3] Implement EditCommandActivity in app/src/main/java/com/alexaplease/ui/edit/EditCommandActivity.java
- [X] T077 [US3] Add "Edit" button to item_command.xml layout
- [X] T078 [US3] Add edit button click listener in CommandListAdapter to launch EditCommandActivity
- [X] T079 [US3] Implement field validation in EditCommandActivity (nickname uniqueness, command text format)
- [X] T080 [US3] Add save button logic to persist changes via CommandRepository
- [X] T081 [US3] Add cancel button logic with unsaved changes confirmation dialog
- [X] T082 [US3] Add back button override with unsaved changes check
- [X] T083 [US3] Update modifiedDate timestamp on save
- [X] T084 [US3] Refresh command list in MainActivity after edit
- [X] T085 [US3] Run User Story 3 tests - verify ALL PASS (green)
- [X] T086 [US3] Manual test: Edit command, save, verify changes persist after app restart

**Checkpoint**: User Story 3 complete and independently testable. Command editing works with proper validation.

---

## Phase 6: User Story 4 - Export/Import Command Sets (Priority: P4)

**Goal**: Export command sets to JSON files and import from JSON with conflict resolution

**Independent Test**: Settings → Export → file created → clear data → Import → verify commands restored

**Why P4**: Data portability for backup and migration. Not essential for initial app function.

### Tests for User Story 4 (TDD - Write First, Ensure FAIL)

- [X] T087 [P] [US4] Write unit tests for ExportService in app/src/test/java/com/alexaplease/services/ExportServiceTest.java
- [X] T088 [P] [US4] Write unit tests for ImportService in app/src/test/java/com/alexaplease/services/ImportServiceTest.java
- [X] T089 [US4] Write Espresso UI tests for SettingsActivity in app/src/androidTest/java/com/alexaplease/ui/settings/SettingsActivityTest.java
- [X] T090 [US4] Write integration test for export workflow (create file, validate JSON)
- [X] T091 [US4] Write integration test for import workflow (valid JSON)
- [X] T092 [US4] Write integration test for import with invalid JSON (error handling)
- [X] T093 [US4] Write integration test for import with nickname conflicts (merge/overwrite dialog)
- [X] T094 [US4] Run User Story 4 tests - verify ALL FAIL (no export/import implementation yet)

### Implementation for User Story 4

- [X] T095 [P] [US4] Create activity_settings.xml layout in app/src/main/res/layout/ with Export and Import buttons
- [X] T096 [P] [US4] Implement ExportService in app/src/main/java/com/alexaplease/services/ExportService.java (serialize to JSON file)
- [X] T097 [P] [US4] Implement ImportService in app/src/main/java/com/alexaplease/services/ImportService.java (parse JSON, validate schema)
- [X] T098 [US4] Implement SettingsActivity in app/src/main/java/com/alexaplease/ui/settings/SettingsActivity.java
- [X] T099 [US4] Add Settings button click listener in MainActivity to launch SettingsActivity
- [X] T100 [US4] Add export button logic: show file picker, call ExportService, display success/error toast
- [X] T101 [US4] Add import button logic: show file picker, call ImportService, handle validation
- [X] T102 [US4] Implement conflict resolution dialog for duplicate nicknames during import
- [X] T103 [US4] Add storage permission request if needed (Android 10+ scoped storage)
- [X] T104 [US4] Add file size validation before import (warn if >1MB)
- [X] T105 [US4] Update lastExportDate and lastImportDate in AppSettings after operations
- [X] T106 [US4] Run User Story 4 tests - verify ALL PASS (green)
- [X] T107 [US4] Manual test: Export commands, clear app data, import, verify restoration

**Checkpoint**: User Story 4 complete and independently testable. Export/Import works with validation and conflict resolution.

---

## Phase 7: Polish & Cross-Cutting Concerns

**Purpose**: Final quality improvements, documentation, and release readiness

- [ ] T108 [P] Add loading states/progress indicators for slow operations (import, large lists)
- [ ] T109 [P] Implement error logging for debugging (write errors to app log file)
- [ ] T110 [P] Add analytics events for key user actions (optional, respecting privacy)
- [ ] T111 Add app icon and splash screen in app/src/main/res/drawable/
- [X] T112 [P] Create README.md with setup instructions for Alexa CLI
- [X] T113 [P] Document NFC tag format in README.md for end users
- [X] T114 [P] Document export/import JSON schema in README.md
- [X] T115 Run Android Lint checks: ./gradlew lint, fix all critical issues
- [X] T116 Run all unit tests: ./gradlew test, verify 100% pass
- [ ] T117 Run all instrumentation tests: ./gradlew connectedAndroidTest, verify 100% pass
- [ ] T118 Test on multiple Android versions (API 21, 24, 29, 34)
- [ ] T119 Test on devices from different manufacturers (Samsung, Google, OnePlus)
- [X] T120 Verify app size <50MB: ./gradlew assembleRelease, check APK size
- [ ] T121 Profile memory usage during typical usage, verify <200MB
- [ ] T122 Test all quickstart.md scenarios manually
- [ ] T123 Generate test coverage report: ./gradlew testDebugUnitTestCoverage, verify >70% for critical paths
- [X] T124 Create release build: ./gradlew assembleRelease, verify no crashes
- [ ] T125 Tag release in git: git tag v1.0.0

**Checkpoint**: Feature complete, polished, documented, and release-ready.

---

## Dependencies & Execution Strategy

### User Story Completion Order

```
Phase 1 (Setup) → Phase 2 (Foundation)
                        ↓
        ┌───────────────┼───────────────┐
        ↓               ↓               ↓
    Phase 3 (US1)   Phase 4 (US2)   Phase 5 (US3)   Phase 6 (US4)
        MVP         [depends on       [depends on     [depends on
                     US1 complete]    US1 complete]   US1 complete]
        ↓               ↓               ↓               ↓
        └───────────────┴───────────────┴───────────────┘
                            ↓
                    Phase 7 (Polish)
```

**Critical Path (MVP)**:
1. Phase 1 (Setup) → T001-T013
2. Phase 2 (Foundation) → T014-T030
3. Phase 3 (US1 - View Commands) → T031-T045

**Parallel Opportunities**:
- After Foundation complete: US1, US2, US3, US4 can be developed in parallel by different developers
- US2, US3, US4 all depend on US1 for the command list UI
- Within each phase, tasks marked [P] can be done simultaneously

### Implementation Strategy

**MVP First (Recommended)**:
1. Complete Phase 1-3 (Setup → Foundation → US1)
2. Deploy MVP to users for feedback
3. Then implement US2 (NFC) for core value proposition
4. Add US3 (Edit) and US4 (Export/Import) based on user needs

**Full Implementation**:
- All phases must be completed in order
- Each user story is independently testable
- Tests must pass before moving to next phase

---

## Task Summary

**Total Tasks**: 125

**Breakdown by Phase**:
- Phase 1 (Setup): 13 tasks
- Phase 2 (Foundation): 17 tasks (10 tests + 7 implementation)
- Phase 3 (US1 - View Commands): 15 tasks (5 tests + 10 implementation)
- Phase 4 (US2 - NFC Write): 23 tasks (8 tests + 15 implementation)
- Phase 5 (US3 - Edit Commands): 18 tasks (6 tests + 12 implementation)
- Phase 6 (US4 - Export/Import): 21 tasks (8 tests + 13 implementation)
- Phase 7 (Polish): 18 tasks

**Parallel Execution Potential**:
- Phase 1: 4 parallel tasks (T005-T007, T009-T010)
- Phase 2: 7 parallel tasks (T014-T017 tests, T021-T025 models, T027-T028 repositories)
- Phase 3: 3 parallel tasks (T031, T036-T038)
- Phase 4: 5 parallel tasks (T046-T048 tests, T054-T056 utilities)
- Phase 5: 1 parallel task (T069-T070 tests)
- Phase 6: 3 parallel tasks (T087-T088 tests, T095-T097 services)
- Phase 7: 3 parallel tasks (T108-T110, T112-T114)

**Total Parallelizable Tasks**: 26 out of 125 (21%)

**Test Tasks**: 37 out of 125 (30%)

**MVP Scope (Phase 1-3)**: 45 tasks - Delivers viewable command list

**Full Feature Scope**: 125 tasks - All 4 user stories + polish

---

## Format Validation: ✅ PASS

All tasks follow the required checklist format:
- ✅ Checkbox: `- [ ]`
- ✅ Task ID: Sequential T001-T125
- ✅ [P] marker: 26 parallelizable tasks marked
- ✅ [Story] label: All user story tasks labeled (US1-US4)
- ✅ File paths: Included in task descriptions where applicable
- ✅ Clear descriptions: Each task is actionable and specific

---

**Document Status**: Complete  
**Generated**: 2026-02-14  
**Ready for**: Implementation via TDD workflow
