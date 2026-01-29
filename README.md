# 🎟️ Event Ticketing System

A full-featured, scalable **Event Ticketing System** built using **Spring Boot**, inspired by platforms like **Eventbrite**.  
This application supports multiple user roles, secure payments, real-time ticket inventory management, and automated ticket generation.

---

## 📌 Problem Statement

The goal of this project is to build a **production-ready, multi-tenant event ticketing platform** where:

- **Organizers** can create, manage, and publish events
- **Users** can browse events and securely purchase tickets
- **Admins** can oversee the entire platform

The system ensures **data consistency**, **secure financial transactions**, and **real-time ticket availability**, preventing overselling even under high concurrency.

Upon a successful purchase, the system generates a **unique PDF ticket with a QR code** and automatically emails it to the buyer.

---

## 🚀 Key Features

### 👤 User
- User registration & authentication
- Browse and search events
- Secure ticket purchase via Stripe
- View purchased tickets
- Download PDF ticket with QR code

### 🎤 Organizer
- Organizer registration & login
- Create and manage events
- Set ticket price, quantity, venue, and schedule
- Track ticket sales
- View attendee list

### 🛠️ Admin
- Manage users and organizers
- Monitor platform activity
- Event moderation and oversight

### 💳 Payments & Tickets
- Secure payment processing using **Stripe**
- Webhook-based payment confirmation
- Real-time ticket inventory management
- Automatic PDF ticket generation
- QR code generation for ticket validation
- Email delivery of tickets

---

## 🧠 Expected Learnings & Concepts Covered

- Integrating **Stripe Payment Gateway**
- Handling **webhooks** from third-party services
- **Transactional integrity** (payment → ticket creation flow)
- Preventing ticket overselling using database-level locking
- Generating **PDFs and QR codes** on the server
- Role-based access control (RBAC)
- Secure backend architecture
- Designing scalable REST APIs
- Building real-world backend systems

---

## 🛠️ Tech Stack

### Backend
- **Java 21**
- **Spring Boot**
- Spring MVC
- Spring Data JPA (Hibernate)
- Spring Security (JWT-based authentication)

### Database
- **Postgres**
- JPA/Hibernate ORM

### Payments
- **Stripe API**
- Stripe Webhooks

### File & Ticket Generation
- PDF generation (iText / OpenPDF)
- QR code generation (ZXing)

### Email
- Java Mail Sender (Mailtrap)

### Build & Tools
- Maven
- Git & GitHub
- Postman (API testing)



