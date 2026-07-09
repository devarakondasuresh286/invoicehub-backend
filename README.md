# InvoiceHub – VAT Invoice Management System

InvoiceHub is a full-stack VAT Invoice Management System developed using Java and Spring Boot. It enables businesses to securely manage customers, invoices, payments, VAT calculations, reports, and user administration through a modern web interface.

---

# Project Highlights

- JWT Authentication & Authorization
- Role-Based Access Control (Admin/User)
- Customer Management (CRUD)
- Invoice Management (CRUD)
- Automatic VAT Calculation
- Payment Management
- Invoice Status Tracking (PAID, PENDING, OVERDUE)
- Dashboard Analytics
- Reports & CSV Export
- PDF Invoice Generation
- Admin User Management
- RESTful API Architecture

---

# Application Screenshots

## Login

![Login](screenshots/signin.png.png)


## Dashboard

![Dashboard](screenshots/dashboard.png.png)


## Customers

![Customers](screenshots/customers.png.png)


## Invoices

![Invoices](screenshots/invoice.png.png)


## Payments

![Payments](screenshots/payment.png.png)


## Reports

![Reports](screenshots/report.png.png)


## Admin Panel

![Admin Panel](screenshots/admin.png.png)


---

# Tech Stack

## Backend

- Java 17
- Spring Boot 3
- Spring Security
- JWT Authentication
- Spring Data JPA (Hibernate)

## Frontend

- HTML5
- CSS3
- JavaScript

## Database

- PostgreSQL

## Tools

- Maven
- Git
- GitHub
- Postman
- IntelliJ IDEA
- VS Code

---

# Project Architecture

```
Browser
      │
HTML / CSS / JavaScript
      │
REST APIs
      │
Spring Boot
      │
Controller
      │
Service
      │
Repository
      │
PostgreSQL
```

---

# Features

## Authentication

- User Registration
- User Login
- JWT Authentication
- BCrypt Password Encryption
- Role-Based Authorization

---

## Customer Management

- Create Customer
- View Customers
- Update Customer
- Delete Customer
- Customer Search

---

## Invoice Management

- Create Invoice
- View Invoices
- Update Invoice
- Delete Invoice
- Automatic VAT Calculation
- Status Management
- PDF Invoice Download

---

## Payment Management

- Record Payments
- Prevent Overpayments
- Auto Update Invoice Status

---

## Reports

- Dashboard Summary
- Monthly Reports
- VAT Reports
- CSV Export

---

## Admin Module

- View Users
- Enable / Disable Users
- Change User Roles
- Delete Users

---

# Folder Structure

```
src
│
├── main
│   ├── java
│   │   └── com.invoicehub
│   │       ├── config
│   │       ├── controller
│   │       ├── dto
│   │       ├── entity
│   │       ├── exception
│   │       ├── repository
│   │       ├── service
│   │       └── InvoiceHubApplication.java
│   │
│   └── resources
│       ├── application.properties
│       └── static
│           ├── css
│           ├── js
│           ├── dashboard.html
│           ├── customers.html
│           ├── invoices.html
│           ├── payments.html
│           ├── reports.html
│           ├── admin.html
│           ├── login.html
│           └── register.html
```

---

# Database

Database: PostgreSQL

Main Tables

- Users
- Customers
- Invoices
- Payments

Hibernate automatically creates and updates database tables.

---

# Installation

## Clone Repository

```bash
git clone https://github.com/devarakondasuresh286/InvoiceHub.git
```

## Navigate

```bash
cd InvoiceHub
```

## Configure PostgreSQL

Update your `application.properties` with your PostgreSQL credentials.

## Run

```bash
mvn spring-boot:run
```

Open

```
http://localhost:8080/login.html
```

---

# REST APIs

The application exposes REST APIs for:

- Authentication
- Customers
- Invoices
- Payments
- Reports
- Dashboard
- Admin

---

# Security

- JWT Authentication
- Spring Security
- BCrypt Password Encryption
- Role-Based Access Control

---

# Future Improvements

- Email Notifications
- Docker Deployment
- Cloud Deployment
- Dashboard Charts
- Excel Export
- Multi-Currency Support

---

# Author

**Suresh Devarakonda**

- GitHub: https://github.com/devarakondasuresh286

---

# License

This project is developed for learning, portfolio, and demonstration purposes.
