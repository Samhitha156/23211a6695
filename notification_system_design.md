# Stage 1

## Core Actions

1. Create Notification
2. Fetch Notifications
3. Fetch Unread Notifications
4. Mark Notification as Read
5. Delete Notification
6. Notify All Students
7. Real-Time Notifications

## API Endpoints

### Create Notification

POST /api/v1/notifications

Request

```json
{
  "studentId":1042,
  "type":"Placement",
  "title":"Amazon Hiring",
  "message":"Amazon is hiring"
}
```

Response

```json
{
  "notificationId":"12345",
  "status":"created"
}
```

### Get Notifications

GET /api/v1/notifications?studentId=1042

### Mark Read

PATCH /api/v1/notifications/{id}/read

### Delete Notification

DELETE /api/v1/notifications/{id}

# Stage 2

## Database Choice

PostgreSQL

### Why PostgreSQL

- ACID compliance
- Reliable
- Index support
- Scalable

## Student Table

```sql
CREATE TABLE students(
id BIGINT PRIMARY KEY,
name VARCHAR(100),
email VARCHAR(100)
);
```

## Notifications Table

```sql
CREATE TABLE notifications(
id BIGSERIAL PRIMARY KEY,
student_id BIGINT,
title VARCHAR(255),
message TEXT,
notification_type VARCHAR(20),
is_read BOOLEAN DEFAULT FALSE,
created_at TIMESTAMP DEFAULT NOW()
);
```

## Scaling Problems

- Slow Reads
- Slow Writes
- Large Storage

## Solutions

- Indexing
- Table Partitioning
- Redis Cache
- Read Replicas

# Stage 3

Given Query

```sql
SELECT *
FROM notifications
WHERE studentID=1042
AND isRead=false
ORDER BY createdAt ASC;
```

## Problem

Without indexes the database performs a full table scan.

Time Complexity:

O(N)

## Better Index

```sql
CREATE INDEX idx_student_read_created
ON notifications(student_id,is_read,created_at);
```

Complexity becomes approximately:

O(log N)

## Placement Notifications

```sql
SELECT DISTINCT student_id
FROM notifications
WHERE notification_type='Placement'
AND created_at >= NOW() - INTERVAL '7 days';
```

# Stage 4

## Problem

Notifications are fetched every page load.

This increases DB load.

## Solution

### Redis Cache

Client → Redis → DB

### Pagination

GET /notifications?page=1&limit=20

### Read Replicas

Master DB

Replica 1

Replica 2

### WebSockets

Push notifications instead of polling.

# Stage 5

## Problems

- Sequential processing
- No retry mechanism
- Failure handling missing

## Improved Architecture

HR
↓
Notification API
↓
RabbitMQ / Kafka
↓
Workers

Workers:

- Send Email
- Save Status
- Push Notification

Benefits:

- Parallel Processing
- Retry Support
- High Availability

