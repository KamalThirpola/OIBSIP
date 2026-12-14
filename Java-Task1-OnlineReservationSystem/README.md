# Online Reservation System

**OASIS INFOBYTE — Java Development | Task 1**

A desktop train reservation demonstration built with **Java 17, Java Swing, JDBC and SQLite**. Users can create an account, sign in, reserve a demo train journey, receive a unique PNR, view booking history and cancel a booking after fetching it by PNR.

> This is an educational demonstration. It is not connected to IRCTC or any live railway reservation network, and it does not issue real tickets.

## Features

### Login and registration
- Register with a full name, username and password.
- Sign in with username and password.
- Reject invalid credentials and duplicate usernames.
- Passwords are stored as PBKDF2-HMAC-SHA256 hashes with per-user salts, not as plain text.

### Reservation
- Enter passenger name and age.
- Enter a supported demo train number; the train name is auto-filled from the local demonstration catalogue.
- Select travel class, journey date, source and destination.
- Validate required fields, numeric train number/age, date format, future journey date and different source/destination stations.
- Save the booking in SQLite and generate a unique 10-digit PNR.
- Display a confirmation dialog with booking details.

### PNR lookup and cancellation
- Enter a PNR and select **Fetch** to retrieve the signed-in user's booking details.
- Review the fetched booking before cancellation.
- Confirm cancellation in a confirmation dialog.
- Remove the confirmed booking from the SQLite database after confirmation.
- Prevent cancellation of a booking that is no longer active.

### Booking history
- View reservations belonging to the signed-in user.

## Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| GUI | Java Swing |
| Database access | JDBC |
| Database | SQLite |
| Build tool | Maven |
| Password hashing | PBKDF2-HMAC-SHA256 |
| Version control | Git and GitHub |

## Project Structure

```text
Java-Task1-OnlineReservationSystem/
├── src/main/java/com/oasis/reservation/
│   ├── Main.java
│   ├── Database.java
│   ├── AuthService.java
│   └── BookingService.java
├── .gitignore
├── pom.xml
└── README.md
```

## Prerequisites

- JDK 17 or newer
- Maven 3.8 or newer
- VS Code or another Java IDE
- A desktop environment capable of displaying Swing windows

Verify the installations:

```bash
java -version
mvn -version
```

## Run the application

1. Clone the repository:

   ```bash
   git clone https://github.com/KamalThirpola/OIBSIP.git
   ```

2. Open the project directory:

   ```bash
   cd OIBSIP/Java-Task1-OnlineReservationSystem
   ```

3. Compile and launch:

   ```bash
   mvn clean compile exec:java
   ```

The application creates `reservation.db` in the project directory on first launch. The database is local and is excluded from Git.

## Demo train catalogue

The current application uses a small hard-coded catalogue for demonstration purposes:

| Train number | Demo train name |
|---|---|
| 12001 | Bhopal Shatabdi Express |
| 12951 | Mumbai Rajdhani Express |
| 12301 | Howrah Rajdhani Express |

These values are not fetched from a live timetable.

## Database

SQLite is initialized automatically. It stores:
- Registered users and password-hash metadata.
- Booking details, including passenger, train, route, journey date, class, PNR and status.

The PNR column is unique. SQL statements use JDBC `PreparedStatement` parameters.

## OASIS INFOBYTE Task 1 checklist

| PDF requirement | Project implementation |
|---|---|
| Login form with username and password | Implemented; invalid credentials are rejected |
| Reservation form with passenger, train, class, date, source and destination | Implemented |
| Train name auto-populated from train number | Implemented for the local demo catalogue |
| Save reservation and generate unique PNR | Implemented with SQLite |
| Confirmation dialog after booking | Implemented |
| Cancellation form with PNR and Fetch | Implemented |
| Display full booking details before cancellation | Implemented |
| Confirmation before cancellation | Implemented |
| Remove booking after confirmed cancellation | Implemented |
| Validate required fields, date and numeric train number | Implemented |

The checklist describes the current source code; complete a local end-to-end test before submission.

## Manual verification checklist

- [ ] Register a new user.
- [ ] Log in with correct credentials.
- [ ] Confirm incorrect credentials are rejected.
- [ ] Book using each supported demo train number.
- [ ] Confirm a unique PNR and booking details are displayed.
- [ ] Check that empty or invalid form values are rejected.
- [ ] Fetch a booking using its PNR.
- [ ] Cancel the booking after confirming the prompt.
- [ ] Verify the cancelled booking can no longer be fetched as an active booking.
- [ ] Restart the application and verify that SQLite data persists.

## Limitations

- No live train timetable, seat inventory, payment or railway-service integration.
- Train names come from a small local demonstration map.
- The application is a desktop Swing application, not a web application.
- This project is intended for learning and internship evaluation, not production ticketing.

## Author

**Kamal Thirpola**

- GitHub: https://github.com/KamalThirpola
- Repository: https://github.com/KamalThirpola/OIBSIP

---

**OASIS INFOBYTE — Java Development, Task 1: Online Reservation System**
