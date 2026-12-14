# Resume Bullets

Only bullets for features that actually exist in the code. Only numbers we actually measured.

## Project line

_TODO: one-line project summary (finalised in Phase 6)._

## Bullets (drafts, added after each phase)

### Phase 1: Catalog

- Built catalog REST APIs (Spring Boot 4, Spring Data JPA/Hibernate, MySQL) for venues, events and shows, generating each show's full seat inventory from the venue grid in a single transaction.
- Implemented paginated event search with optional title, city and date filters using a JPQL `EXISTS` subquery, so events with multiple matching shows are neither duplicated nor miscounted across pages.
- Found and removed an N+1 query in the show listing (1 + N SQL statements → 1) using `JOIN FETCH`, verified through Hibernate SQL logs.
- Standardised API errors as RFC 9457 `ProblemDetail` responses through a global `@RestControllerAdvice`, with per-field Bean Validation messages.
- Wrote 13 automated tests: `@WebMvcTest` web-layer slices and `@DataJpaTest` repository tests against real MySQL via Testcontainers.
