# Persistence Documentation

## Table of Contents

- [Overview](#overview)
- [Persistence Architecture](#persistence-architecture)
- [JSON File Format Specification](#json-file-format-specification)
- [Persistence Strategy: Implicit Saving](#persistence-strategy-implicit-saving)
- [Configuration and Settings](#configuration-and-settings)
- [File Operations](#file-operations)

## Overview

The PayBack application uses **JSON-based file persistence** with the Jackson library to store and retrieve application data.

## Persistence Architecture

### Implementation Details

**File Handler**: `persistence/src/main/java/persistence/FileHandler.java`

- **Library Used**: Jackson (com.fasterxml.jackson)
- **File Format**: JSON
- **Storage Location**: Persistence module directory (`./persistence/data/`)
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
        "id": "550e8400-e29b-41d4-a716-446655440101",
        "name": "Host"
      },
      {
        "id": "550e8400-e29b-41d4-a716-446655440102",
        "name": "Guest 1"
      }
    ],
    "expenses": [
      {
        "id": "550e8400-e29b-41d4-a716-446655440110",
        "name": "Wine",
        "amount": 45.00,
        "paidBy": {
          "id": "550e8400-e29b-41d4-a716-446655440101",
          "name": "Host"
        },
        "participants": [
          {
            "id": "550e8400-e29b-41d4-a716-446655440101",
            "name": "Host"
          },
          {
            "id": "550e8400-e29b-41d4-a716-446655440102",
            "name": "Guest 1"
          }
        ]
      }
    ],
    "transactions": [],
    "isActive": true
  }
]
```

## Persistence Strategy: Implicit Saving

### Design Decision

The PayBack application uses **implicit saving** (automatic persistence) where data is saved immediately after each user action without requiring explicit save commands.

### Implementation Approach

#### Chosen Strategy: Implicit/Automatic Persistence

- **User-Friendly**: No need to remember to save data manually
- **Data Safety**: Immediate persistence prevents data loss from crashes
- **Seamless Experience**: Users focus on tasks, not file management
- **Mobile-App Pattern**: Familiar behavior from modern applications
- **Crash Recovery**: Application state is always up-to-date

#### How It Works

The controllers automatically trigger persistence operations:

- **Creating a Pool**: `FileHandler.savePool(pool)` called immediately
- **Adding Participants**: `FileHandler.updatePool(currentPool)` called after adding user
- **Adding Expenses**: `FileHandler.updatePool(currentPool)` called after adding expense
- **Loading Data**: `FileHandler.loadPools()` called when viewing active pools

### Implementation Benefits

1. **Zero Data Loss**: Every change is immediately persisted to disk
2. **No User Training**: No save/load concepts for users to learn
3. **Consistent State**: File always reflects current application state
4. **Error Handling**: Each operation can handle persistence failures gracefully
5. **Cross-Session Continuity**: Data persists automatically between application runs

## Configuration and Settings

### Application Settings

Currently, the application uses default settings embedded in the code. Future configuration capabilities will include:

**Planned Settings Location**: `data/settings.json`
**Format**: JSON
**Schema**: To be defined in future releases

**Potential Configuration Options:**

- Default currency settings
- Automatic backup frequency
- UI theme preferences
- Data export formats

### Data Validation Rules

The application enforces the following data constraints:

**Pool Validation:**

- Pool IDs: Must be unique UUIDs (automatically generated)
- Pool names: Cannot be null or blank
- Active status: Boolean field (true/false)

**User Validation:**

- User IDs: Must be unique UUIDs (automatically generated)  
- User names: Cannot be null or blank, support for international characters
- No duplicate names within the same pool (enforced by UI)

**Expense Validation:**

- Expense IDs: Must be unique UUIDs (automatically generated)
- Expense names: Cannot be null or blank
- Amounts: Must be non-negative decimal values (>= 0.0)
- Paid by: Must reference existing user in the pool
- Participants: Must be non-empty subset of pool users

**File System Validation:**

- Directory creation: Automatic with proper permissions
- File encoding: UTF-8 for international character support
- JSON structure: Validated during load operations
- Backup handling: Corrupted files handled gracefully

## File Operations

### Available Operations

The `FileHandler` class provides three main static methods for data persistence:

#### 1. Save Pool
```java
public static void savePool(Pool pool) throws IOException
```
- **Purpose**: Adds a new pool to the existing list of pools
- **Behavior**: Loads existing pools, adds the new pool, writes all pools back to file
- **File Creation**: Automatically creates data directory if it doesn't exist

#### 2. Load Pools
```java
public static List<Pool> loadPools() throws IOException  
```
- **Purpose**: Retrieves all pools from the JSON file
- **Return**: List of Pool objects (empty list if file doesn't exist)
- **Error Handling**: Returns empty list if file is missing or empty

#### 3. Update Pool
```java
public static void updatePool(Pool updatedPool) throws IOException
```
- **Purpose**: Updates an existing pool based on pool ID
- **Behavior**: Finds pool by ID and replaces it with updated version
- **Fallback**: If pool ID is not found, adds it as a new pool
- **File Creation**: Automatically creates data directory if it doesn't exist

### Automatic Persistence Triggers

The application automatically saves data in these scenarios:

#### 1. Pool Creation (NewPoolController)
```java
// After creating a pool object
FileHandler.savePool(pool);
// User is immediately redirected to main view
```

#### 2. Adding Participants (PoolDetailsController)  
```java
// After adding user to pool
currentPool.addUser(newUser);
FileHandler.updatePool(currentPool);
// UI immediately updates to show new participant
```

#### 3. Adding Expenses (PoolDetailsController)
```java
// After creating expense object
currentPool.addExpense(expense);
FileHandler.updatePool(currentPool);  
// UI immediately updates to show new expense
```

#### 4. Loading Data (ActivePoolsController)
```java
// When viewing active pools
List<Pool> allPools = FileHandler.loadPools();
// Displays current state from file
```





