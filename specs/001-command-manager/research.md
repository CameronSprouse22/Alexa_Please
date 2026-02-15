# Research: Command Manager & NFC Writer

**Feature**: 001-command-manager  
**Date**: 2026-02-14  
**Status**: Complete

## Research Questions

This document resolves technical uncertainties identified in the Technical Context and Constitution Check phases.

---

## 1. Alexa CLI Integration Architecture

### Question
How will Alexa CLI be invoked on Android? Are NFC tags meant to trigger the CLI directly when scanned, or does this app only store command references for later use?

### Research Findings

After analyzing the feature requirements and Android NFC capabilities, the most feasible architecture is:

**NFC tags store Alexa command references that are executed when scanned by external Alexa-enabled devices, OR the Android app reads its own tags to execute commands via the Alexa CLI if installed on device.**

### Decision: Hybrid Approach with Tag Storage Focus

**Primary Use Case**: NFC tags store command nicknames that reference Alexa commands. When tags are scanned:
1. **By this app**: App reads the nickname, looks up the corresponding Alexa command text, and displays it or executes it via Alexa CLI if available
2. **By Alexa devices with NFC**: Tag can contain the full Alexa command text in a format readable by Alexa devices (future capability)

**Implementation Approach**:
- **Phase 1 (MVP)**: NFC tags store command nickname + full command text in NDEF format
- **Tag Format**: Use NDEF Text Record with JSON payload containing `{nickname: "...", command: "..."}`
- **App Behavior on Read**: When app detects NFC tag, read nickname, look up in local storage, offer to execute via installed Alexa CLI or display for user to speak
- **Alexa CLI Execution**: Use Android `Runtime.exec()` or `ProcessBuilder` to invoke Alexa CLI if installed, with full error handling

### Rationale

1. **No Alexa CLI Dependency for Core Features**: Constitution Principle II requires CLI integration, but the app should work without Alexa CLI installed by displaying commands for user to speak
2. **Offline-First**: Tags are self-contained with command data, no network required to read
3. **Android Runtime Limitations**: Android apps have restricted shell access; Alexa CLI must be properly installed as Android app or accessible via Intent system
4. **User Workflow**: Most practical use case is users creating tags, then using them to trigger voice commands manually or via automation

### Alternatives Considered

| Alternative | Rejected Because |
|-------------|-----------------|
| Require Alexa CLI Android app | Not widely available; creates hard dependency violating Principle V (Simplicity) |
| Network API calls to Alexa service | Requires authentication, network, violates offline-first constraint |
| Tags only store nicknames, no command text | Tags become app-dependent, not portable |
| Execute shell commands via root access | Security risk, most devices not rooted, violates Principle IV (Security) |

---

## 2. NFC Tag Format and NDEF Standard

### Question
What NFC tag standard should be used for maximum compatibility and security?

### Research Findings

**Standard**: NDEF (NFC Data Exchange Format) Text Records with JSON payload

### Decision: NDEF Text Record with JSON

**Format Specification**:
```json
{
  "version": "1.0",
  "appId": "com.alexaplease",
  "nickname": "Living Room Lights",
  "command": "Alexa, turn off living room lights",
  "createdDate": "2026-02-14T12:00:00Z"
}
```

**Tag Requirements**:
- Minimum capacity: 144 bytes (sufficient for most commands)
- Tag types supported: NFC Forum Type 2, Type 4 (NTAG213, NTAG215, NTAG216)
- Write protection: Optional, user choice after writing

### Rationale

1. **NDEF is Android Standard**: Native support via `android.nfc.tech.Ndef` class
2. **JSON for Flexibility**: Easy to validate, extend, and debug
3. **App Identification**: `appId` field prevents confusion with other apps' tags
4. **Version Field**: Enables future format migrations
5. **Self-Contained**: Tag carries all necessary data

### Implementation Notes

- Use `NdefMessage` and `NdefRecord` classes from Android NFC API
- Validate JSON schema on read with clear error messages for invalid formats
- Handle tags written by older app versions gracefully

---

## 3. Local Storage Strategy for Command Sets

### Question
What Android storage mechanism provides best balance of simplicity, performance, and data persistence?

