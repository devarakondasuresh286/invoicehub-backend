# InvoiceHub

InvoiceHub is a backend-driven Invoice Management System built with Java and Spring Boot to manage invoices, customers, payments, VAT calculations, reports, and admin operations.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Security + JWT
- Spring Data JPA (Hibernate)
- PostgreSQL
- Maven
- HTML/CSS/JavaScript frontend templates

## Project Structure

```
src/main/java/com/invoicehub
	config/         Security, JWT, seed data
	controller/     REST API controllers
	dto/            Request/response DTOs
	entity/         JPA entities and enums
	exception/      Global exception handling
	repository/     Spring Data repositories
	service/        Business logic layer

src/main/resources
	application.properties
	static/ui/      Frontend files (login/register/app)
```

## Database Configuration

Configured in `src/main/resources/application.properties`:

- Host: `localhost`
- Port: `5432`
- Database: `postgres` (default PostgreSQL database)
- Schema: `invoicehub` (auto-created on startup)
- Username: `postgres`
- Password: `Suresh@123`

## Main Features Implemented

- Authentication
	- `POST /api/auth/register`
	- `POST /api/auth/login`
	- JWT-based stateless security
- Invoice Management
	- CRUD APIs with VAT auto-calculation
	- Status tracking (`PAID`, `PENDING`, `OVERDUE`)
	- Overdue auto-refresh by due date
- Customer Management
	- CRUD APIs for customer and VAT profile
- Payment Management
	- Record payments against invoices
	- Prevent overpayment
	- Auto-update invoice status after payment
- Dashboard and Reports
	- Dashboard summary API
	- Monthly breakdown API
	- CSV export API
- Admin Management
	- List users
	- Toggle user active/inactive
	- Delete users

## Frontend

Frontend templates are available in both:

- `ui/` (editable source templates)
- `src/main/resources/static/ui/` (served by Spring Boot)

Pages:

- `/ui/login.html`
- `/ui/register.html`
- `/ui/app.html`

## Seeded Demo Data

Users:

- Admin: `admin@invoicehub.app` / `Admin@123`
- User: `demo@invoicehub.app` / `User@123`

Sample customers, invoices, and payments are auto-seeded on first run.

## Run Instructions

1. Ensure PostgreSQL is running (no manual database creation required).
2. Run the application:

```bash
mvn spring-boot:run
```

3. Open:

- `http://localhost:8080/ui/login.html`

## API Examples

- `GET /api/invoices`
- `POST /api/invoices`
- `GET /api/customers`
- `POST /api/payments`
- `GET /api/reports/dashboard`
- `GET /api/reports/monthly`
- `GET /api/reports/export`

## Notes

- CORS is enabled for local development.
- Passwords are encrypted with BCrypt.
- Validation and global exception handling return consistent error payloads.
