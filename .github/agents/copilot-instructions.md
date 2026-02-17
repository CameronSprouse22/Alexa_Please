# Alexa_Please Development Guidelines

Auto-generated from all feature plans. Last updated: 2026-02-14

## Active Technologies
- Java 8 (with desugaring via `coreLibraryDesugaringEnabled`), JDK 18 for build tooling + AndroidX (appcompat 1.6.1, core 1.12.0, constraintlayout 2.1.4, recyclerview 1.3.2), Material Components 1.11.0, Gson 2.10.1, desugar_jdk_libs 2.0.4 (001-command-manager)
- JSON files in `context.getFilesDir()` for command sets; SharedPreferences for app settings (001-command-manager)

- Java (Android-compatible, targeting Java 8+ language features via Android desugaring) + Android SDK, AndroidX libraries, Material Design Components, Gson (JSON serialization), android.nfc package (001-command-manager)

## Project Structure

```text
src/
tests/
```

## Commands

# Add commands for Java (Android-compatible, targeting Java 8+ language features via Android desugaring)

## Code Style

Java (Android-compatible, targeting Java 8+ language features via Android desugaring): Follow standard conventions

## Recent Changes
- 001-command-manager: Added Java 8 (with desugaring via `coreLibraryDesugaringEnabled`), JDK 18 for build tooling + AndroidX (appcompat 1.6.1, core 1.12.0, constraintlayout 2.1.4, recyclerview 1.3.2), Material Components 1.11.0, Gson 2.10.1, desugar_jdk_libs 2.0.4

- 001-command-manager: Added Java (Android-compatible, targeting Java 8+ language features via Android desugaring) + Android SDK, AndroidX libraries, Material Design Components, Gson (JSON serialization), android.nfc package

<!-- MANUAL ADDITIONS START -->
<!-- MANUAL ADDITIONS END -->
