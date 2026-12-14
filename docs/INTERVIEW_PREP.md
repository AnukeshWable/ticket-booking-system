# Interview Prep

Questions asked while building this project, with model answers to say out loud.
Grouped by topic. Revise before interviews.

## Project overview & architecture

## Spring Boot & REST API design (Phase 1)

### Q: Why do your controllers return DTOs and never JPA entities? What breaks if `AdminCatalogController` returned the `Show` entity?

**Key points:** lazy loading breaks serialization · API contract tied to DB schema · over-exposure · mass assignment on input · different validation per use case.

**Model answer (say it out loud):**
> "Entities are my persistence model, DTOs are my API contract, and I keep them separate for concrete reasons. First, lazy loading. In my project `Show` has `LAZY` `@ManyToOne` links to `Event` and `Venue`, and I set `open-in-view` to false. If the controller returned the entity, Jackson would touch those proxies after the transaction closed and I'd get a `LazyInitializationException`, or a serialization error on the Hibernate proxy. With open-in-view on, it would 'work', but it would fire hidden queries during JSON rendering, which is classic N+1. Second, coupling. If I rename a column or add a relation, the JSON changes and clients break. With `ShowResponse` I control the contract, and I flatten what the UI needs, like venue name and total seats. Third, security. On output I'd leak internal fields like the `@Version` number. On input, binding straight to an entity allows mass assignment: a client could send `status: BOOKED` for a `ShowSeat`. My request DTOs only accept the fields I allow, and I put validation like `@Future` on `startTime` there."

**Follow-up to expect (DTOs):** "Isn't mapping boilerplate?" → Yes. I use static `from()` methods; MapStruct generates them at compile time if it grows. The boilerplate is cheap compared with leaking the schema.

### Q: Walk me through what happens when someone calls `GET /api/events/999` and the event doesn't exist. How does it become a 404 JSON response?

**Key points:** exception propagates out of the service proxy → DispatcherServlet asks its `HandlerExceptionResolver`s → `ExceptionHandlerExceptionResolver` finds the closest matching `@ExceptionHandler` in the `@RestControllerAdvice` → `ProblemDetail` is written as `application/problem+json`.

**Model answer (say it out loud):**
> "The `DispatcherServlet` routes the request to `EventController.getById`, which calls `EventService.getById`. That method does `findById(...).orElseThrow(() -> new ResourceNotFoundException("Event", id))`. The exception travels up through the transactional proxy, which ends the read-only transaction, and through the controller, because I don't catch anything there. The `DispatcherServlet` then asks its exception resolvers for help. The `ExceptionHandlerExceptionResolver` looks for an `@ExceptionHandler` in my `GlobalExceptionHandler`, which is a `@RestControllerAdvice`. It picks the *closest* matching exception type, so my `ResourceNotFoundException` handler wins over the catch-all `Exception` handler. That handler returns a `ProblemDetail` with status 404, and Spring writes it as `application/problem+json`: status, title and detail 'Event 999 not found'. I extend `ResponseEntityExceptionHandler`, so framework errors like a malformed date or a bad enum get the same format, and validation errors add a per-field `errors` map. The benefit: one consistent error contract, clean controllers, and the catch-all logs the stack trace but never sends it to the client."

**Follow-up to expect:** "Why not try/catch in the controller?" → It repeats the same code in every endpoint and the format drifts. With the advice, the error contract is defined once and every controller gets it for free.

### Q: How does pagination work in your event search, and what did you have to get right?

**Key points:** Spring Data turns `Pageable` into `LIMIT/OFFSET` + a separate COUNT query · EXISTS instead of JOIN to avoid duplicate rows and wrong counts · unique tie-breaker sort for stable pages · cap page size · deep OFFSET is slow → keyset pagination.

**Model answer (say it out loud):**
> "The controller takes `page` and `size`, validated with `@Min(0)` and `@Max(50)` so nobody can ask for a million rows. The service builds a `PageRequest` sorted by title. Spring Data runs two queries: the data query with `ORDER BY ... LIMIT ... OFFSET`, and a count query for `totalElements` and `totalPages`. I return my own `PageResponse` record rather than Spring's `PageImpl`, so the JSON shape is stable. Three things needed care. First, the city and date filters live on shows, not events. If I'd used a JOIN, an event with two matching shows would appear twice and the count would be wrong, so I used an `EXISTS` subquery, and I have a Testcontainers test for exactly that case. Second, sorting by title alone isn't unique, so rows with equal titles can move between pages. I add `id` as a tie-breaker. Third, at scale, a large OFFSET makes MySQL read and throw away all the skipped rows. For deep paging or infinite scroll I'd switch to keyset pagination: `WHERE (title, id) > (:lastTitle, :lastId) LIMIT n`."

**Follow-up to expect:** "Is the count query expensive?" → Yes, on big tables it scans everything that matches. Options: return a `Slice` (no count, just "has next"), cache the count, or show "1000+".

## JPA, Hibernate & SQL (Phase 1)

### Q: What is the N+1 query problem? Where could it happen in your catalog, how do you detect it and how do you fix it?

**Key points:** 1 query for the list + N lazy loads (one per row) · it's caused by lazy associations accessed in a loop, not by "fetching everything" · detect with SQL logs / query counts · fix with JOIN FETCH, `@EntityGraph`, DTO projection or batch fetching.

