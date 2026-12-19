# mbooks-quarkus

Movie catalog, seat booking, and payment API for the Cinemas booking platform. Runs on port **8080** under context path `/mbooks-1`.

## What it does

- **Movie catalog** — Browse all movies (`GET /rest/book/movies`), search by name or full-text, filter by category.
- **Trending movies** — `GET /rest/book/trending-movies` returns movies ranked by booked ticket count over a configurable time window (see below).
- **Venue & screening lookup** — `GET /rest/book/venue/v2/{movieId}` and `GET /rest/book/dates/{locationId}/{movieId}` for the web/iOS booking flow.
- **Seat selection** — `GET /rest/book/seats/{screeningDateId}` returns the seat map with reservation status.
- **Booking & payment** — `POST /rest/book/payment/fullcheckout2` reserves seats with pessimistic locking, processes payment via Braintree (sandbox), records the purchase.
- **Purchase history** — `GET /rest/book/purchases` lists all purchases for a user; `/purchases/tickets?purchaseId=` returns ticket details.
- **Ticket management** — Cancel tickets or delete purchases via
  `/rest/book/managepurchases` and `/rest/book/deletepurchases` (form-encoded requests).
- **Realtime** — Kafka producer publishes to `ios-movies-notifications2`; Kafka consumer broadcasts via WebSocket at `/ws`.

## Architecture

```
dalogin / iOS / Web
  │
  ▼
mbooks (:8080, /mbooks-1)
  ├── MovieController ── MovieService ── DAO + response mappers
  ├── VenueController ── VenueService ── DAO + VenueMapper
  ├── CheckoutController
  │     ├── fullcheckout2 ── CheckoutService
  │     │     ├── TicketService ── DAO reservation and rollback calls
  │     │     ├── PurchaseService ── DAO purchase/customer-ID calls
  │     │     ├── PaymentService ── Braintree customer/transaction calls
  │     │     └── CheckoutMapper ── checkout response
  │     └── clientToken ── PaymentService
  ├── PurchaseController ── PurchaseService ── DAO + PurchaseMapper
  ├── DAO (CDI application-scoped) ── session-per-call + explicit transactions via HibernateUtil
  ├── KafkaMessageProducer ── publishes movie events
  └── KafkaListener → WebSocketServer.broadcastMessage()
           ▼
       MySQL book
```

## REST endpoints

| Path | Method | Description |
|------|--------|-------------|
| `/rest/book/hello` | GET | Health check |
| `/rest/book/movies` | GET | All movies |
| `/rest/book/movies/{name}/{order}` | GET | Search movies by name |
| `/rest/book/movies/search?match=&category=` | GET | Full-text search |
| `/rest/book/venue/{movieId}` | GET | Legacy venues endpoint |
| `/rest/book/venue/v2/{movieId}` | GET | Venues for movie (web/iOS flow) |
| `/rest/book/dates/{locationId}/{movieId}` | GET | Screening dates for venue + movie |
| `/rest/book/seats/{screeningDateId}` | GET | Seat map for a screening date |
| `/rest/book/movies/paging` | GET | Paged movie list filtered by category, with API-key cookie |
| `/rest/book/payment/clientToken` | GET | Generate Braintree client token |
| `/rest/book/payment/fullcheckout2` | POST | Reserve seats + process Braintree payment |
| `/rest/book/purchases` | GET | User's purchase history (uuid header required) |
| `/rest/book/purchases/tickets?purchaseId=` | GET | Tickets for a purchase |
| `/rest/book/managepurchases` | POST | Cancel tickets |
| `/rest/book/deletepurchases` | POST | Delete a purchase |

## Web UI contract note

- AngularJS route/state (`#/login` -> `#/movies` -> booking flow) is owned by `dalogin-quarkus` frontend code.
- `mbooks` remains request-driven/stateless for booking calls; it does not track UI step state.
- `DAO.bookTickets()` takes pessimistic write locks before checking seat reservations and commits
  each screening's reservation transaction. Checkout then calls the external payment service;
  failed payment triggers compensating cancellation, so the overall flow is not atomic across
  payment or multiple screening entries.

## Database

