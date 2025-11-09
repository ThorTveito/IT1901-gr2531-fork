# Payback REST API Documentation

This document describes all REST endpoints supported by the Payback backend server. Each section includes the request type, URL, request/response format, and example JSON data.

Base URL
http://localhost:8080/api/pools

## 1. Get all pools

Method: GET /api/pools

Description:
Retrieves all existing pools (both active and inactive).

Response (200 OK):
```json
[
  {
    "id": "a1b2c3",
    "name": "Trip to Bergen",
    "users": [
      {"id": "u1", "name": "Jens"},
      {"id": "u2", "name": "Martin"}
    ],
    "expenses": [
      {"id": "e1", "name": "Hotel", "amount": 1200.0, "paidBy": {"id": "u1", "name": "Jens"}}
    ],
    "transactions": [],
    "active": true
  }
]
```

## 2. Create a new pool

Method: POST /api/pools
Content-Type: application/json

Request body:
```json
{
  "name": "Trip to Bergen",
  "participants": ["Jens", "Martin", "Kari"]
}
```

Response (201 Created):
```json
{
  "id": "a1b2c3",
  "name": "Trip to Bergen",
  "users": [
    {"id": "u1", "name": "Jens"},
    {"id": "u2", "name": "Martin"},
    {"id": "u3", "name": "Kari"}
  ],
  "expenses": [],
  "transactions": [],
  "active": true
}
```

## 3. Get a pool by ID

Method: GET /api/pools/{id}

Example:
GET /api/pools/a1b2c3

Response (200 OK):
```json
{
  "id": "a1b2c3",
  "name": "Trip to Bergen",
  "users": [{"id": "u1", "name": "Jens"}],
  "expenses": [],
  "transactions": [],
  "active": true
}
```

Error (404 Not Found):

```json
{"error": "Pool not found"}
```

## 4. Update a pool

Method: PUT /api/pools/{id}
Content-Type: application/json

Request body:
```json
{
  "id": "a1b2c3",
  "name": "Trip to Bergen",
  "users": [{"id": "u1", "name": "Jens"}],
  "expenses": [],
  "transactions": [],
  "active": true
}
```

Response (200 OK):
```json
{
  "id": "a1b2c3",
  "name": "Trip to Bergen",
  "users": [{"id": "u1", "name": "Jens"}],
  "expenses": [],
  "transactions": [],
  "active": true
}
```

## 5. Settle a pool

Method: POST /api/pools/{id}/settle

Description:
Calculates settlement transactions and marks the pool as inactive.

Response (200 OK):
```json
[
  {
    "sender": {"id": "u2", "name": "Martin"},
    "receiver": {"id": "u1", "name": "Jens"},
    "amount": 600.0
  }
]
```

Error Format

All errors follow this format:
```json
{
  "timestamp": "2025-11-05T19:36:48.660+00:00",
  "status": 500,
  "error": "Internal Server Error",
  "path": "/api/pools"
}
```

Summary:

GET /api/pools → list all pools

POST /api/pools → create new pool

GET /api/pools/{id} → get specific pool

PUT /api/pools/{id} → update existing pool

POST /api/pools/{id}/settle → settle and close a pool