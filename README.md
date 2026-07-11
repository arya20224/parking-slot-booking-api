# Parking Slot Booking & Management API
## The Core Problem This Project Solves

Booking a slot involves a race condition: if two users try to book the same slot for overlapping times at nearly the same moment, a naive "check availability, then insert" approach can let both succeed. This project prevents that using:

1. A JPQL query that correctly detects any time-range overlap: `start < requestedEnd AND end > requestedStart`
2. `@Lock(LockModeType.PESSIMISTIC_WRITE)` on that query, so the database row is locked for the duration of the check
3. `@Transactional` on the booking method, so the lock is held from the overlap check through the final save, closing the gap a non-transactional check would leave open

## API Endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Create a new account |
| POST | `/api/auth/login` | Public | Authenticate, receive JWT |
| GET | `/api/lots` | Public | List parking lots |
| GET | `/api/lots/{id}/slots` | Public | List slots in a lot |
| POST | `/api/bookings` | USER | Book a slot (overlap-checked) |
| GET | `/api/bookings/me` | USER | View own bookings |
| DELETE | `/api/bookings/{id}` | USER (owner only) | Cancel own booking |
| POST | `/api/admin/lots` | ADMIN | Create a parking lot |
| POST | `/api/admin/lots/{id}/slots` | ADMIN | Add a slot to a lot |
| GET | `/api/admin/bookings` | ADMIN | View all bookings |

## Running Locally

1. Clone the repo and open in IntelliJ (or any IDE with Maven support)
2. Run `ParkingSlotApiApplication.java` — the app defaults to an in-memory H2 database, so it runs with zero setup
3. On startup, a default admin account and a sample parking lot with 5 slots are seeded automatically (check console output for admin credentials)
4. App runs on `http://localhost:8080` (or the port set in `application.yml`)
5. To use MySQL instead, update the `mysql` profile in `application.yml` and run with `--spring.profiles.active=mysql`

## Testing

Tested end-to-end with Postman: registration, login, JWT-protected booking flow, ownership-scoped queries, admin-only endpoints, and the overlap-detection logic — confirmed a second booking attempt on an already-booked slot/time-window correctly returns `409 Conflict`.

## Possible Future Improvements

- Pagination on the admin bookings/all-lots endpoints
- Refresh tokens (currently a single JWT with a fixed expiry)
- Dockerized setup for easier local runs