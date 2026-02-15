# Data Model: Command Manager & NFC Writer

**Feature**: 001-command-manager  
**Date**: 2026-02-14  
**Status**: Complete

This document defines the data entities, their attributes, relationships, validation rules, and state transitions for the Command Manager & NFC Writer feature.

---

## Entity Overview

```
┌─────────────────┐
│   CommandSet    │
│  (aggregates)   │
└────────┬────────┘
         │ 1
         │
         │ *
    ┌────▼────────┐
    │   Command   │
    └─────────────┘
         │
         │ references by nickname
         │
    ┌────▼────────┐
    │  NFCTagData │
    └─────────────┘

┌──────────────┐
│ AppSettings  │
│ (singleton)  │
└──────────────┘
```

---

## 1. Command

Represents a single Alexa command configuration with a user-friendly nickname.

### Attributes

| Attribute | Type | Required | Validation | Description |
|-----------|------|----------|------------|-------------|
| `id` | String | Yes | Pattern: `cmd_[0-9]+`, Unique within set | Unique identifier for the command |
| `nickname` | String | Yes | 1-50 chars, Unique within set, Non-empty | User-friendly display name |
| `alexaCommandText` | String | Yes | 10-500 chars, Non-empty, Must start with "Alexa" (case-insensitive) | The actual Alexa command to execute |
| `commandSetId` | String | Yes | Must reference existing CommandSet | Foreign key to parent CommandSet |
| `createdDate` | ISO 8601 DateTime | Yes | Valid timestamp | When command was created |
| `modifiedDate` | ISO 8601 DateTime | Yes | Valid timestamp, >= createdDate | When command was last modified |
| `isActive` | Boolean | No (default: true) | true/false | Whether command is active or archived |

### Validation Rules

1. **Nickname Uniqueness**: Within a CommandSet, no two Commands can have the same nickname (case-insensitive comparison)
2. **Command Text Format**: Must be a valid Alexa command (starts with "Alexa," or similar wake word)
3. **ID Generation**: Auto-generated using format `cmd_[timestamp]_[random]` to ensure uniqueness
4. **Modification Tracking**: `modifiedDate` must be updated whenever nickname or alexaCommandText changes

### State Transitions

```
     [New] 
       │
       │ create()
       ▼
    [Active] ◄───► [Active] (via edit)
       │
       │ archive() [future: soft delete]
       ▼
   [Archived]
```

### Example

```json
{
  "id": "cmd_1708012800_a3f",
  "nickname": "Living Room Lights Off",
  "alexaCommandText": "Alexa, turn off the living room lights",
  "commandSetId": "set_default",
  "createdDate": "2026-02-14T10:30:00Z",
  "modifiedDate": "2026-02-14T10:30:00Z",
  "isActive": true
}
```

---

## 2. CommandSet

Represents a collection of related commands organized into a named set.

### Attributes

| Attribute | Type | Required | Validation | Description |
|-----------|------|----------|------------|-------------|
| `setId` | String | Yes | Pattern: `set_[a-z0-9_]+`, Unique globally | Unique identifier for the set |
| `setName` | String | Yes | 1-100 chars, Non-empty | User-friendly display name |
| `commands` | Array<Command> | Yes | Can be empty array | List of commands in this set |
| `createdDate` | ISO 8601 DateTime | Yes | Valid timestamp | When set was created |
| `modifiedDate` | ISO 8601 DateTime | Yes | Valid timestamp, >= createdDate | When set was last modified |
| `isDefault` | Boolean | No (default: false) | true/false | Whether this is the default command set |
| `version` | String | Yes | Semantic version (e.g., "1.0") | Schema version for forward compatibility |

### Validation Rules

1. **Set Name Uniqueness**: No two CommandSets can have the same setName (case-insensitive)
2. **Default Set**: Only one CommandSet can have `isDefault = true`
3. **Command Limit**: Maximum 500 commands per set (performance constraint)
4. **Cascade Updates**: When setName changes, modifiedDate must be updated
5. **Command Integrity**: All nested Command objects must have commandSetId matching parent setId

### Relationships

- **Contains**: One CommandSet contains zero to many Commands (1:N)
- **Commands are nested**: Commands stored as array within CommandSet JSON

### State Transitions

