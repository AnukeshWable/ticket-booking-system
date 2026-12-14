# Event Ticket Booking Platform — Project Guide for Claude

## Who I am and what this project is for

- I'm a Java backend developer with about 2 years of experience. I'm strong in Core Java, Spring Boot, JPA, SQL, multithreading and Java Streams, and I know Kafka and Redis at a working level.
- I'm a **beginner in Angular**. I want enough working knowledge to build this frontend and say honestly in interviews that I can work on Angular tasks. I don't need to master it.
- This is my **personal portfolio project**. It's going on my resume and GitHub, and I'll use it for interview prep.
- Goal: **small scope, deep understanding.** I'm not building a full BookMyShow. The core parts (marked ★) must be built so well that I can talk about them for 10 minutes in an interview.

## Tech stack

- **Backend:** Java (21 or newer LTS), latest stable Spring Boot, Maven, Spring Web, Spring Data JPA (Hibernate), Spring Security + JWT, Bean Validation, MySQL, Redis, Kafka, springdoc-openapi (Swagger), Lombok
- **Testing:** JUnit 5, Mockito, Testcontainers (MySQL) for integration and concurrency tests
- **Frontend:** latest stable Angular with standalone components, HttpClient, RxJS, Reactive Forms, Angular Router. Keep the styling simple (Angular Material or plain CSS).
- **Infra:** Docker Compose for MySQL, Redis and Kafka (KRaft mode, no ZooKeeper)

## Architecture

**Modular monolith:** one Spring Boot app split into clear packages. I chose this on purpose. My other project (PolicySphere) already shows microservices, and this scope doesn't need distributed transactions.

```
ticket-booking/
├── backend/            Spring Boot app
│   └── com.ticketbooking
│       ├── auth/           register, login, JWT, security config
│       ├── catalog/        venues, events, shows (admin CRUD + public browsing)
│       ├── booking/   ★    seat hold, booking lifecycle, expiry scheduler
│       ├── payment/   ★    mock payment, idempotency
│       ├── notification/   Kafka consumer (booking confirmed → email/log)
│       └── common/         exception handling, base DTOs, config
├── frontend/           Angular app
├── docs/
│   ├── INTERVIEW_PREP.md   questions + model answers (we fill this as we go)
│   └── RESUME_BULLETS.md   bullets for features that are actually built
├── docker-compose.yml
└── README.md
```

Inside each module use Controller → Service → Repository, with DTOs at the API boundary. Never return entities directly.

## Domain model

| Entity | Key fields |
|---|---|
| User | id, name, email (unique), passwordHash, role (USER / ADMIN) |
| Venue | id, name, city, rows, seatsPerRow (simple grid layout) |
| Event | id, title, description, category, durationMinutes |
| Show | id, event, venue, startTime, pricePerSeat |
| ShowSeat ★ | id, show, rowLabel, seatNumber, status (AVAILABLE / HELD / BOOKED), booking (nullable), holdExpiresAt, **@Version version** |
| Booking ★ | id, user, show, status (HELD / CONFIRMED / EXPIRED), totalAmount, createdAt, expiresAt |
| Payment ★ | id, booking, idempotencyKey (unique), status (SUCCESS / FAILED), amount, createdAt |

When an admin creates a Show, generate its ShowSeat rows from the venue's grid (rows × seatsPerRow).

## How the whole flow works (end to end)

1. **Admin** creates a venue, an event, then a show. The show's seats are generated automatically.
2. **User** registers or logs in and gets a JWT.
3. **User browses** events (search by title, filter by city and date, paginated), opens an event and picks a show.
4. **Seat map:** the frontend loads all seats for the show with their status and shows them as a clickable grid.
5. ★ **Hold seats:** the user selects seats and calls *hold*. In one transaction:
   - load the requested ShowSeats
   - if any seat is BOOKED, or HELD with a hold that hasn't expired → 409 Conflict
   - create a Booking (HELD, expiresAt = now + 10 min), mark the seats HELD, link them to the booking, set holdExpiresAt
   - if two users grab the same seat at the same moment, **optimistic locking** (@Version) makes one of them fail with `OptimisticLockException` → convert it to 409 "Seat just got taken"
