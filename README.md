# Billing Platform

[![CI](https://github.com/ermalmehaj/billing-platform/actions/workflows/ci.yml/badge.svg)](https://github.com/ermalmehaj/billing-platform/actions/workflows/ci.yml)

A billing and receivables platform for a fictional utility company, built step by step with the current Java stack. All data is synthetic. The domain model draws on years of building billing and receivables systems for public-sector clients.

## What works today

- **Receivables ledger:** post bills and payments to an account and read its balance.
- **Reversal instead of deletion:** a wrong entry is cancelled by posting its opposite (storno), and an entry can't be reversed twice.
- **PostgreSQL storage,** with the schema managed by Flyway migrations.
- **REST API** with request validation and standard error responses (RFC 9457 problem details).
- **HTTP Basic authentication** with Spring Security (one configured user for now).

Planned next: payment allocation, interest and penalties, installment plans, messaging with Kafka, and deployment to AWS. Design decisions are recorded in [docs/adr](docs/adr).

## Stack

Java 25, Spring Boot 4.2, Spring Security, Spring Data JPA (Hibernate), PostgreSQL 18, Flyway, JUnit 5, AssertJ, Testcontainers, Maven (through the wrapper), GitHub Actions.

## API

| Method | Path | Does |
|---|---|---|
| `GET` | `/accounts/{accountId}/balance` | current balance of an account |
| `POST` | `/accounts/{accountId}/entries` | post a bill or a payment |
| `POST` | `/accounts/{accountId}/entries/{entryId}/reversal` | reverse an entry |

Every request needs the API user (`billing`); curl asks for the password:

```bash
curl -i -u billing localhost:8080/accounts/11111111-1111-1111-1111-111111111111/entries \
  -H "Content-Type: application/json" \
  -d '{"valueDate":"2026-12-01","amount":{"amount":100.00,"currency":"EUR"},"type":"BILL"}'
```

## Run it

You need Docker. Start PostgreSQL:

```bash
docker run -d --name billing-db \
  -e POSTGRES_DB=billing -e POSTGRES_PASSWORD='replace-me' \
  -v billing-pgdata:/var/lib/postgresql \
  -p 127.0.0.1:5432:5432 postgres:18
```

Put the same password in `secrets.local.properties` next to `pom.xml` (it's ignored by Git), together with a password for the API user:

```properties
spring.datasource.password=replace-me
spring.security.user.password=replace-me-too
```

Then start the app:

```bash
./mvnw spring-boot:run
```

## Test it

```bash
./mvnw verify
```

Docker must be running: the tests start their own PostgreSQL with Testcontainers.
