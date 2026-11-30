# 1. Start with a modular monolith

Date: 2026-11-30

## Status

Accepted

## Context

This project is a billing and receivables platform for a fictional utility company. It covers accounts, billing, payments, a ledger, interest and penalties, installment plans, and disputes.

Some operations must be atomic. A payment and its ledger entry, for example, must either both be saved or both be rejected.

The boundaries between some of these areas are not certain yet. For example, it is not clear whether penalties belong with billing or with interest.

One developer builds and operates the system.

## Decision

We will build one Spring Boot application, deployed as one unit, with one PostgreSQL database.

The application will be divided into modules, one for each business area. A module uses another one only through its public API, and does not read or write the other module's tables.

Spring Modulith tests will verify the module dependencies in every build, so that a forbidden dependency fails CI. They do not check SQL, so table ownership will be kept by convention and review.

## Alternatives considered

**Microservices from the start.** Services can be deployed and scaled independently, which suits several teams. We rejected this for now because a payment and its ledger entry would be in different databases, boundaries would be expensive to move, and one developer would have to operate many pipelines, deployments and databases.

**A monolith without module boundaries.** It is the fastest way to start. We rejected it because dependencies between all parts tend to grow over time, which makes the code hard to change and a later extraction expensive.

## Consequences

Good:

- Changes that must be atomic can share one database transaction.
- Moving a boundary is mostly a refactoring, checked by the compiler and the tests.
- There is one build, one deployment and one application to monitor.

Bad:

- Every change redeploys the whole application.
- Modules cannot be scaled separately, and a fault in one, such as a memory leak, can affect all of them.
- Table ownership depends on discipline, because the database does not enforce it.

A module may be extracted into its own service when there is a concrete reason, such as a different load, a different release pace, or a need to isolate failures. Payment intake and notifications are the likely first candidates. An extraction will be recorded in a new ADR.