**Model answer (say it out loud):**
> "N+1 is when one query loads a list of N rows, and then touching a lazy association on each row fires one extra query per row, so 1 + N queries instead of 1. In my project, `GET /api/events/{id}/shows` loads the shows of an event, and `ShowResponse.from()` reads `show.getVenue().getName()` and the city. `venue` is a `LAZY` `@ManyToOne`, so a plain `findByEventId` would run one SELECT for shows and then one SELECT per distinct venue. I detect it by turning on SQL logging. I made that a switch, `SQL_LOG_LEVEL=DEBUG`, and you literally see the repeated selects. In tests you can also assert the query count with Hibernate statistics. The fix I used is a JPQL `JOIN FETCH s.venue`, so shows and venues come back in one SQL join. Alternatives are `@EntityGraph`, a DTO projection that selects only the columns I need, or `default_batch_fetch_size`, which turns N queries into a few `IN (...)` queries."

**Follow-up to expect (N+1):** "Can you JOIN FETCH with pagination?" → For a `@ManyToOne` (like venue) yes, it's one row per show. For a *collection* (`@OneToMany`), no: the join multiplies rows, so Hibernate paginates in memory and logs warning HHH90003004. Then you page the parent IDs first, or use batch fetching.

### Q: Creating a show at a 26 × 50 venue inserts 1,300 seats. (a) If insert #800 fails, what state is the DB in? (b) Why did Hibernate run the inserts one by one instead of batching them?

**Key points:** `@Transactional` = all-or-nothing (atomicity) · Spring rolls back on unchecked exceptions by default · proxy-based, so self-invocation skips it · `IDENTITY` IDs force an immediate INSERT per entity, so Hibernate can't batch.

**Model answer (say it out loud):**
> "(a) Nothing is saved. `ShowService.create()` is `@Transactional`, so the show and all its seats are written in one database transaction. When insert 800 fails, the JDBC error becomes a Spring `DataAccessException`, which is a runtime exception. The transaction proxy sees it leaving the method and rolls back, so the show row and the 799 seats are undone. You never get a show with half a seat map. Two caveats: by default Spring only rolls back on unchecked exceptions, and `@Transactional` works through a proxy, so calling the method from inside the same class skips it.
> (b) My IDs use `GenerationType.IDENTITY`, which is MySQL `AUTO_INCREMENT`. Hibernate needs an entity's ID the moment you persist it, because the persistence context is keyed by ID. With IDENTITY the only way to get the ID is to actually run the INSERT, so Hibernate executes each one immediately and JDBC batching is disabled. For 1,300 rows in a rare admin action that's acceptable. If it mattered, I'd do a bulk insert with `JdbcTemplate.batchUpdate` and the MySQL driver flag `rewriteBatchedStatements=true`, which sends one multi-row INSERT. MySQL has no sequences, so switching to `SEQUENCE` would fall back to a slow table generator."

**Follow-up to expect:** "Can other users see the first 799 seats before the transaction ends?" → No. The inserts are sent to MySQL immediately, but under InnoDB's default `REPEATABLE READ` (and also `READ COMMITTED`), other transactions only see committed rows.

### Q: Your services use `@Transactional(readOnly = true)` at class level. What does `readOnly` actually do, and what changes if you remove it?

**Key points:** it's a hint, not a lock · Hibernate: flush mode MANUAL + read-only entities, so no snapshots and no dirty checking · JDBC `setReadOnly(true)` → MySQL `START TRANSACTION READ ONLY` (lighter, writes rejected) · lets you route to read replicas · still a real transaction: consistent reads, lazy loading works.

**Model answer (say it out loud):**
> "`readOnly = true` is an optimisation hint that Spring passes down to Hibernate and to the JDBC driver. On the Hibernate side, it sets the session's flush mode to manual and loads entities as read-only. Normally Hibernate keeps a snapshot copy of every entity it loads, so at commit it can compare and find changes, which is dirty checking. In read-only mode it skips both the snapshots and the comparison, which saves memory and CPU on big reads like my event search. On the JDBC side it calls `setReadOnly(true)`, so MySQL starts a `READ ONLY` transaction, which InnoDB can run more cheaply and which rejects accidental writes. In a setup with replicas, a routing datasource can send read-only transactions to a replica. If I removed it, everything would still work, but every read would pay for snapshots and dirty checking. I keep it at class level as a safe default and override with `@Transactional` on `create` and `update`. It's still a real transaction, so the search query and its count query run consistently, and lazy loading works while I map to DTOs, which matters because I disabled open-in-view."

**Follow-up to expect:** "What if you modify an entity inside a readOnly method?" → Hibernate won't flush it, so the change is silently lost (no error). That's why writes must be in a non-readOnly method. And `readOnly` on a method called from the *same* class does nothing (proxy self-invocation).

## Security & JWT (Phase 2)

## Booking concurrency & locking ★ (Phase 3)

## Payments & idempotency ★ (Phase 3)

## Scheduling & hold expiry ★ (Phase 3)

## Testing (Phase 3)

## Angular (Phase 4)

## Kafka (Phase 5)

## Redis & caching (Phase 5)

## Docker & infrastructure (Phase 5)