```
     [New] 
       │
       │ create()
       ▼
    [Active] ◄───► [Active] (via add/edit/remove commands)
       │
       │ export()
       ▼
  [Exported] (file on disk)
       │
       │ import()
       ▼
    [Imported/Merged]
```

### Example

```json
{
  "setId": "set_default",
  "setName": "Default Commands",
  "commands": [
    {
      "id": "cmd_1708012800_a3f",
      "nickname": "Living Room Lights Off",
      "alexaCommandText": "Alexa, turn off the living room lights",
      "commandSetId": "set_default",
      "createdDate": "2026-02-14T10:30:00Z",
      "modifiedDate": "2026-02-14T10:30:00Z",
      "isActive": true
    }
  ],
  "createdDate": "2026-02-14T10:00:00Z",
  "modifiedDate": "2026-02-14T10:30:00Z",
  "isDefault": true,
  "version": "1.0"
}
```

---

## 3. NFCTagData

Represents the data structure written to and read from NFC tags. This is the NDEF payload format.

### Attributes

| Attribute | Type | Required | Validation | Description |
|-----------|------|----------|------------|-------------|
| `version` | String | Yes | Semantic version (e.g., "1.0") | Format version for backward compatibility |
| `appId` | String | Yes | Must be "com.alexaplease" | Application identifier |
| `nickname` | String | Yes | 1-50 chars, Non-empty | Command nickname reference |
| `command` | String | Yes | 10-500 chars, Non-empty | Full Alexa command text |
| `commandId` | String | No | Pattern: `cmd_[0-9]+` | Optional command ID for lookup |
| `writeDate` | ISO 8601 DateTime | Yes | Valid timestamp | When tag was written |
| `tagId` | String | No | Hex string | Optional NFC tag UID for tracking |

### Validation Rules

1. **Version Compatibility**: App must support reading tags with version 1.x format
2. **AppId Check**: On read, verify appId matches "com.alexaplease" to detect foreign tags
3. **Size Limit**: Total NDEF payload must fit in 144 bytes (minimum NTAG213 capacity)
4. **Character Encoding**: UTF-8 encoding for all text fields
5. **Graceful Degradation**: If commandId lookup fails, use command text directly

### NDEF Format

**NDEF Record Type**: NFC Forum Well-Known Type "T" (Text Record)  
**Language Code**: "en"  
**Payload**: JSON string (UTF-8 encoded)

### State Transitions

```
   [In Memory]
       │
       │ serializeForNFC()
       ▼
  [NDEF Message]
       │
       │ write to tag
       ▼
  [On NFC Tag]
       │
       │ read from tag
       ▼
  [NDEF Message]
       │
       │ parseFromNFC()
       ▼
   [In Memory]
```

### Example (JSON Payload on Tag)

```json
{
  "version": "1.0",
  "appId": "com.alexaplease",
  "nickname": "Living Room Lights Off",
  "command": "Alexa, turn off the living room lights",
  "commandId": "cmd_1708012800_a3f",
  "writeDate": "2026-02-14T10:35:00Z",
  "tagId": "04:5A:B2:E3:C1:28:80"
}
```

### Error Handling

| Error Condition | Handling Strategy |
|----------------|-------------------|
| Invalid JSON format | Display "Tag format invalid - not written by Alexa Please" |
| Missing required fields | Display "Tag data incomplete - please rewrite" |
| Wrong appId | Display "Tag written by another app" |
| Version mismatch (future) | Attempt migration or display compatibility warning |
| Tag too small for data | Display "Command too long for this tag type" |

---

## 4. AppSettings

Represents user preferences and application configuration. Singleton entity stored separately from command sets.

### Attributes

| Attribute | Type | Required | Validation | Description |
|-----------|------|----------|------------|-------------|
| `defaultCommandSetId` | String | No | Must reference existing CommandSet if set | ID of default command set to load |
| `soundEnabled` | Boolean | Yes (default: true) | true/false | Whether to play confirmation sound |
| `lastExportPath` | String | No | Valid file path or empty | Last used export directory path |
| `lastImportPath` | String | No | Valid file path or empty | Last used import file path |
| `lastExportDate` | ISO 8601 DateTime | No | Valid timestamp | Last successful export timestamp |
| `lastImportDate` | ISO 8601 DateTime | No | Valid timestamp | Last successful import timestamp |
| `appVersion` | String | Yes | Semantic version | App version that last wrote settings |
| `nfcPermissionGranted` | Boolean | Yes (default: false) | true/false | Whether NFC permission granted |
| `modifiedDate` | ISO 8601 DateTime | Yes | Valid timestamp | When settings last changed |

