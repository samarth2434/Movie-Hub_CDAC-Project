# Movie Hub — Online Movie Ticket Booking System

**Frontend:** React + Tailwind CSS | **Backend:** Java Spring Boot | **Database:** MySQL

A web application that lets users browse running movies, view show timings, select seats in real time, book tickets, and receive a confirmation ticket — replacing manual/counter-based booking with a fast digital platform. Complexity is kept at a **medium level** so every module can be explained confidently in the viva/interview.

---

## 1. Objectives

1. Centralized platform to search movies, view details (cast, language, genre, rating) and check show timings across theatres.
2. Secure user registration/login using **JWT** authentication with role-based access (**USER** / **ADMIN**).
3. Real-time visual **seat selection** so two users can never book the same seat for the same show.
4. Complete booking workflow: movie → theatre & show → seats → confirmation → ticket.
5. Simulated (medium-level) **payment** with success/failure handling and unique booking ID generation.
6. **Admin Panel** to manage movies, theatres, shows and view all bookings.
7. **Booking History** page to view and cancel past/upcoming bookings.
8. Industry-recognized stack (React, Spring Boot, MySQL) with REST APIs and layered architecture.

---

## 2. Scope

### 2.1 In Scope (what we WILL build)

- **User module** – Register, Login, View/Update Profile
- **Movie module** – Now Showing / Coming Soon lists, details page (poster, synopsis, cast, genre, language, duration, rating)
- **Theatre & Show module** – Admin adds theatres, screens, shows; users filter by city, movie, date
- **Seat & Booking module** – Visual seat map per show, seat locking, booking with unique ID
- **Payment module** – Simulated payment page (mock) with success/failure handling
- **Ticket & Confirmation** – On-screen ticket with booking ID, show details, seats, code
- **Booking History & Cancellation** – View past bookings; cancel upcoming ones (refund-status update)
- **Admin module** – CRUD for movies/theatres/shows; view bookings and users
- **Search & Filters** – By movie name, city, date, language, genre

### 2.2 Out of Scope (clearly tell the mentor)

- Real payment gateway (Razorpay/Stripe) — simulated; future enhancement
- Email/SMS notifications — optional enhancement
- AI/ML recommendations — future scope
- Multi-language UI (English only)
- Food & beverage ordering — future scope
- Third-party movie APIs (TMDB) — own database instead (easier to explain)

---

## 3. Tech Stack

| Layer | Technology | Why |
|---|---|---|
| Frontend | React (Vite) | Component-based SPA; reusable components; React Router for navigation |
| Styling | Tailwind CSS | Utility-first CSS; fast, consistent, responsive UI |
| HTTP Client | Axios | REST calls; interceptors attach JWT to every request |
| State | React Context + hooks | AuthContext for login state; local component state elsewhere |
| Backend | Java 17 + Spring Boot | Auto configuration, embedded Tomcat; layered architecture |
| REST API | Spring Web (MVC) | Endpoints like `/api/movies`, `/api/shows/{id}/seats` |
| Security | Spring Security + JWT | Stateless auth; token contains role; filters protect admin endpoints |
| Database | MySQL | Relational DB — perfect for booking relationships |
| ORM | Spring Data JPA (Hibernate) | Entities map to tables; repository interfaces |
| Validation | Bean Validation | `@NotBlank`, `@Email`, `@Size` at API boundary |
| API Testing | Postman | Test endpoints before connecting frontend |
| Tools | Git + GitHub, VS Code, STS | Version control, dev environment |
| Build | Maven | Dependency management for Spring Boot |

---

## 4. System Architecture & Flow

**Three-tier architecture:** React SPA (browser) → REST APIs (Spring Boot) → MySQL. The frontend never talks to the database directly; it only consumes JSON over HTTP.

| Layer | Responsibility | Example |
|---|---|---|
| Presentation (React) | UI pages, forms, seat layout, admin panel | Home, MovieDetails, SeatSelection, Booking, Login, AdminPanel |
| API (Controllers) | Receive HTTP requests, validate, return JSON | MovieController, ShowController, BookingController, AuthController |
| Service | Business logic | BookingService (seat locking, booking), ShowService, PaymentService |
| Repository | DB access via JPA | MovieRepository, ShowRepository, BookingRepository |
| Database | Persistent storage | MySQL schema `MovieHub` |