6. **Checkout:** the frontend shows the held seats, the total and a countdown timer.
7. ★ **Pay (mock):** `POST /api/bookings/{id}/pay` with an `Idempotency-Key` header.
   - If a payment with that key already exists → return the same result and don't charge again
   - The booking must still be HELD and not expired, otherwise 410/409
   - Mock gateway decides success or failure (configurable, e.g. a flag in the request for testing)
   - Success → Payment SUCCESS, Booking CONFIRMED, seats BOOKED, then publish `BookingConfirmedEvent` **after the transaction commits** (`@TransactionalEventListener(phase = AFTER_COMMIT)` → Kafka producer)
8. ★ **Expiry:** a `@Scheduled` job runs every minute. It finds HELD bookings past expiresAt, marks them EXPIRED and sets their seats back to AVAILABLE.
9. **Notification:** a Kafka consumer reads `booking-confirmed` and "sends" a confirmation email (just a log line is fine).
10. **My Bookings:** the user sees their booking history.
11. **Caching:** event listing and event details are cached in Redis and evicted when an admin changes an event.

## API endpoints

```
POST   /api/auth/register
POST   /api/auth/login

GET    /api/events?q=&city=&date=&page=&size=
GET    /api/events/{eventId}
GET    /api/events/{eventId}/shows
GET    /api/shows/{showId}/seats

POST   /api/bookings/hold            { showId, seatIds[] } → { bookingId, expiresAt, total }
POST   /api/bookings/{id}/pay        header: Idempotency-Key
GET    /api/bookings/my

POST   /api/admin/venues             (ADMIN)
POST   /api/admin/events             (ADMIN)
PUT    /api/admin/events/{id}        (ADMIN)
POST   /api/admin/shows              (ADMIN) → generates seats
```

## Frontend screens (only these 5)

1. **Login / Register**: reactive forms with validators
2. **Event list**: search box, city/date filter, pagination
3. **Event details + seat map**: show picker, then a grid of seat components (AVAILABLE / HELD / BOOKED / SELECTED states)
4. **Checkout**: held seats, total, countdown timer, Pay button
5. **My Bookings**: list of the user's bookings (protected route)

Angular concepts I must end up knowing, each tied to a screen: components and data binding, `@if` / `@for`, `@Input` / `@Output` (the seat component emits "seat selected" to the seat map), services + dependency injection, HttpClient + Observables (`map`, `switchMap`, `catchError`), routing + an auth guard, an HTTP interceptor that attaches the JWT, reactive forms, lifecycle hooks (`ngOnInit`, and `ngOnDestroy` to clear the timer).

## Out of scope (remind me if I try to add these)

Real payment gateway, refunds/cancellation, admin dashboard UI, seat-layout designer, splitting into microservices, Kubernetes, CI/CD pipelines.

## Build phases

