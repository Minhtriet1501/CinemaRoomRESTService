# Cinema Room REST Service

A RESTful API built with Spring Boot for managing a cinema room — browse available seats, purchase tickets, process refunds, and view sales statistics.

## Tech Stack

- Java 17
- Spring Boot 3.2.5
- Gradle

## Getting Started

```bash
./gradlew bootRun
```

The server starts at `http://localhost:8080`.

## API Endpoints

### GET /seats
Returns all available seats in the cinema room.

**Response:**
```json
{
  "rows": 9,
  "columns": 9,
  "seats": [
    { "row": 1, "column": 1, "price": 10 },
    { "row": 9, "column": 9, "price": 8 }
  ]
}
```

> Rows 1–4 cost **$10**, rows 5–9 cost **$8**.

---

### POST /purchase
Purchase a ticket for a specific seat.

**Request:**
```json
{ "row": 3, "column": 4 }
```

**Response:**
```json
{
  "token": "e739267a-7031-4eed-a49c-65d8ac11f556",
  "ticket": { "row": 3, "column": 4, "price": 10 }
}
```

**Errors:**
- `400` — seat already purchased: `{ "error": "The ticket has been already purchased!" }`
- `400` — invalid row/column: `{ "error": "The number of a row or a column is out of bounds!" }`

---

### POST /return
Refund a purchased ticket using its token.

**Request:**
```json
{ "token": "e739267a-7031-4eed-a49c-65d8ac11f556" }
```

**Response:**
```json
{
  "ticket": { "row": 3, "column": 4, "price": 10 }
}
```

**Errors:**
- `400` — invalid token: `{ "error": "Wrong token!" }`

---

### GET /stats?password=super_secret
Returns sales statistics (password-protected).

**Response:**
```json
{
  "income": 30,
  "available": 78,
  "purchased": 3
}
```

**Errors:**
- `401` — wrong or missing password: `{ "error": "The password is wrong!" }`
