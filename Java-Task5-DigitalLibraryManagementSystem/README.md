# Digital Library Management System

**OASIS INFOBYTE — Java Development | Task 5**

A web-based digital library built with Java 17, Spring Boot, Spring Security, Thymeleaf, Spring Data JPA and MySQL. H2 is used for automated tests.

## Implemented modules

### Admin
- Secure administrator sign-in and role-protected admin pages.
- Add, edit and delete books.
- View active issued books and due dates.
- View registered members and enable/disable member accounts.
- Review unpaid overdue fines and mark them as paid.
- Review contact/query messages and mark them resolved.

### Member
- Register and sign in with a member account.
- Browse the book catalogue and filter by category.
- Search books by title or author.
- Issue an available book and receive a 14-day due date.
- Return an issued book.
- View personal loans, due dates and calculated overdue fines.
- Join the advance-booking queue when no copy is available.
- Claim a READY reservation to convert the reserved copy into a 14-day loan.
- Cancel a WAITING or READY reservation; cancelling a READY reservation releases its allocated copy to the next waiting member, if any.
- Submit a contact/query message.

### Business rules
- Passwords are stored using BCrypt through Spring Security.
- Admin routes require the ADMIN role; member pages require authentication.
- A member can have at most three active loans.
- A member cannot return another member's loan or return the same loan twice.
- The library charges ₹5 for each overdue day, calculated when a book is returned.
- A book's quantity cannot be reduced below the number of copies currently issued.
- A book cannot be deleted while copies are issued.
- A member cannot create duplicate active reservations for the same book.
- A reservation can only be claimed by its owner and only after it reaches READY.
- Claiming a READY reservation does not decrement inventory twice; cancelling it returns the allocated copy to availability or the next waiting member.
- Form POST requests retain Spring Security CSRF protection.

## Technology stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Backend | Spring Boot 3.3.5 |
| Security | Spring Security, BCrypt |
| UI | Thymeleaf, HTML, CSS |
| Persistence | Spring Data JPA / Hibernate |
| Database | MySQL 8+ |
| Automated test database | H2 |
| Build | Maven |

## Project structure

```text
Java-Task5-DigitalLibraryManagementSystem/
├── app/
│   ├── pom.xml
│   └── src/
│       ├── main/
│       │   ├── java/com/oasis/library/
│       │   │   ├── config/
│       │   │   ├── domain/
│       │   │   ├── repository/
│       │   │   ├── service/
│       │   │   └── web/
│       │   └── resources/
│       │       ├── templates/
│       │       ├── static/css/
│       │       └── application.properties
│       └── test/
│           ├── java/com/oasis/library/
│           └── resources/application-test.properties
├── docker-compose.yml
└── README.md
```

The older Angular/Node demonstration remains in the `frontend/` and `backend/` folders for reference. **Run and submit the Java application in `app/` for the Java Development track.**

## Prerequisites

- JDK 17
- Maven 3.8+
- Docker Desktop with Docker Compose, or a local MySQL 8+ server
- VS Code / IntelliJ IDEA

Verify:

```bash
java -version
mvn -version
docker --version
docker compose version
```

## Run with Docker Compose (recommended)

From the Digital Library project folder:

```bash
docker compose up -d
docker compose ps
cd app
mvn spring-boot:run
```

Open **http://localhost:8080**.

Docker Compose creates the `digital_library` database and a dedicated `library` database user. It maps host port `3307` to MySQL container port `3306` so it can run alongside a local MySQL service already using `3306`. The Spring Boot default JDBC URL therefore uses `localhost:3307`. The local-development database password is configurable with the `DB_PASSWORD` environment variable. Change development credentials before using this application outside a local machine. If port `3307` is also occupied, choose another free host port in `docker-compose.yml` and update the JDBC URL to match.

## Run with an existing MySQL server

Create a database and user, then configure these environment variables before starting the app:

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3307/digital_library?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` (Docker Compose default) |
| `DB_USERNAME` | `library` |
| `DB_PASSWORD` | `library_dev_password` |
| `LIBRARY_ADMIN_USERNAME` | `admin` |
| `LIBRARY_ADMIN_PASSWORD` | `ChangeMe123!` |

For PowerShell, for example:

```powershell
$env:DB_USERNAME="library"
$env:DB_PASSWORD="your-local-db-password"
$env:LIBRARY_ADMIN_USERNAME="admin"
$env:LIBRARY_ADMIN_PASSWORD="set-a-strong-admin-password"
cd app
mvn spring-boot:run
```

The application creates the configured admin account on first startup if it does not already exist. The default admin credentials are for local demonstration only; set `LIBRARY_ADMIN_PASSWORD` before running the application and do not use the default password in a shared or deployed environment.

## Run automated tests

The test profile uses an isolated in-memory H2 database. MySQL is not required for the test command.

```bash
cd app
mvn -B clean verify
```

The integration test uses a unique ISBN per run so it does not conflict with the seeded catalogue.

## OASIS INFOBYTE Task 5 checklist

| Requirement | Implementation |
|---|---|
| Admin login | Spring Security login with ADMIN role |
| Add, edit and delete books | Admin book management |
| View issued books and due dates | Admin active-loans page |
| Manage member accounts | Admin member list and enable/disable |
| Fine management | ₹5/day overdue fine and mark-paid action |
| User registration and login | Member registration and Spring Security login |
| Browse catalogue by category | Category filter |
| Search by title or author | Catalogue search |
| Issue book and record due date | Issue action; 14-day loan period |
| Return book and update availability | Member return action |
| Automatically calculate overdue fines | Calculated at return time |
| Advance booking | Queue, ready status, member claim and cancellation workflow |
| Contact/query form | Stored message and admin inbox |
| Java web application and SQL database | Spring Boot + Thymeleaf + MySQL/JPA |

## Important behavior and limitations

- A fine is finalized when the member returns the overdue book; the current admin unpaid-fines view therefore lists returned loans with unpaid fines.
- Advance bookings are queued and the first waiting reservation is marked READY when a copy is returned. The member-facing page currently displays reservation status; it does not yet provide a dedicated reservation-cancellation or claim-expiry workflow.
- MySQL schema generation is configured with Hibernate `ddl-auto=update` for this internship demo. For production, use managed schema migrations and review database permissions.
- The application is intended for local demonstration. Configure strong credentials and HTTPS before any public deployment.

## Submission checklist

- [ ] Run `mvn -B clean verify` successfully (including reservation claim/cancellation integration tests).
- [ ] Run the app against MySQL and confirm the catalogue loads.
- [ ] Demonstrate admin login, book CRUD, members, loans, fines and contact inbox.
- [ ] Demonstrate member registration/login, search, issue, return and advance booking.
- [ ] Add genuine screenshots of the running Java application.
- [ ] Record an end-to-end demo video with the required 2-second title card.
- [ ] Post the demo video on LinkedIn, tag Oasis Infobyte and include `#oasisinfobyte`.
- [ ] Complete peer evaluation and submit the OIBSIP repository link using the provided form.

## Author

**Kamal Thirpola**  
GitHub: https://github.com/KamalThirpola  
Repository: https://github.com/KamalThirpola/OIBSIP
