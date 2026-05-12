---
description: "Use when working on any backend Java/Spring Boot code, writing tests, editing README, or diagnosing issues in this project. Covers architecture conventions, transaction rules, async dispatch, test patterns, and documentation style."
applyTo: "backend/**,README.md"
---

# EzyCollect — Project Conventions

## Architecture & Transaction Safety

- Webhook dispatch **must happen after the payment transaction commits**.  
  Use `@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)` — never call the dispatcher directly inside a `@Transactional` method.
- `WebhookDispatcher.dispatchPaymentCreated()` is `@Async` and runs in the `webhookExecutor` thread pool. It must **not** carry a `@Transactional(readOnly = true)` annotation because it also performs writes (`webhook_events`, `webhook_delivery_logs`).
- To trigger side effects after a DB write: publish a domain event via `ApplicationEventPublisher`; handle it in a dedicated listener.

## Async Exception Handling

- `AsyncConfig` implements `AsyncConfigurer` and provides `getAsyncUncaughtExceptionHandler()`.  
  All uncaught exceptions in `@Async` methods must be logged — never swallowed silently.

## Resilience

- Webhook delivery retries: max **5 attempts**, exponential backoff starting at **1 s** (1 s, 2 s, 4 s, 8 s, 16 s).
- Retry scheduling uses `TaskScheduler`; each attempt updates `WebhookDeliveryLog.status` and `nextRetryAt`.
- `lastTriggeredAt` on `Webhook` is updated only on `SUCCESS`.

## Security

- Card numbers are **never** stored or returned in plain text.
- Store: AES-256-GCM encrypted in `encrypted_card_number`.
- Return: masked format `**** **** **** 1234` via `maskedCardNumber`.

## Testing Rules

- Unit tests use **Mockito** (`@ExtendWith(MockitoExtension.class)`); no Spring context for service-layer tests.
- When `PaymentService` is refactored, the test must verify `ApplicationEventPublisher.publishEvent()` receives a `PaymentCreatedEvent` with the correct `paymentId` — not a direct `WebhookDispatcher` call.
- `WebhookDeliveryServiceTest` must verify retry scheduling via `ArgumentCaptor<WebhookDeliveryLog>` and assert `status = "FAILED"` and `nextRetryAt` is set.

## SOLID Principles (Java)

- **S — Single Responsibility**: each class has one reason to change. Controllers handle HTTP only; services handle business logic only; repositories handle persistence only. Never mix concerns (e.g., no HTTP logic in a service, no business logic in a controller).
- **O — Open/Closed**: extend behavior via new classes or event listeners — do not modify existing stable code to add features. Adding a new webhook event type means a new event class + listener, not editing `PaymentService`.
- **L — Liskov Substitution**: subtypes must be substitutable for their base types without altering correctness. Prefer interface-based injection (`ApplicationEventPublisher`, `TaskScheduler`) so implementations can be swapped in tests and production.
- **I — Interface Segregation**: depend on narrow interfaces, not fat ones. If a class only needs to publish events, inject `ApplicationEventPublisher` — not the full `ApplicationContext`.
- **D — Dependency Inversion**: high-level modules (`PaymentService`) must not depend on low-level modules (`WebhookDispatcher`). Depend on abstractions: publish an event and let the listener decide how to handle it.

> Applied check: before adding a dependency between two classes, ask whether a domain event or interface could decouple them instead.

## README / Documentation

- Keep the README **free of duplicated sections**. Each fact appears once.
- Commands are grouped into a single "Running Locally" block (MySQL → Backend → Frontend).
- Environment variables are rendered as a Markdown **table** (Variable | Default | Description).
- When a test flow can be done via the **frontend UI**, add a note at the top of that section explaining both paths (UI and curl).
- Do not create separate markdown files to document code changes; update README only.
