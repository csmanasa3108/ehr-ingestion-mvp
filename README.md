# EHR Ingestion MVP

End-to-end MVP demonstrating:
SQS → Spring Boot → Postgres → React UI

## Architecture
- AWS SQS (LocalStack for dev)
- Spring Boot (Java)
- PostgreSQL (Docker)
- React (Vite)

## Local Setup

### Prerequisites
- Docker
- Java 17+
- Node 18+
- AWS CLI (for LocalStack)

### Start infrastructure
```bash
docker compose up -d

### Start backend
cd backend
mvn spring-boot:run

### Start frontend
cd frontend
npm install
npm run dev

### Send test message
aws --endpoint-url=http://localhost:4566 sqs create-queue --queue-name ehr-fhir-ingest
QUEUE_URL=$(aws --endpoint-url=http://localhost:4566 sqs get-queue-url --queue-name ehr-fhir-ingest --query
QueueUrl --output text)

aws --endpoint-url=http://localhost:4566 sqs send-message \
  --queue-url "$QUEUE_URL" \
  --message-body '{
    "messageId":"m-001",
    "patient":{"id":"p-123","fullName":"Alex Johnson"},
    "observations":[
      {"code":"heart-rate","value":"78","effectiveTime":"2026-01-26T10:00:00Z"},
      {"code":"bp","value":"120/80","effectiveTime":"2026-01-26T10:05:00Z"}
    ]
  }'