### 4.1 End-to-End User Flow (Booking Flow)

1. Home page shows **Now Showing** movies (`GET /api/movies`)
2. Click movie → details page + theatre-wise show timings (filter by city/date)
3. Select show → seat layout with already-booked seats disabled (`GET /api/shows/{showId}/seats`)
4. Select seats → seats **temporarily locked** for that user for ~5 minutes
5. Booking summary (movie, show, seats, total) → mock payment page
6. Payment success → booking confirmed, seats marked **BOOKED**, unique booking ID (e.g. `MHB-2026-000123`)
7. Ticket displayed with booking ID + seat numbers; viewable in **My Bookings**
8. Cancel upcoming booking → seats become **AVAILABLE**, status **CANCELLED**

### 4.2 Admin Flow

- Admin logs in with ADMIN role
- Admin Panel: add/update/delete movies, theatres, screens, shows
- View all bookings (filter by date/movie) and all users
- Mark movie as Now Showing / Coming Soon

### 4.3 Seat Lock — Double-Booking Prevention (key interview point)

When a user selects seats, the backend sets the `ShowSeat` status to **LOCKED** with a `lock_expiry` timestamp and `locked_by_user`. If payment completes within the window, seats become **BOOKED**. If the user abandons, the lock expires and seats free up automatically. `@Version` on `ShowSeat` adds optimistic locking — two concurrent transactions cannot update the same row without one getting an `OptimisticLockException`.

---

## 5. E-R Diagram (Database Design)

### 5.1 Entities & Attributes

| Entity | Key Attributes |
|---|---|
| AppUser | user_id (PK), name, email (unique), password (hashed), phone, role (USER/ADMIN), created_at |
| Movie | movie_id (PK), title, genre, language, duration_min, release_date, rating, poster_url, synopsis, status (RELEASED/COMING_SOON/ARCHIVED) |
| Theatre | theatre_id (PK), name, address, city, total_screens |
| Screen | screen_id (PK), theatre_id (FK), screen_name, seat_rows, seat_cols |
| Seat | seat_id (PK), screen_id (FK), seat_row, seat_number, seat_type (SILVER/GOLD/PLATINUM) |
| Show | show_id (PK), movie_id (FK), screen_id (FK), show_date, start_time, base_price, available_seats |
| ShowSeat | show_seat_id (PK), show_id (FK), seat_id (FK), status (AVAILABLE/LOCKED/BOOKED), locked_by_user (FK), lock_expiry, price, version |
| Booking | booking_id (PK), booking_code (unique), user_id (FK), show_id (FK), booking_date, total_amount, status (PENDING/CONFIRMED/CANCELLED/FAILED) |
| Payment | payment_id (PK), booking_id (FK), amount, method, status (PENDING/SUCCESS/FAILED/REFUNDED), transaction_id (unique), payment_date |
| BookingSeat | id (PK), booking_id (FK), show_seat_id (FK unique) — one seat per booking only |

### 5.2 Relationships

- THEATRE (1) — has — (N) SCREEN
- SCREEN (1) — contains — (N) SEAT (fixed layout)
- MOVIE (1) — runs in — (N) SHOW
- SCREEN (1) — hosts — (N) SHOW
- SHOW (1) — has — (N) SHOW_SEAT ← junction that tracks per-show seat availability
- USER (1) — makes — (N) BOOKING
- BOOKING (1) — has — (1) PAYMENT
- BOOKING (1) — contains — (N) BOOKING_SEAT

```
+----------+  1      N  +----------+  1      N  +--------+
| THEATRE  |------------|  SCREEN  |------------|  SEAT  |
+----------+            +----+-----+            +---+----+
                             | 1                    | N
                             | N                    |
                        +----+----+  1    N  +-------+-------+
         +-----(N)------+  SHOW   +----------+   SHOW_SEAT   |
         |              +----+----+           +-------+-------+
         |                   | 1                      | N
    +----+----+              | N                      |
    |  MOVIE  |         +----+-------+         +------+------+
    +---------+         |  BOOKING   |---------|  BOOKING    |
                        +----+--+----+  1   N  |    SEAT     |
                             |  | 1            +-------------+
                           N |  | 1
                        +----+  +----------+
                        | USER |  PAYMENT  |
                        +------+-----------+
```

---

## 6. Module Breakdown

### 6.1 Frontend Pages