### Validation Rules

1. **Path Validation**: File paths must be accessible and within app's permitted storage
2. **Set Reference**: defaultCommandSetId must resolve to existing set or be null
3. **Version Tracking**: appVersion helps detect settings format changes across updates

### Storage

- Stored in separate file: `settings.json` in app internal storage
- Loaded once on app startup
- Cached in memory during app lifecycle
- Persisted immediately on any change

### Example

```json
{
  "defaultCommandSetId": "set_default",
  "soundEnabled": true,
  "lastExportPath": "/storage/emulated/0/Download",
  "lastImportPath": "/storage/emulated/0/Download/commands_backup.json",
  "lastExportDate": "2026-02-14T11:00:00Z",
  "lastImportDate": "2026-02-13T15:30:00Z",
  "appVersion": "1.0.0",
  "nfcPermissionGranted": true,
  "modifiedDate": "2026-02-14T11:00:00Z"
}
```

---

## Relationships Summary

### Primary Relationships

1. **CommandSet → Command**: One-to-Many (aggregation)
   - CommandSet contains array of Commands
   - Commands cannot exist without parent CommandSet
   - Cascade delete: Deleting CommandSet deletes all Commands

2. **Command → NFCTagData**: One-to-Many (reference by nickname)
   - NFCTagData references Command by nickname
   - Multiple tags can reference same Command
   - No cascade: Deleting Command doesn't delete tags (tags remain with command text)

3. **AppSettings → CommandSet**: Optional Reference
   - AppSettings may reference one default CommandSet
   - No cascade: Deleting referenced set clears reference, doesn't delete settings

### Referential Integrity

- **Foreign Keys**: `commandSetId` in Command must reference valid CommandSet.setId
- **Nickname References**: When Command nickname changes, existing NFC tags retain old nickname but still work (backward compatibility via command text)
- **Orphan Prevention**: Cannot delete CommandSet if it's referenced as defaultCommandSetId

---

## Data Validation Summary

### Cross-Entity Validation

1. **Unique Nicknames per Set**: No two Commands in same CommandSet can have identical nicknames
2. **Unique Set Names**: No two CommandSets can have identical setNames
3. **Single Default Set**: At most one CommandSet has isDefault = true
4. **Valid References**: All commandSetId values must resolve to existing sets
5. **Date Consistency**: modifiedDate >= createdDate for all entities

### Business Rules

1. **Minimum Command Set**: App ships with one default CommandSet containing sample commands
2. **Command Text Format**: All alexaCommandText must start with "Alexa" (case-insensitive)
3. **Tag Size Constraint**: NDEF payload must fit in 144 bytes minimum
4. **Import Merge Strategy**: On nickname conflict during import, prompt user (merge/overwrite/skip)

---

## Performance Considerations

### Data Size Estimates

- **Single Command**: ~200 bytes JSON
- **CommandSet (50 commands)**: ~10 KB
- **CommandSet (500 commands)**: ~100 KB
- **Settings**: ~500 bytes
- **NFC Tag Payload**: ~150 bytes

### Loading Strategy

1. **Lazy Load**: Load only active CommandSet on app start
2. **Incremental Parsing**: Use streaming JSON parser for large imports
3. **Memory Limit**: Keep max 2 CommandSets in memory (active + import buffer)
4. **Pagination**: If command list exceeds 100 items, use RecyclerView pagination

### Indexing Strategy

- **In-Memory HashMap**: Map nickname → Command for O(1) lookup during NFC read
- **Set Index**: Map setId → CommandSet for quick set switching
- **No Database Indexes**: JSON file storage doesn't support indexing (acceptable for scale)

---

## Schema Versioning

### Version 1.0 (Initial Release)

Current schema as documented above.

### Future Migration Strategy

When schema changes are needed:
1. Increment version field in all entities
2. Implement migration logic in StorageService
3. Detect old version on load, apply transformations
4. Write back with new version number
5. Maintain backward compatibility for NFC tag reading (read old, write new)

### Backward Compatibility

- NFC tags written with v1.0 format must be readable by future app versions
- Command text preserved in tag ensures degraded functionality even if nickname lookup fails
- Validation errors should be specific and actionable
