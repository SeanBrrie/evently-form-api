# Evently form API

Evently is a fictional company that organizes small events such as workshops, borrels and meetups. They want a simple system for creating and managing registration forms. This is that system's REST API, built with Spring Boot and PostgreSQL.

## Run

Requires Docker.

```bash
docker compose up --build
```

The API listens on http://localhost:8080 once Postgres is healthy:

```bash
curl localhost:8080/api/events
```

## API

Swagger UI documents every endpoint at http://localhost:8080/swagger-ui.html, with the OpenAPI spec at http://localhost:8080/v3/api-docs.

| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/events` | Create an event |
| `GET` | `/api/events` | List events |
| `GET` | `/api/events/{id}` | Get an event |
| `PUT` | `/api/events/{id}` | Update an event |
| `DELETE` | `/api/events/{id}` | Delete an event with its form and submissions |
| `POST` | `/api/events/{eventId}/form` | Create the event's form from its type's template |
| `GET` | `/api/events/{eventId}/form` | Get the form and its fields |
| `POST` | `/api/events/{eventId}/form/submissions` | Submit answers |

Create a borrel, its form and a submission:

```bash
curl -X POST localhost:8080/api/events -H 'Content-Type: application/json' \
  -d '{"title":"Vrijdagborrel","startsAt":"2027-01-15T17:00:00+01:00","type":"BORREL"}'

curl -X POST localhost:8080/api/events/{id}/form -H 'Content-Type: application/json' \
  -d '{"title":"Aanmelden","closesAt":"2027-01-14T23:59:00+01:00"}'

curl -X POST localhost:8080/api/events/{id}/form/submissions -H 'Content-Type: application/json' \
  -d '{"answers":{"name":"Ada","email":"ada@example.com","dateOfBirth":"1990-05-01"}}'
```

The same requests are in a Postman collection: import [`postman/evently-form-api.postman_collection.json`](postman/evently-form-api.postman_collection.json) and run them in order. Creating the event saves its id for the other two.

Event types are `WORKSHOP`, `BORREL` and `MEETUP`. The form's `GET` response lists the field keys to submit.

A missing event or form returns 404. A second form for the same event, or a submission after `closesAt`, returns 409. Invalid input returns 400 with every error at once:

```json
{
  "message": "Invalid submission",
  "errors": [
    {"field": "email", "code": "INVALID_FORMAT", "message": "Must be a valid email address"},
    {"field": "dateOfBirth", "code": "INVALID_TYPE", "message": "Must be a date string"}
  ]
}
```

Error codes: `REQUIRED`, `INVALID_TYPE` (wrong JSON type), `INVALID_FORMAT` (right type, wrong format, such as `2027-02-30`), `INVALID_OPTION`, `UNKNOWN_FIELD` and `INVALID_VALUE` (any other rule on the request body).

## Configuration

The app connects to Postgres through `DB_URL`, `DB_USERNAME` and `DB_PASSWORD`. Without them it uses `jdbc:postgresql://localhost:5433/evently_db` with user `evently_user` and password `evently_password`, which is the `db` service in `compose.yaml`. To use other values in Docker, copy `.env.example` to `.env`. To run the app from an IDE, start only the database:

```bash
docker compose up db
```

Data is stored in the `db-data` volume. After changing `.env`, reset it with `docker compose down -v`.

## Tests

The tests are unit tests and don't need a database:

```bash
mvn test
```

## Design decisions

- Each event has at most one form. Its fields come from a template per event type, so a borrel asks for a date of birth and a workshop for an experience level.
- Each field type (text, email, number, date, choice) has its own validator. The app fails at startup if a field type has none.
- Answers are validated against the form's fields, then stored as normalized text, such as dates as `yyyy-MM-dd`. The field type says how to read them back.
- Hibernate creates the tables (`ddl-auto=update`). A production setup would use migrations such as Flyway.
- Neither container runs as root. Both drop all Linux capabilities, and the app's filesystem is read-only.

## Not implemented

- Listing the submissions of a form.
- Editing or deleting a form after it is created.
- All unit- and E2E tests
- Authentication.
