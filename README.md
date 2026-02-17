# 🚗 Car Rental Service – Spring Boot Backend

A production-ready backend application for managing cars and bookings in a car rental platform.  
Built using **Spring Boot** following clean architecture principles, validations, pagination, logging, exception handling, and unit testing.  
This project reflects **industry-level backend development**, not just basic CRUD APIs.

---

## ✨ Key Highlights
- Clean layered architecture (Controller → Service → Repository)  
- DTO-based request/response handling  
- Pagination & filtering support  
- Centralized exception handling  
- Structured API responses  
- SLF4J logging  
- Unit testing across layers  
- Ready for future scalability & cloud deployment  

---

## 🛠 Tech Stack
- Java 17  
- Spring Boot  
- Spring Data JPA (Hibernate)  
- H2 / MySQL  
- ModelMapper  
- Lombok  
- JUnit 5 & Mockito  
- Maven  
- Postman (API testing)  

---

## 📌 Core Features

### 🚘 Car Management
- Add new cars  
- Update car details  
- Fetch cars with pagination  
- Filter cars by type  
- Soft delete (disable car instead of hard delete)  
- Fetch only active cars  

### 📅 Booking Management
- Create bookings for available cars  
- Calculate booking cost based on rental duration  
- Fetch booking by ID  
- Paginated booking listing  
- Filter bookings by status  
- Cancel bookings (status-based update)  

---

## 🔗 API Endpoints

**Base URL:** `http://localhost:5055/api/v1`

### Car APIs
| Method | Endpoint           | Description                  |
|--------|------------------|-----------------------------|
| POST   | /cars             | Create a new car            |
| GET    | /cars             | Get all active cars (pagination) |
| GET    | /cars/{id}        | Get car by ID               |
| GET    | /cars/type/{type} | Get cars by type            |
| PUT    | /cars/{id}        | Update car                  |
| DELETE | /cars/{id}        | Disable car (soft delete)   |

### Booking APIs
| Method | Endpoint                 | Description               |
|--------|--------------------------|---------------------------|
| POST   | /bookings                | Create booking            |
| GET    | /bookings/{id}           | Get booking by ID         |
| GET    | /bookings                | Get all bookings (pagination) |
| GET    | /bookings/status/{status}| Get bookings by status    |
| PUT    | /bookings/{id}/cancel    | Cancel booking            |

---

## 🧪 Testing
- Unit tests written using **JUnit 5 & Mockito**  
- Tests cover:  
  - Service layer business logic  
  - Repository interactions  
  - DTO mappings  
- APIs manually tested using Postman  
- Logging verified during API execution  

---

## 📜 Logging
- **SLF4J** used across service and controller layers  
- Logs include:  
  - Request lifecycle  
  - Business events  
  - Error tracking  
- Designed for easy integration with centralized log systems later  

---

## 🧠 What I Learned
- Designing clean and scalable backend architecture  
- Writing testable business logic  
- Handling exceptions globally  
- Pagination & filtering using Spring Data  
- Structuring real-world REST APIs  
- Logging best practices  
- Thinking beyond CRUD (soft delete, status handling)  

---

## 🚀 Future Improvements
- ✅ Spring Security (JWT-based authentication & authorization)  
- ✅ Auditing (createdBy, createdAt, modifiedAt)  
- ✅ Role-based access control (Admin / User)  
- ✅ Swagger / OpenAPI documentation  
- ✅ Docker containerization  
- ✅ AWS deployment (EC2 / RDS)  
- ✅ CI/CD pipeline (GitHub Actions)  
- ✅ Redis caching  
- ✅ Integration tests  

---

