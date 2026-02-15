# Quickstart: Command Manager & NFC Writer

**Feature**: 001-command-manager  
**Date**: 2026-02-14  
**Purpose**: Testing scenarios, integration workflows, and getting started guide

---

## Prerequisites

### Required Hardware
- Android device with NFC capability (for NFC testing)
- NFC tags: NTAG213, NTAG215, or NTAG216 (minimum 144 bytes)
- Test device running Android 5.0 (API 21) or higher

### Required Software
- Android Studio (latest stable)
- JDK 11 or higher
- Android SDK with API 34
- Physical device or emulator (NFC features require physical device)

### Development Environment Setup

```bash
# Clone repository
git clone <repository-url>
cd Alexa_Please

# Checkout feature branch
git checkout 001-command-manager

# Open in Android Studio
# File → Open → Select Alexa_Please directory

# Sync Gradle dependencies
# Android Studio will prompt - click "Sync Now"

# Connect Android device via USB
# Enable Developer Options and USB Debugging on device

# Verify device connection
adb devices
```

---

## Quick Start: Running the App

### 1. First Launch

```bash
# Build and install on connected device
./gradlew installDebug

# Or use Android Studio: Run → Run 'app'
```

**Expected Behavior**:
1. App launches with default command set visible
2. Command list displays sample commands with nicknames
3. Settings button visible at bottom
4. No crashes or errors in Logcat

### 2. Test User Story 1: View Commands

**Test Case**: View Preconfigured Commands

**Steps**:
1. Launch app
2. Observe command list on main screen
3. Scroll through list
4. Tap on a command item

**Expected Results**:
- ✅ List renders in <1 second
- ✅ All commands show nicknames clearly
- ✅ List scrolls smoothly
- ✅ Tapped item highlights or shows selection state
- ✅ No empty state message (default commands present)

**Test Data**: Default command set with 5-10 sample commands

---

### 3. Test User Story 2: Write NFC Tag

**Test Case**: Write Command to NFC Tag

**Prerequisites**: Physical NFC-enabled Android device, blank NFC tag

**Steps**:
1. Launch app
2. Select a command from list (tap and hold or use action button)
3. Tap "Write to Tag" button
4. Observe modal dialog
5. Place NFC tag near device (usually back of phone)
6. Wait for confirmation

**Expected Results**:
- ✅ Modal appears with write instructions
- ✅ Cancel button visible and functional
- ✅ Tag detected within 2 seconds of proximity
- ✅ Write completes within 5 seconds total
- ✅ Confirmation sound plays
- ✅ Modal dismisses automatically
- ✅ No data corruption (verify by reading tag)

**Common Issues**:
- **Tag not detected**: Ensure NFC enabled in device settings
- **Write fails**: Try different tag position, some devices have offset NFC antenna
- **No sound**: Check device volume, verify soundEnabled=true in settings

---

### 4. Test User Story 3: Edit Command

**Test Case**: Edit Command Nickname and Text

**Steps**:
1. Launch app
2. Long-press a command or tap Edit button
3. Edit screen appears
4. Modify nickname field
5. Modify command text field
6. Tap "Save"

**Expected Results**:
- ✅ Edit screen displays current values
- ✅ Text fields are editable
- ✅ Save button updates command
- ✅ Return to command list
- ✅ Changes visible immediately
- ✅ Changes persisted (close and reopen app)

**Validation Tests**:
- Empty nickname → Should show error, prevent save
- Empty command text → Should show error, prevent save
- Command text without "Alexa" → Should show warning or validation error
- Duplicate nickname → Should show error (unique constraint)

---

### 5. Test User Story 4: Export/Import

**Test Case**: Export and Import Command Sets

**Steps - Export**:
1. Tap Settings button
2. Tap "Export Commands"
3. Choose export location (e.g., Downloads)
4. Confirm export

**Expected Results - Export**:
- ✅ File picker opens
- ✅ Export completes within 2 seconds
- ✅ Success message displays
- ✅ JSON file created at chosen location
- ✅ File is valid JSON (can open in text editor)

