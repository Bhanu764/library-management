# Library Management System (Spring Boot + MySQL)

A complete, ready-to-run web application for managing a library: books, members,
and borrow/return tracking, with login-protected access.

## Features
- Secure login (Spring Security, BCrypt-hashed passwords)
- Book management (add / edit / delete / search, tracks total vs available copies)
- Member management (add / edit / delete / search)
- Borrow & return workflow (auto-decrements/increments available copies,
  flags overdue loans after 14 days)
- Dashboard with live stats
- Clean responsive UI (Thymeleaf + plain CSS, no JS framework needed)

## Tech Stack
- Java 17
- Spring Boot 3.3.4 (Web, Data JPA, Security, Thymeleaf, Validation)
- MySQL 8
- Maven

## Prerequisites
1. **Java 17+** installed (`java -version`)
2. **Maven** installed (`mvn -version`) — or use an IDE that bundles it (IntelliJ, Eclipse, VS Code)
3. **MySQL Server** running locally (or remotely)

## Setup Steps

### 1. Create the database (optional — auto-created on first run)
The app is configured to auto-create the `library_db` schema. You only need a MySQL
server running with valid credentials.

### 2. Configure your database credentials
Open `src/main/resources/application.properties` and update:
```properties
spring.datasource.username=root
spring.datasource.password=your_mysql_password
```
Change the URL if your MySQL isn't on `localhost:3306`.

### 3. Build and run
From the project root:
```bash
mvn clean install
mvn spring-boot:run
```
Or run `LibraryManagementApplication.java` directly from your IDE.

### 4. Open the app
Visit **http://localhost:8080**

You'll be redirected to the login page. A default admin account is auto-created
on first startup:
- **Username:** `admin`
- **Password:** `admin123`

> Change this password (or create a new admin user directly in the `users` table
> with a BCrypt-hashed password) before using this in production.

## Project Structure
```
src/main/java/com/library/
  ├── config/SecurityConfig.java        # Spring Security setup
  ├── model/                            # JPA entities (Book, Member, User, BorrowRecord)
  ├── repository/                       # Spring Data JPA repositories
  ├── service/                          # Business logic (borrow/return rules, search)
  └── controller/                       # MVC controllers (routes)
src/main/resources/
  ├── templates/                        # Thymeleaf HTML views
  ├── static/css/style.css              # Styling
  └── application.properties            # DB + app config
```

## How borrowing works
- Each book has `totalCopies` and `availableCopies`.
- Issuing a book decrements `availableCopies`; returning it increments it back.
- Loan period is 14 days (see `BorrowService.LOAN_PERIOD_DAYS`) — loans whose due
  date has passed are automatically flagged `OVERDUE` when the Borrow page loads.

## Extending this project
Ideas for next steps:
- Add a "Librarian" vs "Admin" role distinction in the UI (roles already exist in the `User` model)
- Add fine calculation for overdue books
- Add book cover image uploads
- Add pagination for large book/member lists
- Add REST API endpoints alongside the web UI for a mobile app