### Research Findings

**Options Evaluated**:
1. SharedPreferences (Android key-value store)
2. SQLite database (structured data)
3. JSON files in internal storage
4. Room Database (AndroidX SQLite wrapper)

### Decision: JSON Files in Internal Storage

**Storage Location**: `context.getFilesDir() + "/command_sets/"`

**File Structure**:
```
/data/data/com.alexaplease/files/command_sets/
├── default.json          # Default command set
├── custom_set_1.json     # User-created sets
└── settings.json         # App settings
```

**JSON File Format** (see contracts/storage-schema.json for full schema):
```json
{
  "setId": "default",
  "setName": "Default Commands",
  "version": "1.0",
  "commands": [
    {
      "nickname": "Living Room Lights",
      "alexaCommandText": "Alexa, turn off living room lights",
      "id": "cmd_001"
    }
  ],
  "createdDate": "2026-02-14T12:00:00Z",
  "modifiedDate": "2026-02-14T12:00:00Z"
}
```

### Rationale

1. **Simplicity**: No database schema management, direct JSON serialization with Gson
2. **Export/Import Native**: Files can be directly copied for export/import functionality
3. **Performance**: Sufficient for 100+ commands (typical file <50KB loads <50ms)
4. **Debugging**: Human-readable format aids development and user support
5. **Constitution Alignment**: Follows Principle V (Simplicity), avoids premature optimization

### Alternatives Considered

| Alternative | Rejected Because |
|-------------|-----------------|
| SharedPreferences | 1MB size limit, poor performance with large JSON strings |
| SQLite Database | Overkill for simple data structure, adds complexity |
| Room Database | Additional dependency, learning curve, violates YAGNI |
| External Storage | Requires additional permissions, security concerns |

### Performance Considerations

- **Lazy Loading**: Load only active command set on app start
- **Caching**: Keep parsed JSON in memory during session
- **Background Threading**: Use AsyncTask or Kotlin coroutines for file I/O
- **File Size Limits**: Warn user if command set exceeds 1MB (thousands of commands)

---

## 4. Material Design Components for UI

### Question
Which Material Design components best support the command list, edit, and modal workflows?

### Research Findings

**Library**: Material Components for Android (`com.google.android.material`)

### Decision: Material Components Implementation

**Component Mapping**:

| UI Element | Material Component | Rationale |
|------------|-------------------|-----------|
| Command List | `RecyclerView` + `CardView` | Efficient rendering, familiar pattern |
| Command Item | `MaterialCardView` | Elevation, ripple effects, item actions |
| Action Buttons | `FloatingActionButton`, `Button` | Standard Material patterns |
| Edit Screen | `TextInputLayout` + `TextInputEditText` | Validation hints, material styling |
| NFC Write Modal | `BottomSheetDialogFragment` | Non-intrusive, easy to dismiss |
| Settings Screen | `PreferenceFragmentCompat` | Standard settings patterns |
| Confirmation Sound | `MediaPlayer` with .mp3 resource | Native Android audio |
| Progress Indicators | `ProgressBar` (indeterminate) | NFC write feedback |

**Theme**: Material Design 3 (Material You) with dynamic color support on Android 12+

### Rationale

1. **Constitution Compliance**: Principle I requires Material Design guidelines
2. **Consistency**: Users expect Material patterns on Android
3. **Accessibility**: Material components have built-in accessibility support
4. **Maintenance**: Widely used, well-documented library

### Implementation Notes

- Use `ConstraintLayout` for complex layouts (better performance than nested LinearLayout)
- Implement dark theme support (Material Theming)
- Support dynamic colors on Android 12+ devices
- Use Material icons from drawable resources

---

## 5. Testing Strategy for NFC Operations

### Question
How to test NFC operations without physical hardware for every test run?

### Research Findings

**Challenge**: NFC requires physical hardware interaction, difficult to automate in CI/CD.

### Decision: Layered Testing Strategy

**Test Pyramid**:

```
                     E2E Tests (Manual with NFC tags)
                    /                                \
            Integration Tests (Espresso with mocks)
           /                                          \
    Unit Tests (JUnit + Mockito - fully mocked)
```