**Steps - Import**:
1. Tap Settings button
2. Tap "Import Commands"
3. Select exported JSON file
4. Handle any conflicts if prompted
5. Return to command list

**Expected Results - Import**:
- ✅ File picker opens
- ✅ Import completes within 3 seconds
- ✅ Success message displays
- ✅ Imported commands visible in list
- ✅ No data loss or corruption

**Edge Case Tests**:
- Import invalid JSON → Should show clear error message
- Import empty file → Should handle gracefully
- Import huge file (1000+ commands) → Should show progress indicator

---

## Integration Testing Scenarios

### Scenario 1: End-to-End Command Creation to NFC Write

**Objective**: Verify complete workflow from creating new command to writing it to tag

**Steps**:
1. Launch app
2. Create new command with nickname "Test Light" and text "Alexa, turn on test light"
3. Save command
4. Select newly created command
5. Write to NFC tag
6. Read tag with another NFC reader app to verify data

**Expected Flow**:
```
[Create] → [Save] → [Select] → [Write Modal] → [Tag Detected] → [Write Success] → [Sound] → [Close Modal]
```

**Success Criteria**:
- Command appears in list after save
- NFC tag contains correct JSON payload
- Tag is readable by external NFC tools
- App can read its own tags

---

### Scenario 2: Import → Edit → Export Round-Trip

**Objective**: Verify data integrity through export/import cycle

**Steps**:
1. Start with default command set
2. Export commands to file A
3. Edit 2-3 commands (change nicknames)
4. Export commands to file B
5. Clear app data (or uninstall/reinstall)
6. Import file B
7. Verify all edits are present

**Expected Results**:
- All command data preserved
- Timestamps updated appropriately
- No data corruption
- Import file matches export file structure

---

### Scenario 3: NFC Tag Lifecycle

**Objective**: Test NFC tag through multiple write and read cycles

**Steps**:
1. Write command "Test 1" to tag
2. Read tag with app → Should display "Test 1"
3. Overwrite tag with command "Test 2"
4. Read tag with app → Should display "Test 2"
5. Write tag with another NFC app (non-Alexa Please data)
6. Try to read with Alexa Please app

**Expected Results**:
- Overwrite succeeds, old data replaced
- App correctly identifies its own tags
- Foreign tags rejected with clear message: "Tag written by another app"

---

## Manual Testing Checklist

Before marking feature complete, test all scenarios below:

### UI/UX Testing
- [ ] App launches without crashes
- [ ] All text is readable and properly sized
- [ ] Buttons and touch targets are accessible (min 48dp)
- [ ] Material Design theme applied correctly
- [ ] Dark mode works (if implemented)
- [ ] Rotation handled gracefully (state preserved)
- [ ] Back button navigation works as expected
- [ ] Progress indicators shown during long operations

### NFC Testing
- [ ] Write succeeds on NTAG213 tags
- [ ] Write succeeds on NTAG215 tags
- [ ] Write succeeds on NTAG216 tags
- [ ] Read-only tag shows appropriate error
- [ ] Locked tag shows appropriate error
- [ ] Tag removed during write shows retry option
- [ ] NFC disabled shows prompt to enable
- [ ] Device without NFC shows graceful message

### Data Persistence Testing
- [ ] Commands persist after app close
- [ ] Settings persist after app close
- [ ] Export creates valid file
- [ ] Import restores exact data
- [ ] App survives low memory situations
- [ ] No data loss on app crash/force close

### Edge Cases
- [ ] Command list with 100+ items performs well
- [ ] Very long command text (500 chars) displays correctly
- [ ] Special characters in nicknames (emoji, unicode)
- [ ] Rapid button clicks don't cause crashes
- [ ] Network disconnected (app should work offline)
- [ ] Low battery doesn't cause data loss
- [ ] Storage nearly full handled gracefully

---

## Performance Testing

### Metrics to Verify

