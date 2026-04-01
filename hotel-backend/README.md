# 🏨 LuxeStay — Hotel Booking Backend (Spring Boot)

## Tech Stack
- **Java 17** + **Spring Boot 3.2**
- **Spring Security** + **JWT Authentication**
- **MySQL** (via JPA / Hibernate)
- **Lombok** for boilerplate reduction

---

## Setup & Run

### 1. MySQL Setup
Create the database (auto-creates if config is correct):
```sql
CREATE DATABASE hotel_booking_db;
```

### 2. Configure Database
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hotel_booking_db?createDatabaseIfNotExist=true
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

### 3. Run
```bash
mvn clean install
mvn spring-boot:run
```
Server starts at: **http://localhost:8080**

---

## Features

### ✅ Authentication (JWT)
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register (USER / HOTEL_MANAGER) |
| POST | `/api/auth/login` | Login → returns JWT |

### 🏨 Hotels
| Method | Endpoint | Access |
|--------|----------|--------|
| GET | `/api/hotels?location=Mumbai` | Public |
| GET | `/api/hotels/{id}` | Public |
| GET | `/api/hotels/my` | MANAGER |
| POST | `/api/hotels` | MANAGER |
| PUT | `/api/hotels/{id}` | MANAGER |
| DELETE | `/api/hotels/{id}` | MANAGER |

### 🛏️ Rooms
| Method | Endpoint | Access |
|--------|----------|--------|
| GET | `/api/rooms/hotel/{hotelId}` | Public |
| POST | `/api/rooms` | MANAGER |
| PUT | `/api/rooms/{id}` | MANAGER |
| DELETE | `/api/rooms/{id}` | MANAGER |

### 📅 Bookings
| Method | Endpoint | Access |
|--------|----------|--------|
| POST | `/api/bookings` | USER |
| GET | `/api/bookings/my` | USER |
| DELETE | `/api/bookings/{id}` | USER (cancel) |
| GET | `/api/bookings/hotel/{hotelId}` | MANAGER |

---

## 🎁 First-Time Booking Discount

When a USER makes their **very first booking**, a **10% discount** is automatically applied.

- Controlled via `app.discount.first-booking=10` in `application.properties`
- Tracked via `has_booked` column on the `User` entity
- Booking response includes `discountApplied`, `discountPercent`, `originalPrice`, `finalPrice`

---

## Database Schema

### Users
| Field | Type | Notes |
|-------|------|-------|
| id | BIGINT PK | Auto |
| name | VARCHAR | |
| email | VARCHAR UNIQUE | |
| password | VARCHAR | BCrypt |
| role | ENUM | USER / HOTEL_MANAGER |
| has_booked | BOOLEAN | First-booking flag |

### Hotels
| Field | Type | Notes |
|-------|------|-------|
| id | BIGINT PK | |
| name | VARCHAR | |
| location | VARCHAR | |
| description | TEXT | |
| image_url | VARCHAR | |
| manager_id | FK → users | |

### Rooms
| Field | Type | Notes |
|-------|------|-------|
| id | BIGINT PK | |
| hotel_id | FK → hotels | |
| type | VARCHAR | Standard/Deluxe/Suite |
| price | DOUBLE | Per night |
| capacity | INT | |
| available_rooms | INT | |

### Bookings
| Field | Type | Notes |
|-------|------|-------|
| id | BIGINT PK | |
| user_id | FK → users | |
| room_id | FK → rooms | |
| check_in_date | DATE | |
| check_out_date | DATE | |
| status | VARCHAR | BOOKED / CANCELLED |
| original_price | DOUBLE | Before discount |
| final_price | DOUBLE | After discount |
| discount_applied | BOOLEAN | |
| discount_percent | DOUBLE | e.g. 10.0 |

---

## Security
- All endpoints except `/api/auth/**` and `GET /api/hotels/**` require JWT
- Token: `Authorization: Bearer <token>`
- Roles enforced via `@PreAuthorize` and `SecurityFilterChain`