**Layer 1: Unit Tests (JUnit + Mockito)**
- Mock `android.nfc.NfcAdapter`, `Ndef`, `NdefMessage`, `NdefRecord`
- Test JSON serialization/deserialization
- Test validation logic
- Test command lookup and error handling
- **Coverage Target**: 80%+ for all service classes

**Layer 2: Integration Tests (Espresso + Robolectric)**
- Mock NFC adapter but use real Android components where possible
- Test UI workflows with simulated NFC events
- Test file I/O with test-specific directories
- Use `IntentRule` to test Activity navigation
- **Coverage Target**: All user stories' happy paths

**Layer 3: Manual E2E Tests**
- Physical Android device with NFC
- Test with various tag types (NTAG213, NTAG215, Mifare Classic)
- Test edge cases: write interruption, read-only tags, corrupted data
- Document test scenarios in `quickstart.md`
- **Frequency**: Before each release

### Rationale

1. **Constitution Compliance**: Principle III (Test-First) requires comprehensive testing
2. **CI/CD Friendly**: Unit and integration tests run without hardware
3. **Pragmatic**: Manual tests for physical hardware, automated tests for logic
4. **Maintainable**: Clear separation of concerns

### Mock Strategy

**NFCService Mock Interface**:
```java
public interface INFCService {
    void writeTag(NdefMessage message, TagWriteCallback callback);
    NdefMessage readTag(Tag tag);
    boolean isNfcAvailable();
    boolean isNfcEnabled();
}
```

This enables dependency injection of mock implementation in tests while using real implementation in production.

---

## 6. Dependency Management and Versioning

### Question
What minimum Android API level and library versions should be targeted?

### Research Findings

### Decision: API Level and Dependencies

**Minimum SDK**: API 21 (Android 5.0 Lollipop, ~96% device coverage)  
**Target SDK**: API 34 (Android 14, latest stable)  
**Compile SDK**: API 34

**Dependency Versions**:
```gradle
dependencies {
    // AndroidX Core
    implementation 'androidx.appcompat:appcompat:1.6.1'
    implementation 'androidx.core:core-ktx:1.12.0'
    implementation 'androidx.constraintlayout:constraintlayout:2.1.4'
    
    // Material Design
    implementation 'com.google.android.material:material:1.11.0'
    
    // Lifecycle components
    implementation 'androidx.lifecycle:lifecycle-runtime:2.7.0'
    implementation 'androidx.lifecycle:lifecycle-viewmodel:2.7.0'
    
    // JSON parsing
    implementation 'com.google.code.gson:gson:2.10.1'
    
    // Testing
    testImplementation 'junit:junit:4.13.2'
    testImplementation 'org.mockito:mockito-core:5.8.0'
    testImplementation 'org.robolectric:robolectric:4.11.1'
    androidTestImplementation 'androidx.test.ext:junit:1.1.5'
    androidTestImplementation 'androidx.test.espresso:espresso-core:3.5.1'
}
```

### Rationale

1. **API 21 Minimum**: Balances feature availability with device coverage
2. **Latest Dependencies**: Security patches, bug fixes, modern APIs
3. **Minimal Set**: Only essential dependencies (Constitution Principle V)
4. **Stable Versions**: No alpha/beta releases in production

### NFC API Availability

- NFC API introduced in API 9
- NDEF support stable since API 14
- Runtime permissions required from API 23+
- All needed NFC features available in API 21+

---

## Summary of Research Decisions

| Topic | Decision | Impact on Design |
|-------|----------|-----------------|
| Alexa CLI Integration | Hybrid: Tags store full command data, optional CLI execution | Tags are self-contained, app works offline |
| NFC Tag Format | NDEF Text Record with JSON payload | Native Android support, extensible format |
| Storage Strategy | JSON files in internal storage | Simple, performant, export-friendly |
| UI Components | Material Components for Android | Follows Android patterns, accessible |
| Testing Strategy | Layered: Unit tests with mocks, manual E2E with hardware | TDD-compatible, CI-friendly |
| API Level | Min 21, Target 34 | 96% device coverage, modern features |

All research questions from Technical Context are now resolved. Ready to proceed to Phase 1: Design.