| Page | Description | API consumed |
|---|---|---|
| Home | Now Showing / Coming Soon grid + search | `GET /api/movies` |
| Movie Details | Synopsis, rating, theatre-wise shows | `GET /api/movies/{id}`, `GET /api/shows?movieId=&city=&date=` |
| Seat Selection | Visual seat map, live availability, price summary | `GET /api/shows/{showId}/seats`, `POST /api/seats/lock` |
| Booking Summary | Review booking + mock payment | `POST /api/bookings` |
| Ticket / Confirmation | Booking ID, seats, show details | `GET /api/bookings/{id}` |
| My Bookings | History + cancel | `GET /api/bookings/my`, `PUT /api/bookings/{id}/cancel` |
| Login / Register | JWT auth forms with validation | `POST /api/auth/login`, `POST /api/auth/register` |
| Admin Panel | Manage movies, theatres, shows, bookings | `POST/PUT/DELETE /api/admin/**` |

### 6.2 Backend REST Endpoints

| Endpoint | Method | Access | Purpose |
|---|---|---|---|
| `/api/auth/register` | POST | Public | Signup |
| `/api/auth/login` | POST | Public | Login, returns JWT |
| `/api/movies` | GET | Public | List movies |
| `/api/movies/{id}` | GET | Public | Movie details |
| `/api/shows` | GET | Public | Shows by movie + city + date |
| `/api/shows/{showId}/seats` | GET | User | Seat layout with status |
| `/api/seats/lock` | POST | User | Temporarily lock seats |
| `/api/bookings` | POST | User | Create booking after payment |
| `/api/bookings/my` | GET | User | My booking history |
| `/api/bookings/{id}/cancel` | PUT | User | Cancel booking |
| `/api/admin/movies` | POST/PUT/DELETE | Admin | Manage movies |
| `/api/admin/theatres` | POST/PUT/DELETE | Admin | Manage theatres/screens |
| `/api/admin/shows` | POST/PUT/DELETE | Admin | Manage shows |
| `/api/admin/bookings` | GET | Admin | All bookings |

---

## 7. Project Structure

Modular (microservice-ready) layout — each feature is a self-contained package with its own entity, controller, service, repository and dto. Future mein kisi bhi module ko alag microservice mein nikalna easy hoga.

```
MovieHub/
├── spring-boot-backend-template/            # Spring Boot backend
│   ├── src/main/java/com/cdac/
│   │   │
│   │   ├── config/                          # AppConfig (ModelMapper, CORS, etc.)
│   │   │
│   │   ├── common/
│   │   │   └── enums/                       # Role, MovieStatus, SeatType,
│   │   │                                    # ShowSeatStatus, BookingStatus,
│   │   │                                    # PaymentStatus, PaymentMethod
│   │   │
│   │   ├── auth/                            # JWT login/register (to be added)
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   └── dto/
│   │   │
│   │   ├── user/
│   │   │   ├── entity/                      # AppUser.java
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   └── dto/
│   │   │
│   │   ├── movie/
│   │   │   ├── entity/                      # Movie.java
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   └── dto/
│   │   │
│   │   ├── theatre/
│   │   │   ├── entity/                      # Theatre.java, Screen.java, Seat.java
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   └── dto/
│   │   │
│   │   ├── show/
│   │   │   ├── entity/                      # Show.java, ShowSeat.java
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   └── dto/
│   │   │
│   │   ├── booking/
│   │   │   ├── entity/                      # Booking.java, BookingSeat.java
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   └── dto/
│   │   │
│   │   ├── payment/
│   │   │   ├── entity/                      # Payment.java
│   │   │   ├── controller/
│   │   │   ├── service/
│   │   │   ├── repository/
│   │   │   └── dto/
│   │   │
│   │   └── SpringBootBackendTemplateApplication.java
│   │
│   └── src/main/resources/
│       └── application.properties
│
└── frontend/                                # React + Vite (to be created)
    ├── src/
    │   ├── pages/
    │   ├── components/
    │   ├── context/                         # AuthContext (JWT state)
    │   └── api/                             # Axios instance + API calls
    └── package.json
```

---

## 8. Timeline (approx. 10–12 weeks)