Uses MySQL schema **`book`** via an application-scoped DAO, a manually bootstrapped
`SessionFactory`, and session-per-call explicit transactions. The schema source is
[`k8infra/mysql_8/book.sql`](https://github.com/igeorge0902/k8infra/blob/master/mysql_8/book.sql).

| Entity | Table | Key relationships |
|--------|-------|-------------------|
| `Movie` | Movie | 1:N → Screen |
| `Screen` | Screen | N:1 → Movie, 1:1 → ScreeningDates, 1:N → Seats |
| `ScreeningDates` | ScreeningDates | 1:1 ← Screen, N:1 → Venues |
| `Venues` | Venues | 1:1 → Screen, N:1 → Location |
| `Location` | location | Referenced by Venues |
| `Seats` | Seats | N:1 → Screen |
| `Ticket` | Ticket | 1:1 → Screen, N:1 → Seats, N:1 → Purchase |
| `Purchase` | Purchase | 1:N → Ticket (uuid-based user link) |

## Environment variables

| Variable | Default | Description |
|----------|---------|-------------|
| `DB_URL_BOOKS` | `jdbc:mysql://localhost:3306/book` | JDBC URL for the book database |
| `BOOTSTRAP_URL` | `localhost:9092` | Kafka bootstrap server |

## Build & Run

Run these commands from this module's directory:

```bash
./mvnw quarkus:dev                    # dev mode on port 8080
./mvnw test                           # run the module tests
./mvnw package -DskipTests            # package for container
podman build -t mbooks-quarkus:local .
```

`BOOTSTRAP_URL` defaults to `localhost:9092` for Kafka event delivery. Checkout also requires
the configured Braintree sandbox integration. Database and payment credentials belong in
runtime configuration, not in this README.

## Part of the Cinemas platform

## Trending Movies endpoint

`GET /rest/book/trending-movies`

Returns the most-booked movies ranked by ticket count for a configurable time window. No extra authentication required (matches public movie-list read behavior).

### Query parameters

| Param | Type | Default | Description |
|-------|------|---------|-------------|
| `days` | integer | `30` | Look-back window in days (>= 1). The window extends back to the earliest booking record when the requested range predates all data. |
| `limit` | integer | `10` | Maximum number of results returned (1..50). |

### Response

```json
{
  "trendingMovies": [
    {
      "movieId": 1,
      "name": "Interstellar",
      "thumbnail_picture": "/images/interstellar_thumb.jpg",
      "large_picture": "/images/interstellar_large.jpg",
      "bookedTickets": 42,
      "lastBookingTime": "2026-04-28T19:30:00.000+0000"
    }
  ]
}
```

Empty window returns `{"trendingMovies": []}`.

### Error responses

| Code | reason |
|------|--------|
| `400` | `days < 1` or `limit` out of 1..50 range |
| `500` | Unexpected backend failure |

### curl examples

```bash
# Default window (30 days, 10 results), with the service running locally
curl -s "http://localhost:8080/mbooks-1/rest/book/trending-movies" | jq .

# Last 7 days, top 5
curl -s "http://localhost:8080/mbooks-1/rest/book/trending-movies?days=7&limit=5" | jq .

# All-time top 20
curl -s "http://localhost:8080/mbooks-1/rest/book/trending-movies?days=99999&limit=20" | jq .

# Invalid limit — expect 400
curl -sv "http://localhost:8080/mbooks-1/rest/book/trending-movies?limit=0" 2>&1 | tail -5
```

| Service | Repo | Role |
|---------|------|------|
| dalogin-quarkus | [igeorge0902/dalogin-quarkus](https://github.com/igeorge0902/dalogin-quarkus) | Auth gateway |
| mbook-quarkus | [igeorge0902/mbook-quarkus](https://github.com/igeorge0902/mbook-quarkus) | User/device/news API |
| **mbooks-quarkus** | this repo | Movie/booking/payment API |
| simple-service-webapp-quarkus | [igeorge0902/simple-service-webapp-quarkus](https://github.com/igeorge0902/simple-service-webapp-quarkus) | Image server |
| k8infra | [igeorge0902/k8infra](https://github.com/igeorge0902/k8infra) | Kubernetes manifests, SQL fixes, deploy runbook |
