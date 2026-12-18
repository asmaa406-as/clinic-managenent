# Clinic Management API

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)

A REST API for managing a medical clinic: doctors, patients and appointment booking. Built with Spring Boot and PostgreSQL, with a layered architecture (controller, service, repository), DTOs, request validation and centralized error handling.

## Features

- Full CRUD for doctors, patients and appointments
- Appointment lifecycle: `BOOKED`, then `DONE` or `CANCELLED`
- Business rules enforced in the service layer (no double booking, daily limit per doctor, unique patient phone)
- Request validation with field-level error messages
- Consistent JSON error responses from a single global exception handler
- Database schema managed by SQL; Hibernate only validates it (`ddl-auto=validate`)

## Tech Stack

| | |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.2 (Web, Validation, Data JPA) |
| Database | PostgreSQL 16 |
| Build tool | Maven (wrapper included) |

## Getting Started

### Prerequisites

- JDK 21
- PostgreSQL 16 (includes pgAdmin on Windows)
- An IDE such as IntelliJ IDEA (optional)

### 1. Create the database

Choose a database user name and password for your own machine (written below as `<db_user>` and `<db_password>`), then create the user and the database.

**Windows**

1. Install PostgreSQL from the [official installer](https://www.postgresql.org/download/windows/). Keep the default port `5432` and remember the password you set for the `postgres` user.
2. Open **pgAdmin 4** and connect to the local server using the `postgres` password.
3. Open **Tools > Query Tool** and run:

```sql
CREATE USER <db_user> WITH PASSWORD '<db_password>';
CREATE DATABASE clinic OWNER <db_user>;
```

**Linux (Ubuntu / Debian)**

```bash
sudo apt update && sudo apt install postgresql postgresql-contrib
sudo -u postgres psql -c "CREATE USER <db_user> WITH PASSWORD '<db_password>';"
sudo -u postgres psql -c "CREATE DATABASE clinic OWNER <db_user>;"
```

**macOS**

```bash
brew install postgresql@16 && brew services start postgresql@16
psql postgres -c "CREATE USER <db_user> WITH PASSWORD '<db_password>';"
psql postgres -c "CREATE DATABASE clinic OWNER <db_user>;"
```

**Load the schema (all systems).** In pgAdmin, connect to the `clinic` database with your `<db_user>`, open **Query Tool**, paste the content of [`schema.sql`](schema.sql) and run it (F5). It creates the three tables and a few sample rows.

### 2. Create your local settings file

Database credentials are not stored in the repository. Each developer keeps them in a local file that Git ignores.

1. Copy `src/main/resources/application-local.properties.example` to `src/main/resources/application-local.properties`.
2. Put your own values in it:

```properties
spring.datasource.username=<db_user>
spring.datasource.password=<db_password>
```

The same file can override any other setting on your machine, for example a different PostgreSQL port or an API port that is already taken:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/clinic
server.port=8081
```

`application-local.properties` is listed in `.gitignore`. Never commit it.

### 3. Run the application

**Windows**

```bat
mvnw.cmd spring-boot:run
```

**Linux / macOS**

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

Or run `ClinicApplication` from your IDE. When it starts you should see:

```
Started ClinicApplication in ... seconds
```

The API is available at `http://localhost:8080`.

### Configuration

| Setting | Default | Notes |
| --- | --- | --- |
| API port | `8080` | `server.port` |
| PostgreSQL | `localhost:5432/clinic` | `spring.datasource.url` |
| Schema handling | `validate` | Hibernate checks that the entities match the tables and never changes the database |

Shared defaults are in `src/main/resources/application.properties`. Anything in your local file overrides them.

## API

### Endpoints

| Resource | Endpoints |
| --- | --- |
| Doctors | `GET /api/doctors`, `GET /api/doctors/{id}`, `POST /api/doctors`, `PUT /api/doctors/{id}`, `DELETE /api/doctors/{id}` |
| Patients | same operations on `/api/patients` (responses include a computed `age`) |
| Appointments | same operations on `/api/appointments` |
| Appointment status | `PUT /api/appointments/{id}/cancel`, `PUT /api/appointments/{id}/done` |
| Nested | `GET /api/doctors/{id}/appointments`, `GET /api/patients/{id}/appointments` |

### Example

Book an appointment:

```http
POST /api/appointments
Content-Type: application/json

{
  "doctorId": 1,
  "patientId": 2,
  "startsAt": "2027-03-01T10:00:00",
  "reason": "Check-up"
}
```

Response `201 Created`:

```json
{
  "id": 3,
  "doctorId": 1,
  "doctorName": "Dr. Hany Fathy",
  "patientId": 2,
  "patientName": "Nour Hassan",
  "startsAt": "2027-03-01T10:00:00",
  "reason": "Check-up",
  "status": "BOOKED"
}
```

The status is never sent by the client: every new appointment starts as `BOOKED`.

### Validation

- Doctor name and specialty, and patient name, are required.
- Patient phone must be 11 digits and start with `01`.
- Patient birth date must be in the past.
- Appointment time must be in the future.

### Business rules

| # | Rule | Response |
| --- | --- | --- |
| 1 | A doctor cannot have two appointments at the same time | `409` |
| 2 | A patient cannot have two appointments at the same time | `409` |
| 3 | A doctor cannot have more than 8 appointments in a day | `409` |
| 4 | Only a `BOOKED` appointment can be cancelled or completed | `409` |
| 5 | A patient phone number must be unique | `409` |

A doctor or patient that still has appointments cannot be deleted (`409`). Cancelled appointments do not occupy a time slot.

### Error responses

Every error uses the same JSON shape:

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "no doctor with id 999",
  "fields": null,
  "timestamp": "2026-12-18T03:41:00"
}
```

| Status | Meaning |
| --- | --- |
| `201` | Resource created |
| `204` | Resource deleted |
| `400` | Validation failed (`fields` lists each invalid field) or malformed JSON |
| `404` | Resource not found, including a `doctorId` or `patientId` that does not exist |
| `409` | A business rule was violated |

## Project Structure

```
src/main/java/com/clinic/
├── model/        JPA entities: Doctor, Patient, Appointment, AppointmentStatus
├── repository/   Spring Data JPA repositories
├── service/      Business rules
├── web/          REST controllers and GlobalExceptionHandler
│   └── dto/      Request and response records
└── exception/    NotFoundException (404) and ConflictException (409) hierarchies
```

Request flow:

```
Client -> Controller -> Service -> Repository -> PostgreSQL
```

Entities are never returned to clients; controllers exchange DTOs only.

## Team

| Member | Responsibility |
| --- | --- |
| Asmaa | Project foundation, entities, error handling, appointment status actions, documentation |
| Aya | Doctors API |
| Khadega | Patients API |
| Rawan | Appointments API and booking rules |

## Contributing

```bash
git clone https://github.com/asmaa406-as/clinic-managenent.git
git checkout main && git pull
git checkout -b feature/<your-part>
```

- Work on your own branch and merge into `main` through a Pull Request.
- One logical step per commit, with a clear message.
- Keep credentials in `application-local.properties` only.
- To add a new error, create a class in `exception/` that extends `NotFoundException` (404) or `ConflictException` (409) and throw it from the service. `GlobalExceptionHandler` does not need to change.
