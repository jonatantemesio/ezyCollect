# EzyCollect Payment Processing Application

Full-stack payment processing application built with Java 21 / Spring Boot (backend), React + TypeScript / Vite (frontend), MySQL via Docker, and AES-256-GCM card encryption.

---

## Architecture

```
Client → PaymentController → PaymentService → PaymentRepository (MySQL)
                                           ↓ (after commit)
                                    PaymentEventListener
                                           ↓ (@Async)
                                    WebhookDispatcher → WebhookDeliveryService → HTTP POST
                                                                               ↓ (on failure)
                                                                         retry w/ exponential backoff
```

**Database tables:** `payments` · `webhooks` · `webhook_events` · `webhook_delivery_logs`  
Managed by Flyway migrations in `backend/src/main/resources/db/migration`.

---

## API Endpoints

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/api/v1/payments` | Create payment |
| `GET` | `/api/v1/payments/{id}` | Get payment |
| `POST` | `/api/v1/webhooks` | Register webhook |
| `GET` | `/api/v1/webhooks` | List webhooks |
| `PUT` | `/api/v1/webhooks/{id}/toggle` | Enable / disable webhook |
| `GET` | `/api/v1/webhooks/{id}/deliveries` | Delivery logs |
| `GET` | `/health` | Health check |

Swagger UI: `http://localhost:8080/swagger-ui.html` · OpenAPI spec: `payment-api-openapi.yaml`

---

## Security

- Card numbers are AES-256-GCM encrypted at rest (`encrypted_card_number`).
- Responses always return only the masked number: `**** **** **** 1234`.

---

## Webhook Retry Policy

- Dispatch happens **after the payment transaction commits** (`@TransactionalEventListener(AFTER_COMMIT)`).
- Delivery is **asynchronous** (dedicated thread pool).
- On failure: up to **5 retries** with exponential backoff — 1 s, 2 s, 4 s, 8 s, 16 s.

---

## Running Locally

**Prerequisites:** Docker, Java 21 + Maven, Node.js 18+

```bash
# Terminal 1 — MySQL
docker compose up -d mysql

# Terminal 2 — Backend
cd backend
mvn clean spring-boot:run

# Terminal 3 — Frontend
cd frontend
npm install && npm run dev
```

| Service | URL |
|---------|-----|
| Backend | http://localhost:8080 |
| Swagger | http://localhost:8080/swagger-ui.html |
| Frontend | http://localhost:5173 |

Docker commands: `docker compose logs -f mysql` · `docker compose down`

---

## Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_URL` | `jdbc:mysql://localhost:3306/ezycollect` | JDBC URL |
| `DB_USERNAME` | `ezycollect` | DB user |
| `DB_PASSWORD` | `ezycollect` | DB password |
| `ENCRYPTION_KEY` | *(required, 32 chars)* | AES key |
| `WEBHOOK_MAX_RETRIES` | `5` | Max delivery retries |
| `WEBHOOK_INITIAL_BACKOFF_MILLIS` | `1000` | First retry delay (ms) |
| `SERVER_PORT` | `8080` | Backend port |
| `VITE_API_BASE_URL` | `http://localhost:8080` | Frontend API base |

---

## End-to-End Webhook Test

> **You can run this flow via the frontend UI or via curl — both cover the same steps.**
>
> - **Frontend:** open `http://localhost:5173`, use the **Webhook Dashboard** page to register a webhook and the **Payment Form** page to create a payment. Delivery results are visible in the dashboard.
> - **curl:** follow the steps below.

### 1 — Get a test receiver

Open **[webhook.site](https://webhook.site)** and copy your unique URL (e.g. `https://webhook.site/abc-123`).

### 2 — Register the webhook

```bash
curl -X POST http://localhost:8080/api/v1/webhooks \
  -H "Content-Type: application/json" \
  -d '{"url":"https://webhook.site/abc-123"}'
```

Response `201` — note the `id`.

### 3 — Create a payment

```bash
curl -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "João",
    "lastName": "Silva",
    "zipCode": "01310-100",
    "cardNumber": "4111111111111111"
  }'
```

### 4 — Verify delivery

**webhook.site** should receive a POST with:
```json
{
  "paymentId": 1,
  "firstName": "João",
  "lastName": "Silva",
  "zipCode": "01310-100",
  "maskedCardNumber": "**** **** **** 1111",
  "createdAt": "..."
}
```

Backend log: `Dispatched payment 1 to 1 active webhooks`

### 5 — Check the delivery log

```bash
curl http://localhost:8080/api/v1/webhooks/1/deliveries
```

Expected: `"status": "SUCCESS"`.

### 6 — Test resilience (optional)

```bash
# Register an unreachable webhook
curl -X POST http://localhost:8080/api/v1/webhooks \
  -H "Content-Type: application/json" \
  -d '{"url":"http://localhost:9999/nada"}'

# Create a payment
curl -X POST http://localhost:8080/api/v1/payments \
  -H "Content-Type: application/json" \
  -d '{"firstName":"Test","lastName":"Retry","zipCode":"00000-000","cardNumber":"4111111111111111"}'

# Check retries
curl http://localhost:8080/api/v1/webhooks/2/deliveries
```

Expected: `"status": "FAILED"` with `nextRetryAt` populated. Retries up to 5×.

---

## Postman

Import `postman-collection.json` from the project root.

---

## Project Structure

```
ezyCollect/
├── backend/src/main/java/com/ezycollect/
│   ├── config/       # Async, beans, OpenAPI
│   ├── controller/   # REST controllers
│   ├── dto/          # Request / response DTOs
│   ├── entity/       # JPA entities
│   ├── exception/    # Error handling
│   ├── repository/   # Spring Data repositories
│   ├── security/     # AES encryption
│   ├── service/      # Business logic
│   └── webhook/      # Dispatcher, delivery, event listener
├── frontend/src/
│   ├── api/
│   ├── components/
│   ├── pages/
│   └── types/
├── docker-compose.yml
├── payment-api-openapi.yaml
└── postman-collection.json
```

