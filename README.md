# Library Management System

A full-featured library backend built with **Java 17 + Spring Boot 3**. Handles books, members, borrowing, overdue tracking, fine calculation, and a waitlist queue — all real business logic you'd find in a production system.

## Tech Stack
- Java 17
- Spring Boot 3.2
- Spring Data JPA
- Spring Validation
- H2 Database (dev) — swap with PostgreSQL for prod
- Lombok
- JUnit 5

## Setup

```bash
./mvnw spring-boot:run
```

- API: http://localhost:8080
- Swagger docs: http://localhost:8080/swagger-ui.html
- H2 console: http://localhost:8080/h2-console

The app auto-seeds **6 books** and **3 members** on first run.

---

## API Endpoints

### Books
| Method | Route | Description |
|--------|-------|-------------|
| GET | `/api/books` | List all books |
| GET | `/api/books/{id}` | Get book by ID |
| GET | `/api/books/isbn/{isbn}` | Get book by ISBN |
| GET | `/api/books/search?q=` | Search by title, author, or ISBN |
| GET | `/api/books/available` | List books with available copies |
| GET | `/api/books/genre/{genre}` | Filter by genre |
| POST | `/api/books` | Add a new book |
| PUT | `/api/books/{id}` | Update a book |
| DELETE | `/api/books/{id}` | Remove a book |

### Members
| Method | Route | Description |
|--------|-------|-------------|
| GET | `/api/members` | List all members |
| GET | `/api/members/{id}` | Get member by ID |
| GET | `/api/members/search?name=` | Search by name |
| GET | `/api/members/{id}/loans` | All loans for a member |
| GET | `/api/members/{id}/summary` | Stats: active loans, fines, status |
| POST | `/api/members` | Register a new member |
| PUT | `/api/members/{id}` | Update member info |
| PATCH | `/api/members/{id}/suspend` | Suspend a member |
| PATCH | `/api/members/{id}/activate` | Reactivate a member |

### Loans & Returns
| Method | Route | Description |
|--------|-------|-------------|
| POST | `/api/borrow/{memberId}/{bookId}` | Borrow a book |
| POST | `/api/return/{loanId}` | Return a book (calculates fine if overdue) |
| POST | `/api/loans/{loanId}/pay-fine` | Pay overdue fine |
| GET | `/api/loans/overdue` | List all overdue loans |
| POST | `/api/loans/sync-overdue` | Mark active loans as OVERDUE if past due |

### Waitlist
| Method | Route | Description |
|--------|-------|-------------|
| GET | `/api/waitlist/{bookId}` | See waitlist for a book |
| POST | `/api/waitlist/{bookId}/join/{memberId}` | Join the waitlist |
| DELETE | `/api/waitlist/{bookId}/leave/{memberId}` | Leave the waitlist |

### Dashboard
| Method | Route | Description |
|--------|-------|-------------|
| GET | `/api/dashboard` | Total books, members, active/overdue loans |

---

## Business Rules

- Members can borrow up to **5 books** at a time
- Loan period is **14 days**
- Overdue fine is **$0.50 per day**
- Members with **unpaid fines** cannot borrow new books
- **Suspended** members cannot borrow books
- When a book is returned, the first person on the **waitlist is notified**
- Custom aliases in the waitlist are reordered automatically when someone leaves

---

## Example Usage

```bash
# Register a member
curl -X POST http://localhost:8080/api/members \
  -H "Content-Type: application/json" \
  -d '{"name": "Juan Cruz", "email": "juan@example.com", "phone": "555-9999"}'

# Add a book
curl -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{"title": "Effective Java", "author": "Joshua Bloch", "isbn": "978-0134685991", "genre": "Programming", "publishedYear": 2018, "totalCopies": 2}'

# Borrow a book (member 1 borrows book 1)
curl -X POST http://localhost:8080/api/borrow/1/1

# Return it
curl -X POST http://localhost:8080/api/return/1

# Check dashboard
curl http://localhost:8080/api/dashboard
```

## Running Tests

```bash
./mvnw test
```
