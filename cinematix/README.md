# 🎬 CineMatix — Online Movie Ticket Booking System

> A full-stack movie ticket booking platform built with Java Spring Boot + React.
> Designed to demonstrate both **Full-Stack Development** and **System Design** concepts.

---

## 📋 Table of Contents
- [Tech Stack](#tech-stack)
- [System Design](#system-design)
- [Design Patterns Used](#design-patterns-used)
- [SOLID Principles](#solid-principles)
- [Concurrency Handling](#concurrency-handling)
- [API Reference](#api-reference)
- [How to Run](#how-to-run)

---

## 🛠️ Tech Stack

| Layer      | Technology                          |
|------------|-------------------------------------|
| Backend    | Java 17, Spring Boot 3.2            |
| Database   | H2 (In-Memory), JPA/Hibernate       |
| Frontend   | React 18, React Router, Axios       |
| Styling    | Pure CSS with CSS Variables         |
| Build      | Maven (backend), npm (frontend)     |

---

## 🏗️ System Design

### High-Level Architecture
```
┌─────────────────┐         ┌──────────────────────────────────────┐
│   React Frontend │ ──────► │         Spring Boot Backend          │
│  (Port 3000)     │ ◄────── │         (Port 8080)                  │
└─────────────────┘  REST   │                                      │
                     JSON   │  ┌──────────┐    ┌───────────────┐   │
                            │  │Controllers│───►│   Services    │   │
                            │  └──────────┘    └───────┬───────┘   │
                            │                          │            │
                            │  ┌───────────────────────▼──────┐    │
                            │  │      H2 In-Memory Database    │    │
                            │  │  (JPA Repositories + Locking) │    │
                            │  └──────────────────────────────┘    │
                            └──────────────────────────────────────┘
```

### Database Schema (Entity Relationships)
```
User ──────────────────────────── Booking
                                     │
Movie ──────── Show ──────────── ShowSeat ──── Seat
                │                                │
             Screen ──────────────────────── Screen
                │
            Theatre
```

### Booking State Machine
```
SEAT_SELECTION
     │
     ▼
[lockSeats()] ─────────────── ShowSeat.status = LOCKED
     │                        lockExpiresAt = now + 10min
     ▼
[initiateBooking()] ────────── Booking.status = PENDING
     │
     ├── ► [processPayment()]
     │         │
     │    SUCCESS ──────────► Booking.status = CONFIRMED
     │         │              ShowSeat.status = BOOKED
     │         │
     │    FAILURE ──────────► Booking.status = PENDING
     │                        (User can retry payment)
     │
     └── ► [10min TIMEOUT] ── Booking.status = EXPIRED
                              ShowSeat.status = AVAILABLE (released by scheduler)
```

---

## 🎨 Design Patterns Used

### 1. Strategy Pattern — Payment & Pricing
```java
// PaymentStrategy interface — OPEN for extension, CLOSED for modification
PaymentStrategy
├── UpiPaymentStrategy      → Handles UPI, GPay, PhonePe
├── CardPaymentStrategy     → Handles Credit & Debit cards
└── (NetBankingStrategy)    → Easy to add without changing existing code

// PaymentStrategyFactory — auto-discovers strategies via Spring injection
// No if-else chains! New strategies register themselves automatically.
```

```java
// PricingStrategy — dynamic pricing based on day/time/format
PricingStrategy
└── StandardPricingStrategy
     ├── Weekend surge     +20%
     ├── Prime time       +10%
     └── Format surcharge +₹50 to ₹100
```

### 2. Observer Pattern — Booking Notifications
```java
// BookingObserver — loose coupling between booking and notification
BookingObserver
├── EmailNotificationObserver  → Sends confirmation emails
└── AnalyticsObserver          → Tracks business metrics

// BookingService notifies ALL observers on each event
// Adding a new notification channel = add new class, zero changes to BookingService
```

### 3. Factory Pattern — Strategy Resolution
```java
// PaymentStrategyFactory
// Collects all PaymentStrategy beans from Spring context
// Maps payment method → correct strategy
// Zero if-else, fully extensible
```

### 4. Scheduler Pattern — Lock Expiry
```java
@Scheduled(fixedRate = 60000) // Every 60 seconds
public void releaseExpiredLocks() {
    // Single UPDATE query — releases all expired locks atomically
    showSeatRepository.releaseExpiredLocks(LocalDateTime.now());
}
```

---

## ✅ SOLID Principles

### S — Single Responsibility Principle
- `MovieService` → only movie queries
- `SeatService` → only seat lock/unlock
- `BookingService` → only booking lifecycle
- `PaymentStrategy` → only payment processing
- `GlobalExceptionHandler` → only error-to-HTTP mapping

### O — Open/Closed Principle
- Adding Stripe payment: create `StripePaymentStrategy implements PaymentStrategy` — DONE
- Adding SMS notifications: create `SmsObserver implements BookingObserver` — DONE
- Zero changes to existing code in both cases

### L — Liskov Substitution Principle
- Any `PaymentStrategy` can replace another without breaking `BookingService`
- Any `BookingObserver` can be removed without affecting others

### I — Interface Segregation Principle
- `SeatService` — only seat methods
- `BookingService` — only booking methods
- `UserService` — only user methods
- No god interfaces that force classes to implement unused methods

### D — Dependency Inversion Principle
- `BookingService` depends on `List<BookingObserver>` (abstraction), NOT `EmailNotificationObserver`
- `BookingService` depends on `PaymentStrategyFactory` (abstraction), NOT `UpiPaymentStrategy`
- Spring handles all DI via constructor injection (`@RequiredArgsConstructor`)

---

## 🔒 Concurrency Handling

This is the most critical system design aspect of the project.

### The Problem
Two users simultaneously try to book Seat A3. Without protection:
1. User 1 reads A3 → AVAILABLE ✓
2. User 2 reads A3 → AVAILABLE ✓
3. User 1 writes A3 → BOOKED
4. User 2 writes A3 → BOOKED ← **Double booking! Bug!**

### Our Multi-Layer Solution

**Layer 1: Pessimistic Write Lock (Database-level)**
```java
@Lock(LockModeType.PESSIMISTIC_WRITE)
@Query("SELECT ss FROM ShowSeat ss WHERE ss.id IN :ids ORDER BY ss.id")
List<ShowSeat> findAllByIdForUpdate(List<Long> ids);
// Translates to: SELECT ... FOR UPDATE (row-level DB lock)
// Only ONE transaction can hold this at a time
// Seats ordered by ID to prevent DEADLOCK
```

**Layer 2: Optimistic Locking (JPA-level)**
```java
@Version
private Long version; // in ShowSeat entity
// If two transactions slip through Layer 1,
// only ONE can commit — the other gets OptimisticLockingFailureException
```

**Layer 3: Application-level Status Check**
```java
// After acquiring lock, re-validate status
if (seat.getStatus() == BOOKED || (seat.getStatus() == LOCKED && !seat.isLockExpired())) {
    throw new SeatNotAvailableException("Seat already taken");
}
```

**Layer 4: Time-Based Expiry**
```java
// Lock stored with expiry timestamp
seat.setLockExpiresAt(LocalDateTime.now().plusMinutes(10));
// Scheduler releases expired locks every 60 seconds
// If user abandons payment, seats auto-release
```

**Full flow:**
```
User selects seats → POST /api/seats/lock
    → findAllByIdForUpdate() [PESSIMISTIC LOCK acquired]
    → Status validated (all AVAILABLE)
    → Status → LOCKED, expiry set
    → @Version incremented
    → LOCK released
    → Response: "Seats reserved for 10 minutes"
```

---

## 🔌 API Reference

### Movies
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/movies/now-showing` | All currently showing movies |
| GET | `/api/movies/upcoming` | Upcoming movies |
| GET | `/api/movies/{id}` | Movie details |
| GET | `/api/movies/{id}/shows?date=&city=` | Shows for a movie |
| GET | `/api/movies/search?q=` | Search movies |

### Seats
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/seats/show/{showId}?sessionId=` | Real-time seat map |
| POST | `/api/seats/lock` | Lock selected seats (concurrency-safe) |
| DELETE | `/api/seats/lock/{sessionId}` | Release locked seats |

### Bookings
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/bookings/initiate` | Create pending booking |
| POST | `/api/bookings/payment` | Process payment |
| GET | `/api/bookings/{id}` | Get booking |
| GET | `/api/bookings/ref/{ref}` | Get by reference |
| GET | `/api/bookings/user/{userId}` | User's bookings |
| DELETE | `/api/bookings/{id}?sessionId=` | Cancel booking |

### Users
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/users/register` | Register |
| POST | `/api/users/login` | Login |
| GET | `/api/users/{id}` | Get user |

---

## 🚀 How to Run

### Prerequisites
- Java 17+
- Maven 3.8+
- Node.js 18+

### Backend
```bash
cd cinematix/backend
mvn spring-boot:run
```
- API runs at: `http://localhost:8080`
- H2 Console: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:cinematixdb`
  - Username: `sa`, Password: (empty)

### Frontend
```bash
cd cinematix/frontend
npm install
npm start
```
- App runs at: `http://localhost:3000`

### Demo Login
- Email: `rahul@example.com`
- Password: `password123`

---

## 📁 Project Structure

```
cinematix/
├── backend/
│   └── src/main/java/com/cinematix/
│       ├── entity/           # JPA Entities (Movie, Show, ShowSeat, Booking, Payment...)
│       ├── repository/       # Spring Data JPA repos (with locking queries)
│       ├── service/          # Business logic interfaces
│       │   └── impl/         # Implementations (SeatServiceImpl, BookingServiceImpl...)
│       ├── controller/       # REST Controllers
│       ├── strategy/         # Strategy Pattern (Payment, Pricing)
│       ├── observer/         # Observer Pattern (Email, Analytics)
│       ├── factory/          # Factory Pattern (PaymentStrategyFactory)
│       ├── dto/              # Request/Response DTOs
│       ├── exception/        # Custom exceptions + GlobalExceptionHandler
│       └── config/           # CORS config + DataInitializer (seed data)
└── frontend/
    └── src/
        ├── components/
        │   ├── layout/       # Navbar, Toast
        │   ├── movies/       # MovieCard
        │   ├── seats/        # SeatMap, SeatTimer
        │   └── payment/      # PaymentForm
        ├── pages/            # HomePage, MovieDetailPage, SeatSelectionPage...
        ├── services/         # API layer (axios calls)
        └── context/          # AppContext (auth + toast state)
```
