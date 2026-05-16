# Attachment Processing Service

Secure image upload and processing pipeline built with Spring Boot, Spring Modulith, WebFlux, and Temporal IO.

---

# Overview

This project provides an attachment processing module for a chat platform.

The system accepts uploaded images and processes them through a workflow pipeline:

```text
Upload
  ↓
Virus Scan
  ↓
Image Processing
  ↓
Encryption
  ↓
Storage
````

The workflow is orchestrated using Temporal IO and runs entirely locally during development.

---

# Features

* Reactive image upload API
* Virus scanning using ClamAV
* Thumbnail generation
* Image optimization and resizing
* AES-256 encryption
* Object storage using MinIO
* Metadata persistence using PostgreSQL
* Workflow orchestration using Temporal IO
* Retryable and recoverable processing pipeline
* Spring Modulith architecture

---

# Tech Stack

| Area             | Technology            |
| ---------------- | --------------------- |
| Language         | Java 21               |
| Framework        | Spring Boot           |
| Reactive API     | Spring WebFlux        |
| Modulith         | Spring Modulith       |
| Workflow Engine  | Temporal IO           |
| Database         | PostgreSQL            |
| Object Storage   | MinIO                 |
| Virus Scanner    | ClamAV                |
| Image Processing | Thumbnailator         |
| Encryption       | Java Cryptography API |
| Build Tool       | Gradle                |
| Containers       | Docker Compose        |

---

# Architecture

## High-Level Flow

```text
Client
  ↓
WebFlux API
  ↓
Attachment Module
  ↓
Temporal Workflow
  ↓
Activities Pipeline
  ├── Upload
  ├── Scan
  ├── Processing
  ├── Encryption
  └── Storage
  ↓
PostgreSQL + MinIO
```

---

# Project Structure

```text
src/main/java/com/example/chat

└── attachments
    │
    ├── api
    │   └── AttachmentController
    │
    ├── application
    │   └── AttachmentService
    │
    ├── temporal
    │   ├── workflow
    │   ├── activities
    │   └── workers
    │
    ├── upload
    │   └── FileUploadService
    │
    ├── scan
    │   └── VirusScanService
    │
    ├── processing
    │   └── ImageProcessingService
    │
    ├── encryption
    │   └── FileEncryptionService
    │
    ├── storage
    │   └── StorageService
    │
    ├── persistence
    │   ├── AttachmentEntity
    │   └── AttachmentRepository
    │
    └── domain
        └── AttachmentStatus
```

---

# Workflow Pipeline

The processing flow is orchestrated using Temporal.

```text
UploadActivity
    ↓
ScanActivity
    ↓
ProcessingActivity
    ↓
EncryptionActivity
    ↓
StorageActivity
```

---

# Local Development Stack

The project runs fully locally using Docker Compose.

## Services

| Service       | Port |
| ------------- | ---- |
| Spring Boot   | 8080 |
| Temporal      | 7233 |
| Temporal UI   | 8088 |
| PostgreSQL    | 5432 |
| MinIO API     | 9000 |
| MinIO Console | 9001 |
| ClamAV        | 3310 |

---

# Getting Started

## Requirements

Install:

* Java 21
* Docker
* Docker Compose
* Gradle

---

# Start Infrastructure

```bash
docker compose up -d
```

---

# Start Application

```bash
./gradlew bootRun
```

---

# Temporal UI

Open:

```text
http://localhost:8088
```

---

# MinIO Console

Open:

```text
http://localhost:9001
```

Default credentials:

```text
username: admin
password: password
```

---

# API Endpoints

# Upload Attachment

## Request

```http
POST /api/v1/attachments
Content-Type: multipart/form-data
```

## Form Data

| Field | Type           |
| ----- | -------------- |
| file  | Multipart File |

---

## Response

```json
{
  "attachmentId": "uuid",
  "status": "PENDING"
}
```

---

# Get Attachment Status

## Request

```http
GET /api/v1/attachments/{id}
```

## Response

```json
{
  "id": "uuid",
  "status": "PROCESSING",
  "createdAt": "2026-05-16T12:00:00"
}
```

---

# Download Attachment

## Request

```http
GET /api/v1/attachments/{id}/download
```

---

# Processing Stages

| Stage      | Description                |
| ---------- | -------------------------- |
| UPLOADING  | Temporary file creation    |
| SCANNING   | Virus scanning             |
| PROCESSING | Thumbnail and optimization |
| ENCRYPTING | AES encryption             |
| STORING    | Upload to MinIO            |
| READY      | Completed                  |
| FAILED     | Processing failed          |

---

# Storage Layout

## Temporary Uploads

```text
/tmp/chat-service/uploads
```

---

## Working Files

```text
/tmp/chat-service/working
```

---

## MinIO Buckets

```text
attachments-original
attachments-processed
attachments-thumbnail
```

---

# Image Processing

Generated assets:

* original image
* optimized image
* thumbnail image

Supported formats:

* JPG
* PNG
* WEBP

---

# Security

## Virus Scanning

All uploaded files are scanned using ClamAV before processing.

Files containing malware are:

* rejected
* deleted
* marked FAILED

---

## Encryption

Processed files are encrypted using AES-256 before storage.

---

# Design Decisions

## Why Temporal?

Temporal provides:

* workflow durability
* retries
* recovery after crashes
* async orchestration
* workflow visibility

---

## Why Spring Modulith?

Spring Modulith provides:

* clear module boundaries
* modular monolith architecture
* easier future microservice extraction

---

## Why MinIO?

MinIO provides:

* local S3-compatible object storage
* simple migration path to AWS S3 later

---

# Important Notes

## Temporal Payloads

Never pass binary files directly into workflows.

Workflows only pass:

* file paths
* object keys
* metadata

---

## Reactive Boundaries

WebFlux is used only at API boundaries.

Temporal activities remain synchronous/blocking by design.

---

# Future Improvements

Planned future additions:

* video transcoding
* OCR extraction
* AI moderation
* resumable uploads
* chunk uploads
* CDN integration
* S3 deployment
* distributed workers
* KMS integration

---

# MVP Scope

Current MVP includes:

* image upload
* virus scanning
* image optimization
* thumbnail generation
* MinIO storage
* PostgreSQL metadata persistence
* Temporal orchestration

---

```
```