| Metric | Target | How to Measure |
|--------|--------|----------------|
| App launch time | <3 seconds | Logcat: ActivityManager launch time |
| Command list render | <1 second | Visual observation + Systrace |
| NFC write operation | <5 seconds | Stopwatch from button press to sound |
| Export (100 commands) | <2 seconds | Stopwatch |
| Import (100 commands) | <3 seconds | Stopwatch |
| UI responsiveness | <100ms | Touch to visual feedback |

### Performance Test Procedure

```bash
# 1. Enable performance logging
adb shell setprop log.tag.ActivityManager VERBOSE

# 2. Launch app and monitor
adb logcat | grep "ActivityManager"

# 3. Record launch time
# Look for: "Displayed com.alexaplease/.MainActivity: +XXXms"

# 4. Use Android Studio Profiler for detailed analysis
# View → Tool Windows → Profiler
```

---

## Debugging Tips

### Logcat Filters

```bash
# Filter for app logs only
adb logcat | grep "com.alexaplease"

# Filter for NFC events
adb logcat | grep "NFC"

# Filter for errors only
adb logcat *:E
```

### Common Issues and Solutions

| Issue | Possible Cause | Solution |
|-------|----------------|----------|
| App crashes on launch | Missing dependencies | Run `./gradlew clean build` |
| NFC not working | Permission not granted | Check AndroidManifest.xml, verify runtime permission request |
| Tags not writing | Wrong NDEF format | Verify NFCService serialization logic |
| JSON import fails | Schema mismatch | Validate against storage-schema.json |
| Slow UI | Main thread blocking | Move file I/O to background thread |

### Test Data Generation

```bash
# Generate test command set JSON
cat > test_commands.json << EOF
{
  "setId": "set_test",
  "setName": "Test Commands",
  "commands": [
    {
      "id": "cmd_1_test",
      "nickname": "Test Command 1",
      "alexaCommandText": "Alexa, test command one",
      "commandSetId": "set_test",
      "createdDate": "2026-02-14T10:00:00Z",
      "modifiedDate": "2026-02-14T10:00:00Z",
      "isActive": true
    }
  ],
  "createdDate": "2026-02-14T10:00:00Z",
  "modifiedDate": "2026-02-14T10:00:00Z",
  "isDefault": false,
  "version": "1.0"
}
EOF

# Push to device for import testing
adb push test_commands.json /sdcard/Download/
```

---

## Automated Test Execution

### Run Unit Tests

```bash
# Run all unit tests
./gradlew test

# Run tests for specific package
./gradlew test --tests "com.alexaplease.models.*"

# Generate test coverage report
./gradlew testDebugUnitTestCoverage
# Report at: app/build/reports/coverage/test/debug/index.html
```

### Run Instrumentation Tests

```bash
# Run all instrumentation tests (requires connected device)
./gradlew connectedAndroidTest

# Run specific test class
./gradlew connectedAndroidTest -Pandroid.testInstrumentationRunnerArguments.class=com.alexaplease.ui.MainActivityTest
```

### Continuous Integration

```yaml
# Example GitHub Actions workflow
name: Android CI
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 11
        uses: actions/setup-java@v2
        with:
          java-version: '11'
      - name: Run unit tests
        run: ./gradlew test
      - name: Build APK
        run: ./gradlew assembleDebug
```

---

## Next Steps After Quickstart

1. **Complete Phase 1**: Review this quickstart for completeness
2. **Generate Tasks**: Run `/speckit.tasks` command to generate implementation tasks
3. **Begin Implementation**: Follow TDD workflow - write tests first
4. **Continuous Testing**: Use this guide throughout development for validation

---

## Additional Resources

- [Android NFC Guide](https://developer.android.com/guide/topics/connectivity/nfc)
- [Material Design Components](https://material.io/develop/android)
- [Espresso Testing](https://developer.android.com/training/testing/espresso)
- [Gson Documentation](https://github.com/google/gson/blob/master/UserGuide.md)

---

**Document Status**: Complete  
**Last Updated**: 2026-02-14  
**Maintainer**: Development Team
