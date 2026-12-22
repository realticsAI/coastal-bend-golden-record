# Coastal Bend ACO — Golden Record Service

Idempotent ingest-and-merge service for Coastal Bend Accountable Care Network member exports from Veridian Health Data.

## Quick Start

### Prerequisites
- Java 8+ (builds with source/target 1.8)
- Maven 3.6+

### Run locally
```bash
mvn clean package -DskipTests
java -jar target/golden-record-service-1.0.0.jar
```

### Run with Docker
```bash
docker build -t golden-record-service .
docker run -p 8080:8080 golden-record-service
```

## API Endpoints

### Ingest
```
POST /api/v1/ingest/{tenantId}
Body: raw JSON page from Veridian export
```
Re-posting the same page (same content hash) is a no-op.

### Member Lookup
```
GET /api/v1/tenants/{tenantId}/members/{memberId}
```

### Search
```
GET /api/v1/tenants/{tenantId}/members/search?q=smith
```

### Prioritised Worklist
```
GET /api/v1/tenants/{tenantId}/members/worklist?measure=GSD
GET /api/v1/tenants/{tenantId}/members/worklist?measure=GSD&careManager=Brooks T.
```
Returns active members with an open gap for the given measure, a valid phone, and not opted out. Sorted by risk tier (highest first), then least recently contacted.

### Admin Status
```
GET /api/v1/admin/{tenantId}/status
```

### Health
```
GET /actuator/health
```

## Ingest Data Files
Place Veridian export JSON files in `data/`. Then POST each:
```bash
for f in data/members_page_*.json; do
  curl -s -X POST http://localhost:8080/api/v1/ingest/coastal-bend \
    -H "Content-Type: application/json" -d @"$f"
done
```

## Architecture Decisions

- **Store:** H2 (embedded SQL) — ACID upserts, zero ops for this scale. Swap to Postgres for production.
- **Idempotency:** SHA-256 hash of page content stored in ingest_log. Identical re-posts are skipped. Field-level merge uses source event timestamp — older records never overwrite newer golden record fields.
- **Tenant isolation:** Every table has a tenant_id column; all queries are tenant-scoped.
- **Opt-out normalization:** Raw values (TRUE/1/Y/yes/0/N/no/"") normalized to boolean on ingest.
- **Data quality flags:** Records missing phone or with deceased status are flagged but still stored.
- **Priority:** Worklist sorts by risk_tier DESC (sickest first), then last_contact_at ASC NULLS FIRST (never-contacted first).

## Data Issues Found
- `outreach_opt_out` uses inconsistent values (TRUE, 1, Y, yes, 0, N, no, empty) — normalized to boolean
- 1 record has empty phone — flagged
- 3 deceased members — flagged, excluded from worklist
- Some sex values appear inconsistent with first names (synthetic data artifact)

## What Was Cut
- Claims ingest (deferred per stakeholder)
- Dead-letter queue (flagged records serve this role for now)
- /metrics endpoint (stretch)
- Audit trail of merge decisions (stretch)
