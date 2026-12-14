# Digital Library Management System

**OASIS INFOBYTE — Java Development | Task 5 (project mapping)**

A full-stack library-management demonstration with an Angular frontend and a Node.js/Express REST API. Members can browse and search a book catalogue, borrow available books, view their active loans and return books. A librarian view lists all active loans and allows books to be marked as returned.

> **Important task-alignment note:** The current source code in this folder uses **Angular, TypeScript, Node.js and Express.js with in-memory data**, not the Java + Servlets/JSP or Spring Boot + MySQL/SQLite stack specified for OASIS INFOBYTE Java Development Task 5. It also does not yet implement several Task 5 requirements, including admin book CRUD, fine payment management, advance booking, member registration/login and the contact/query form. This README documents the implementation that is actually present; it does not claim those missing requirements are complete.

## Current features

### Book catalogue
- Display a seeded catalogue of 10 sample books.
- Search by book title or author.
- Show total copies and currently available copies.
- Display availability status.

### Member workflow
- Select one of the seeded mock users.
- Borrow an available book.
- View active loans, borrowed date and due date.
- See an overdue indicator.
- Return a borrowed book.
- Enforce a maximum of 3 active loans per member.
- Set a 14-day loan period.

### Librarian workflow
- Switch to the seeded librarian mock user.
- View all active loans and the associated member and book.
- See due dates and overdue status.
- Mark an active loan as returned.

### Backend rules
- Reject borrowing when the selected user is not a member.
- Reject borrowing when no copy is available.
- Prevent a member from returning another member's loan.
- Prevent returning the same loan more than once.
- Restrict the all-active-loans endpoint to the librarian role.
- Protect the last available copy against overlapping borrow requests in the single-process in-memory implementation.

## Technology Stack — current implementation

| Layer | Technology |
|---|---|
| Frontend | Angular |
| Frontend language | TypeScript |
| Backend runtime | Node.js |
| Backend framework | Express.js |
| API style | REST |
| Data storage | In-memory JavaScript data store |
| Testing | Node.js built-in test runner |
| Package manager | npm |

## Project Structure

```text
Java-Task5-DigitalLibraryManagementSystem/
├── .github/workflows/ci.yml
├── backend/
│   ├── src/
│   │   ├── data/store.js
│   │   ├── routes/
│   │   │   ├── bookRoutes.js
│   │   │   ├── loanRoutes.js
│   │   │   └── userRoutes.js
│   │   └── services/
│   │       ├── bookService.js
│   │       └── loanService.js
│   ├── test/api.test.js
│   ├── seed.js
│   ├── server.js
│   └── package.json
├── frontend/
│   ├── src/app/
│   │   ├── app.component.ts
│   │   ├── app.config.ts
│   │   └── library-api.service.ts
│   ├── src/index.html
│   ├── src/main.ts
│   ├── src/styles.css
│   ├── angular.json
│   └── package.json
├── .gitignore
└── README.md
```

## Prerequisites

- Node.js compatible with the Angular CLI version in `frontend/package.json`
- npm
- Visual Studio Code
- Git

Check the installed versions:

```bash
node -v
npm -v
```

## Run locally

Run the backend and frontend in separate VS Code terminals.

### 1. Start the backend

```bash
cd backend
npm install
npm run dev
```

The API starts at:

```text
http://localhost:5000
```

You can check the root endpoint at `http://localhost:5000/`.

### 2. Start the Angular frontend

In a second terminal:

```bash
cd frontend
npm install
npm start
```

Open:

```text
http://localhost:4200
```

The frontend calls the API at `http://localhost:5000/api`. Keep both processes running while using the application.

## Mock users

The application uses a dropdown to switch between these seeded users. This is a demonstration role selector, not authentication.

| ID | Display name | Role |
|---|---|---|
| U001 | Library Admin | Librarian |
| U002 | Alex Member | Member |
| U003 | Sam Member | Member |

## API endpoints

Base URL: `http://localhost:5000/api`

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/books` | List books; optional `?search=` filters by title or author |
| GET | `/books/:id` | Get one book and its available-copy count |
| GET | `/users` | List mock users |
| POST | `/loans` | Borrow a book using `memberId` and `bookId` |
| GET | `/loans/member/:memberId` | Get a member's active loans |
| GET | `/loans/active?userId=U001` | Get all active loans; librarian role required |
| PATCH | `/loans/:loanId/return` | Return a loan using `actorId` |

### Example: borrow a book

```http
POST /api/loans
Content-Type: application/json
```

```json
{
  "memberId": "U002",
  "bookId": "B001"
}
```

### Example: return a book

```http
PATCH /api/loans/L0001/return
Content-Type: application/json
```

```json
{
  "actorId": "U002"
}
```

## Tests and build

Run backend tests:

```bash
cd backend
npm test
```

Build the Angular frontend:

```bash
cd frontend
npm run build
```

The repository includes a GitHub Actions workflow for backend checks and the frontend build. Check the Actions tab for the latest run result.

## OASIS INFOBYTE Java Development Task 5 — requirement gap

The PDF describes a Java-based web library system using **Java (Servlets/JSP or Spring Boot), MySQL or SQLite, and HTML/CSS**. The requested modules and current status are:

| Task 5 requirement in the PDF | Current project status |
|---|---|
| Admin login | Not implemented; role is selected from a mock-user dropdown |
| Add, edit and delete books | Not implemented; catalogue is seeded in source code |
| View issued books and due dates | Partially implemented through librarian active-loans view |
| Manage registered member accounts | Not implemented; users are fixed mock users |
| Fine management and mark fines paid | Not implemented |
| User registration and login | Not implemented |
| Browse catalogue by category | Category filtering is not implemented |
| Search by title or author | Implemented |
| Issue book and record due date | Implemented; due date is 14 days after borrowing |
| Return book and update availability | Implemented |
| Automatically calculate overdue fines | Not implemented; overdue status is displayed only |
| Advance booking for an issued book | Not implemented |
| Contact/query form stored for admin | Not implemented |
| Required Java + Servlet/JSP or Spring Boot stack and SQL database | Not met by current Angular/Node.js in-memory implementation |

**Do not submit this current version as a fully completed Java Development Task 5.** To align it with the PDF, the implementation needs to be migrated/rebuilt with Java Servlets/JSP or Spring Boot and MySQL/SQLite, and the missing features above need to be added and tested.

## Data and security limitations

- Books, users and loans are stored in process memory.
- Data resets when the backend process restarts.
- The mock-user selector is not a login or authentication system.
- No persistent database, fine ledger, advance-reservation queue or contact-message store is included.
- The last-copy concurrency protection applies to this single-process in-memory implementation; it is not a substitute for database transactions in a multi-instance deployment.

## Submission preparation checklist

- [ ] Confirm the project folder name follows the OIBSIP naming convention.
- [ ] Install dependencies and run the backend.
- [ ] Run the frontend and demonstrate member and librarian workflows.
- [ ] Run backend tests and build the frontend.
- [ ] Add genuine screenshots of the running application to this folder.
- [ ] Record an end-to-end demo video with the required 2-second title card.
- [ ] Post the demo video on LinkedIn, tag Oasis Infobyte and include `#oasisinfobyte`.
- [ ] Complete peer evaluation and submit the OIBSIP repository link using the provided form.

## Author

**Kamal Thirpola**

- GitHub: https://github.com/KamalThirpola
- OIBSIP repository: https://github.com/KamalThirpola/OIBSIP

---

**OASIS INFOBYTE — Java Development | Task 5: Digital Library Management System (current implementation is not yet Java-task compliant)**
