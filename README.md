# 🎬 Movie Ticket Booking System

A production-grade backend for a Movie Ticket Booking System built with **Spring Boot 3**, **PostgreSQL**, **Redis**, and **Spring Security (JWT + Google OAuth2)**. Designed to handle high-concurrency seat reservations without double-booking, featuring tamper-proof server-side pricing, automated booking upon payment success, live seat availability, non-blocking email notifications, and JUnit 5/Mockito unit tests.

![Java](https://img.shields.io/badge/Java-17%2B-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15%2B-blue)
![Redis](https://img.shields.io/badge/Redis-Caching%20%26%20Locking-red)
![JUnit5](https://img.shields.io/badge/Testing-JUnit%205%20%26%20Mockito-success)

---

## ✨ Key Features

- **JWT & Google OAuth2 Authentication:** Stateless authentication with Role-Based Access Control (`USER`, `ORGANIZER`, `ADMIN`).
- **High-Concurrency Seat Locking (Redis):** 10-minute temporary distributed locks (`seat_lock:{showId}:{seatNumber}`) prevent double-booking during checkout.
- **Live Seat Availability:** Combines PostgreSQL (`isBooked`) and Redis lock states in real time to return `AVAILABLE`, `LOCKED`, or `BOOKED` for every seat.
- **Tamper-Proof Payment & Auto-Booking:** Payment amounts are fetched strictly from the database (`SeatEntity`), never trusted from client payloads. Successful payments automatically confirm the booking, mark the seat as booked, and release the Redis lock.
- **Ticket Cancellation & Refund:** Validates ticket ownership and showtime before releasing the seat back to `AVAILABLE` and marking the payment as `REFUNDED`.
- **Asynchronous Email Confirmations:** Uses `@Async` and `JavaMailSender` to dispatch booking details and transaction IDs in the background without increasing API latency.
- **Movie Search, Filtering & Pagination:** Case-insensitive title search, genre/language filtering, sorting, and pagination via Spring Data JPA `Pageable`.
- **Unit Testing:** Isolated unit tests using **JUnit 5 & Mockito** covering core booking flows, payment validation, and live seat availability without requiring a running DB or Redis.

---

## 🏗️ Architecture & Booking Flow

The application follows a clean layered architecture (**Controller → Service → Repository**) backed by PostgreSQL for durable state and Redis for low-latency locking and caching.

1. **Check Availability (`GET /shows/{showId}/seats`):** Queries PostgreSQL for booked seats and Redis for active locks to compute live seat status.
2. **Lock Seat (`POST /bookings/lock`):** Acquires a 10-minute TTL lock in Redis for the authenticated user.
3. **Pay & Auto-Book (`POST /payments/pay`):**
   - Verifies that the Redis lock belongs to the requesting user.
   - Fetches the authoritative seat price from PostgreSQL and records the payment (`SUCCESS` or `FAILED`).
   - On `SUCCESS`, runs a `@Transactional` booking creation, marks the seat as permanently booked, removes the Redis lock, and triggers an `@Async` confirmation email.
   - On `FAILED`, persists the failed payment record for audit while keeping the Redis lock intact so the user can retry.
4. **Cancel & Refund (`POST /bookings/cancel/{bookingId}`):** Ensures the show has not started, flips `isBooked` back to `false`, and updates both booking and payment records to `CANCELLED` / `REFUNDED`.

---

## 🛠️ Tech Stack

| Layer | Technology | Purpose |
|---|---|---|
| **Framework** | Spring Boot 3.x, Spring Web | RESTful API development |
| **Security** | Spring Security, JWT, Google OAuth2 | Stateless authentication & RBAC |
| **Database** | PostgreSQL, Spring Data JPA | Persistent relational storage |
| **Cache & Locking** | Redis (Redis Cloud / Local) | Distributed seat locks (TTL) & caching |
| **Notifications** | Spring Mail (`JavaMailSender`), `@Async` | Non-blocking email confirmations |
| **Testing** | JUnit 5, Mockito | Isolated service-layer unit tests |
| **Build Tool** | Maven | Dependency management |

---

## 📡 API Endpoints

### Movies
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/movies/search` | Search by `title`, filter by `genre`/`language`, sort & paginate |

### Shows & Live Seats
| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/shows/{showId}/seats` | Get live seat availability (`AVAILABLE`, `LOCKED`, `BOOKED`) |

### Bookings
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/bookings/lock?showId=1&seatNumber=S1` | Lock a seat in Redis for 10 minutes |
| `GET` | `/bookings/my` | Get logged-in user's booking history |
| `POST` | `/bookings/cancel/{bookingId}` | Cancel ticket before showtime, release seat & refund |

### Payments
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/payments/pay` | Process payment and automatically confirm booking |
| `GET` | `/payments/my` | Get logged-in user's payment history |

#### Sample Request: `POST /payments/pay`
```json
{
  "showId": 1,
  "seatNumber": "S1",
  "paymentMode": "UPI",
  "simulateSuccess": true
}
