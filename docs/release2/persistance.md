# Persistence Documentation

## Overview

The PayBack application uses **JSON-based file persistence** with the Jackson library to store and retrieve application data.

## Persistence Architecture

### Implementation Details

**File Handler**: `core/src/main/java/core/FileHandler.java`
- **Library Used**: Jackson (com.fasterxml.jackson)
- **File Format**: JSON
- **Storage Location**: Project directory (`./data/`)
- **File Name**: `Active_pools.json`

## JSON File Format Specification

### Complete Schema Example

```json
[
  {
    "id": "550e8400-e29b-41d4-a716-446655440100",
    "name": "Dinner Party",
    "users": [
      {
        "name": "Host",
        "id": "550e8400-e29b-41d4-a716-446655440101"
      },
      {
        "name": "Guest 1",
        "id": "550e8400-e29b-41d4-a716-446655440102"
      }
    ],
    "expenses": [
      {
        "id": "550e8400-e29b-41d4-a716-446655440110",
        "name": "Wine",
        "amount": 45.00,
        "paidBy": {
          "name": "Host",
          "id": "550e8400-e29b-41d4-a716-446655440101"
        },
        "participants": [
          {
            "name": "Host",
            "id": "550e8400-e29b-41d4-a716-446655440101"
          },
          {
            "name": "Guest 1",
            "id": "550e8400-e29b-41d4-a716-446655440102"
          }
        ]
      }
    ],
    "isActive": true
  }
]
```
## Persistence Strategy: Implicit Saving

### Design Decision

The PayBack application uses **implicit saving** (app-style persistence) rather than explicit file operations (document-style persistence).

### Rationale

**Chosen Approach: Implicit Saving**
- **Better User Experience**: No need to manually save/load files
- **Data Safety**: Automatic persistence prevents data loss
- **Mobile-First Mentality**: Familiar pattern from mobile apps
- **Simplified Workflow**: Users focus on tasks, not file management
- **Error Reduction**: No risk of forgetting to save work

**Alternative: Document Metaphor (Not Chosen)**
- **Additional Complexity**: Users must remember to save
- **Data Loss Risk**: Unsaved work can be lost
- **File Management Burden**: Users must organize files themselves
- **Legacy Pattern**: Less intuitive for modern users

### Implementation Benefits

1. **Automatic Persistence**: Data is saved immediately when modified
2. **Single Source of Truth**: One central data file prevents conflicts
3. **Crash Recovery**: Application state is always current
4. **User-Friendly**: No learning curve for file operations
5. **Cross-Session Continuity**: Data persists between application runs

## File Operations

### Save Operations
```java
// Automatic saving after each modification
fileHandler.savePools(allPools);
```

**Triggers for Automatic Saving:**
- Creating a new pool
- Adding users to a pool
- Adding new expenses

### Load Operations
```java
// Application startup
List<Pool> pools = fileHandler.loadPools();
```

**Load Scenarios:**
- Application startup
- Data validation and recovery
- Backup/restore operations





