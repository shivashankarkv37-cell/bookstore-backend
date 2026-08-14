# 📚 BookNest Backend

A RESTful backend for **BookNest**, an online bookstore application built using **Spring Boot, Spring Data JPA, MySQL, Spring Security, and JWT authentication**.

The backend provides APIs for book management, user authentication, cart management, order processing, and admin operations.

---

## 🚀 Tech Stack

| Technology      | Purpose                        |
| --------------- | ------------------------------ |
| Java            | Backend programming            |
| Spring Boot     | Application framework          |
| Spring Web      | REST APIs                      |
| Spring Data JPA | Database interaction           |
| Hibernate       | ORM                            |
| MySQL           | Relational database            |
| Spring Security | Authentication & authorization |
| JWT             | Token-based authentication     |
| Maven           | Dependency management & build  |
| Lombok          | Boilerplate reduction          |

---

## ✨ Features

### 🔐 Authentication & Security

* User registration
* User login
* JWT-based authentication
* Password encryption using BCrypt
* Role-based authorization
* Protected REST endpoints
* Custom UserDetails implementation
* JWT authentication filter
* CORS configuration

### 📚 Book Management

* Add books
* View books
* View book details
* Update books
* Delete books
* Book stock management

### 🛒 Cart Management

* Create/manage user carts
* Add books to cart
* Update cart quantities
* Remove cart items
* View cart
* Clear cart
* Stock validation

### 📦 Order Management

* Checkout
* Create orders
* Create order items
* View orders
* View order details
* Stock reduction during checkout
* Order management

### 👨‍💼 Admin Operations

* Admin-specific APIs
* Book management
* Order management
* User-related operations

### ⚠️ Exception Handling

Global exception handling is implemented for cases such as:

* Resource not found
* Empty cart
* Insufficient stock
* Unauthorized access
* Invalid requests

---

## 🏗️ Project Architecture

The backend follows a layered architecture:

```text
Controller
    ↓
Service
    ↓
Repository
    ↓
Entity
    ↓
MySQL Database
```

### Controller Layer

Handles HTTP requests and exposes REST APIs.

```text
controller/
├── AdminController.java
├── AdminOrderController.java
├── AuthController.java
├── BooksController.java
├── CartController.java
├── CartItemsController.java
├── OrderController.java
├── OrderItemsController.java
└── UsersController.java
```

### Service Layer

Contains the application's business logic.

```text
service/
├── AuthService.java
├── BooksService.java
├── CartService.java
├── CartItemsService.java
├── OrderService.java
├── OrderItemsService.java
└── UsersService.java
```

### Repository Layer

Handles database operations using Spring Data JPA.

```text
repository/
├── BooksRepository.java
├── CartRepository.java
├── CartItemsRepository.java
├── OrdersRepository.java
├── OrderItemsRepository.java
└── UsersRepository.java
```

### Entity Layer

Represents the database entities.

```text
entity/
├── Books.java
├── Users.java
├── Cart.java
├── CartItems.java
├── Orders.java
└── OrderItems.java
```

### DTO Layer

Used for controlled request and response data transfer.

```text
dto/
├── AddToCartRequest.java
├── BookRequest.java
├── CartItemResponse.java
├── CartResponse.java
├── CheckoutRequest.java
├── LoginRequest.java
├── LoginResponse.java
├── OrderItemResponse.java
├── OrderResponse.java
├── RegisterRequest.java
└── UpdateCartRequest.java
```

### Security Layer

Handles authentication and JWT security.

```text
security/
├── CustomUserDetails.java
├── CustomUserDetailsService.java
├── JwtAuthenticationFilter.java
└── JwtService.java
```

### Exception Layer

Centralizes application exception handling.

```text
exception/
├── EmptyCartException.java
├── GlobalExceptionHandler.java
├── InsufficientStockException.java
├── ResourceNotFoundException.java
└── UnauthorizedException.java
```

---

## 🗄️ Database

The application uses **MySQL**.

Database name:

```text
bookstore
```

Main tables:

```text
users
books
cart
cart_items
orders
order_items
```

### Entity Relationships

```text
User
 │
 └── Cart
      │
      └── CartItems
             │
             └── Book


User
 │
 └── Orders
       │
       └── OrderItems
              │
              └── Book
```

---

## 🔐 Authentication Flow

BookNest uses JWT-based authentication.

The basic authentication flow is:

```text
Client
   ↓
Login API
   ↓
Spring Security
   ↓
Authentication
   ↓
JWT Token
   ↓
Client
```

For protected requests:

```text
Client
   ↓
Authorization: Bearer <JWT>
   ↓
JwtAuthenticationFilter
   ↓
Validate Token
   ↓
Spring Security
   ↓
Controller
```

Passwords are stored using encrypted password hashes rather than plain-text passwords.

---

## 📡 API Overview

### Authentication

```text
POST /api/auth/register
POST /api/auth/login
```

### Books

```text
GET    /api/books
GET    /api/books/{id}
POST   /api/books
PUT    /api/books/{id}
DELETE /api/books/{id}
```

### Cart

```text
GET    /api/cart
POST   /api/cart/items
PUT    /api/cart/items/{itemId}
DELETE /api/cart/items/{itemId}
DELETE /api/cart
```

### Orders

```text
POST /api/orders
GET  /api/orders
GET  /api/orders/{id}
```

### Admin

Admin-specific endpoints are protected using role-based authorization.

> **Note:** API paths can vary according to the current controller mappings. Refer to the controller classes as the source of truth when integrating the React frontend.

---

## ⚙️ Requirements

Before running the project, install:

* Java 21+
* Maven
* MySQL
* Git

Check Java:

```bash
java -version
```

Check Maven:

```bash
mvn -version
```

Check Git:

```bash
git --version
```

---

## 🛠️ Database Setup

Create the MySQL database:

```sql
CREATE DATABASE bookstore;
```

Configure the database connection in:

```text
src/main/resources/application.properties
```

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bookstore
spring.datasource.username=YOUR_USERNAME
spring.datasource.password=YOUR_PASSWORD
```

Do not commit real database credentials or JWT secrets to GitHub.

For production, use environment variables or a secret-management solution.

---

## ▶️ Running the Application

Clone the repository:

```bash
git clone https://github.com/shivashankarkv37-cell/BookNest.git
```

Navigate into the backend project:

```bash
cd BookNest
```

Run using Maven:

```bash
mvn spring-boot:run
```

Or on Windows using the Maven wrapper:

```bash
mvnw.cmd spring-boot:run
```

The backend will normally start on:

```text
http://localhost:8080
```

The actual port depends on the application's configuration.

---

## 🧪 API Testing

The backend APIs can be tested using:

* Postman
* Insomnia
* Thunder Client

Recommended testing flow:

```text
1. Register User
       ↓
2. Login
       ↓
3. Receive JWT
       ↓
4. Send JWT with protected requests
       ↓
5. Test Books
       ↓
6. Test Cart
       ↓
7. Test Checkout
       ↓
8. Test Orders
       ↓
9. Test Admin APIs
```

---

## 🔄 Frontend Integration

The BookNest backend is designed to work with a React frontend.

Expected architecture:

```text
React Frontend
      │
      │ Axios / HTTP
      ↓
Spring Boot REST API
      │
      ↓
Service Layer
      │
      ↓
Repository Layer
      │
      ↓
MySQL
```

The frontend should never directly access MySQL.

---

## 🔒 Security Notes

For development:

* Use BCrypt for passwords.
* Use JWT for authentication.
* Protect admin endpoints.
* Do not expose database credentials.
* Do not commit JWT secrets.
* Configure CORS for the frontend origin.

For production, move secrets to environment variables and use HTTPS.

---

## 📂 Project Structure

```text
booknest-backend/
│
├── .mvn/
│
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/booknest/booknest_backend/
│   │   │       ├── config/
│   │   │       ├── controller/
│   │   │       ├── dto/
│   │   │       ├── entity/
│   │   │       ├── exception/
│   │   │       ├── repository/
│   │   │       ├── security/
│   │   │       └── service/
│   │   │
│   │   └── resources/
│   │       └── application.properties
│   │
│   └── test/
│
├── .gitignore
├── .gitattributes
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

---

## 🎯 Future Improvements

Possible future enhancements include:

* Product pagination
* Advanced book search
* Book reviews and ratings
* Wishlist
* Image upload using cloud storage
* Payment gateway integration
* Email notifications
* Refresh tokens
* API documentation using Swagger/OpenAPI
* Dockerization
* Cloud deployment
* CI/CD pipeline

---

## 👨‍💻 Author

**Shivashankar KV**

Java Backend Developer | Spring Boot | React | MySQL

---

## 📄 License

This project is intended for educational and portfolio purposes.