| Phase | Weeks | Deliverables |
|---|---|---|
| Requirement & Design | 1–2 | This document, ER diagram, API list, rough wireframes |
| Database & Backend Base | 3–4 | MySQL schema, Spring Boot setup, entities, repositories, JWT auth |
| Core APIs | 5–6 | Movie/Show/Seat/Booking APIs + seat lock logic, Postman tested |
| Frontend Base | 7–8 | React app, routing, Tailwind UI, Home/Movie/Seat pages connected |
| Integration & Admin | 9 | E2E booking flow, admin panel, booking history |
| Testing & Polish | 10 | Bug fixes, validations, responsive design, edge cases |
| Docs & Viva Prep | 11–12 | Final report, PPT, demo video, Q&A practice |

---

## 9. Mentor Discussion Strategy

### 9.1 First Meeting Agenda

1. One-line pitch: "Online movie ticket booking — React frontend, Spring Boot backend, MySQL."
2. Read objectives; highlight 3 core features: **real-time seat selection**, **seat locking**, **admin panel**.
3. State scope clearly (in & out) — no scope creep later.
4. Show the ER diagram; explain the **SHOW_SEAT junction table** (per-show seat status) — this design explanation makes the strongest impression.
5. Tech stack justification — have a "why" for each technology.
6. Propose the timeline and ask for weekly review checkpoints.

### 9.2 Questions to Ask the Mentor

- Real payment gateway or simulated? (Default: simulated, real as enhancement)
- Seat lock expiry — 5 minutes okay?
- Cancellation policy — up to 2 hours before show?
- Movie data in own DB or TMDB API? (Recommend: own DB)
- Report/synopsis format template?
- How to fix weekly/bi-weekly review meetings?

### 9.3 Working Strategy

1. **Freeze the design first** (this doc + ER diagram approved). Design changes are cheaper than code changes.
2. **Database first** — tables + sample data; everything depends on it.
3. **Backend before frontend** — test every API in Postman before connecting React.
4. **Booking flow E2E first** (Home → Movie → Seat → Payment → Ticket) — it's the heart of the project; admin/history/cancel after.
5. **Weekly demos** — small working increments; "working software > complete features."
6. **Git + GitHub daily commits** with proper messages — visible progress.
7. **Last 2 weeks only** testing, report, PPT, demo video — no new features.

### 9.4 Interview / Viva Points to Explain

- 3-tier architecture; frontend never touches DB directly
- JWT: login → server signs token → frontend stores → Axios interceptor sends `Bearer` → server filter verifies; role-based access
- BCrypt password hashing
- Seat locking with expiry — prevents double booking; `@Version` for optimistic locking
- SHOW_SEAT design: seat is fixed per screen, availability is per show → junction table
- Layered backend: Controller (HTTP) → Service (logic) → Repository (data); testability, separation of concerns
- JPA: entities, derived queries (`findByEmail`) vs `@Query`
- React: components, props, `useState`/`useEffect`, React Router, Context API, Tailwind responsiveness
- Known limitations honestly: mock payment, no notifications — listed as future scope

### 9.5 Top 10 Viva Questions

1. How did you prevent two users from booking the same seat?
2. What if the user selects seats but never pays? (Lock expiry)
3. Why JWT and not sessions?
4. Explain your schema; why the SHOW_SEAT table?
5. Why React and not plain HTML/JS or Angular?
6. How is the password stored securely?
7. Explain your Spring Boot layered architecture.
8. What REST principles did you follow? (Stateless, verbs, status codes)
9. How is the admin panel protected? (Role check in security filter + frontend guard)
10. What would you improve? (Real payments, notifications, Redis caching, seat-hold queue)

---

## 10. Future Enhancements

- Real payment gateway (Razorpay/Stripe) with webhooks
- Email & SMS confirmations (JavaMailSender / Twilio)
- History-based movie recommendations
- Food & beverage add-ons
- Redis caching for popular show seat maps
- Mobile app consuming the same REST APIs
- Admin analytics dashboard (occupancy %, revenue charts)

---

## 11. Current Status

| Component | Status |
|---|---|
| Project setup (Spring Boot 4.x, Java 21, MySQL) | ✅ Done |
| Modular package structure (user/movie/theatre/show/booking/payment) | ✅ Done |
| All 10 JPA entities + 7 enums | ✅ Done |
| DB tables auto-created via `ddl-auto=update` | ✅ Done |
| Auth module (JWT register/login) | 🔧 Next |
| Repositories + Services + Controllers | 🔧 Pending |
| React frontend | 🔧 Pending |
