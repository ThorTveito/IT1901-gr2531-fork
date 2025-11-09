# Persistence Documentation

## Overview

The PayBack application uses **JSON-based file persistence** with the Jackson library. In Release 3, persistence is managed through a centralized server that provides a REST API for both the React web client and JavaFX desktop client.

## Persistence Architecture

### Three-Tier Architecture

**Client → REST API → Service → Repository → FileHandler → JSON File**

1. **Clients**: React web app and JavaFX desktop app communicate via HTTP
2. **Server**: Spring Boot REST API (`localhost:8080`) handles requests
3. **Persistence**: FileHandler reads/writes JSON using Jackson

### Key Changes from Release 2

- **Release 2**: UI controllers directly accessed FileHandler
- **Release 3**: Centralized server with REST API enables multi-client support

**Benefits**: Data consistency, concurrent access, clear layer separation

### Implementation

- **Storage**: `server/data/Active_pools.json`
- **FileHandler**: `persistence/src/main/java/persistence/FileHandler.java`
- **Repository**: `server/src/main/java/server/persistence/PoolRepository.java`
- **API Docs**: See [rest-api.md](rest-api.md)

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

## Persistence Strategy

**Implicit/Automatic Saving**: All changes are saved immediately without explicit user action.

**Flow**: User action → HTTP request → Server validates → FileHandler saves → Response to client

**Benefits**: Zero data loss, no manual saves, consistent state across sessions and clients

## Data Validation

**Pool**: UUID id, non-blank name, boolean active status  
**User**: UUID id, non-blank name, no duplicates per pool  
**Expense**: UUID id, non-blank name, non-negative amount, valid participants  
**File System**: UTF-8 encoding, auto-creates directories, handles empty/corrupted files

## File Operations

### FileHandler Methods

```java
public static void savePool(Pool pool) throws IOException
public static List<Pool> loadPools() throws IOException
public static void updatePool(Pool updatedPool) throws IOException
```

- **savePool()**: Creates or updates a pool by ID
- **loadPools()**: Returns all pools (empty list if file doesn't exist)
- **updatePool()**: Updates existing pool, adds if not found

### Access Pattern

Clients don't call FileHandler directly. Instead:

1. Client sends HTTP request to REST API (`/api/pools`)
2. `PoolService` handles business logic
3. `PoolRepository` wraps FileHandler calls
4. FileHandler reads/writes JSON file
5. Response sent back to client

See [rest-api.md](rest-api.md) for endpoint documentation.