Work one phase at a time. At the start of each phase show me a short plan (what we'll build, files touched) and wait for my OK.

- **Phase 0, Setup:** check that Java, Maven, Node, Angular CLI and Docker are installed (tell me what's missing). Create the folder structure, the Spring Boot project and docker-compose with MySQL. Add a README skeleton, `docs/INTERVIEW_PREP.md` and `docs/RESUME_BULLETS.md`. Run `git init`.
- **Phase 1, Catalog:** entities, repositories, admin CRUD, public browse APIs with pagination and search, global exception handler (`@RestControllerAdvice`), DTO validation, Swagger, seed data (2 venues, 4 events, a few shows).
- **Phase 2, Auth:** register/login, BCrypt, JWT filter, stateless security config, USER/ADMIN role rules.
- **Phase 3 ★, Booking core:** seat hold with optimistic locking, booking lifecycle, expiry scheduler, mock payment with idempotency. **Concurrency test:** 50 threads (`ExecutorService` + `CountDownLatch`) try to hold the same seat at the same moment → assert exactly 1 succeeds (Testcontainers MySQL). Unit tests for BookingService with Mockito.
- **Phase 4, Angular frontend:** the 5 screens above, plus the interceptor and guard.
- **Phase 5, Extras:** Kafka producer + notification consumer, Redis caching with eviction, everything in Docker Compose, README with a Mermaid architecture diagram, the booking flow and screenshots.
- **Phase 6, Interview readiness:** final resume bullets and a full mock interview (see below).

At the end of each phase, suggest a commit message and commit once I say yes.

## How to work with me

- **Boilerplate** (entities, DTOs, mappers, config, repositories, Angular scaffolding, styling): just write it, then give me a 2–3 line summary of what you did.
- **★ Core parts** (seat hold, optimistic locking, expiry job, idempotent payment, JWT filter, concurrency test): first explain the approach and the trade-offs in a few lines, then **let me try writing the key method myself**, then review my code. If I say "just write it", write it and explain it.
- I'm strong in Java and Spring, so don't over-explain basics. Keep explanations short.
- **Angular:** the first time each concept appears, explain it in 2–3 lines using Spring analogies (service ≈ `@Service`, DI ≈ Spring DI, interceptor ≈ servlet filter, guard ≈ a security rule on a route, Observable ≈ a lazy stream that can emit many values).
- If something fails, show me the error and explain the cause before fixing it, so I learn the debugging too.

## Interview mode (important)

I'm going to put this project on my resume, so **act like an interviewer while we build**.

**After each feature is finished** (not after every file), pause and ask me **2–4 interview questions, one at a time.** Wait for my answer before asking the next one. For each answer:
1. Rate it: Strong / Okay / Weak
2. Say what was missing or wrong, in 1–2 lines
3. Give a **model answer the way I should say it out loud in an interview** (30–60 seconds of speech, simple language, mention this project's code)
4. Sometimes ask **one follow-up cross-question** that goes deeper, the way real interviewers drill down

Mix these question types:
- **Concept:** "What does @Transactional actually do under the hood?"
- **Design decision:** "Why optimistic locking and not pessimistic?" "Why a monolith?"
- **Failure scenario:** "What if Kafka is down when a booking is confirmed?" "What if the user pays at 9:59 and the expiry job runs at 10:00?"
- **Scale:** "What changes when 1 lakh users try to book the same concert at 10 AM?"
- **Code-level:** "Walk me through what happens when this endpoint is called."

Example questions to cover across the phases (add your own based on the actual code):
- *Phase 1:* DTO vs entity, `@RestControllerAdvice`, pagination in JPA, the N+1 problem in show/seat queries, `@Transactional(readOnly = true)`
- *Phase 2:* JWT vs session, what's in a JWT and why it isn't encrypted, the Security filter chain order, where the token is stored on the frontend and the XSS risk, token expiry and refresh tokens, why BCrypt
- *Phase 3:* race conditions, optimistic vs pessimistic locking, isolation levels, `@Version` internals, what idempotency means and why payments need it, scheduler running on multiple instances (ShedLock), the hold-expiry edge cases, the outbox pattern
- *Phase 4:* constructor vs `ngOnInit`, Observable vs Promise, Subject vs BehaviorSubject, unsubscribing and memory leaks, how the interceptor and guard work, lazy loading, change detection basics
- *Phase 5:* Kafka partitions and consumer groups, at-least-once delivery and duplicate messages, cache eviction and stale data, cache-aside pattern, why Redis
- *Phase 6:* "Walk me through your project", "What was the hardest problem?", "What would you improve?", "How would you test this?"

**Log every question** with its model answer in `docs/INTERVIEW_PREP.md`, grouped by topic, so I can revise before interviews.

**After each phase**, add resume bullet drafts for what was actually built to `docs/RESUME_BULLETS.md`. Only claim what exists in the code and only use numbers we actually measured.

**Phase 6 mock interview:** ask "Tell me about your project" and score my 2-minute walkthrough. Then run 10 rapid-fire questions across all phases, then 3 deep-dive questions on the booking concurrency design. Then give me my weakest 3 topics to revise.

If I say **"skip questions"**, continue building and ask them later. If I say **"quiz me"**, ask questions on anything built so far.
