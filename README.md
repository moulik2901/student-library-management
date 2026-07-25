# 📚 Student Library Management System

A backend application built using **Java, Spring Boot, Spring Data JPA, Hibernate, and MySQL** to manage library operations efficiently. The system allows administrators to manage books and students while enabling students to borrow and return books.

---

## 🚀 Features

### 👨‍💼 Admin
- Add new books
- Update book details
- Delete books
- View all books
- Register students
- View registered students
- Issue books
- Receive returned books

### 👨‍🎓 Student
- View available books
- Borrow books
- Return books
- View borrowed books
- Search books by title or author

---

## 🛠️ Tech Stack

- Java 21
- Spring Boot
- Spring Data JPA
- Hibernate
- MySQL
- Maven
- REST APIs

---

## 📂 Project Structure

```
src
├── controller
├── service
├── repository
├── entity
├── dto
├── exception
├── config
└── resources
```

---

## 🗄️ Database

Database: **MySQL**

Example tables:

- Student
- Book
- IssueRecord

Relationships:

- One Student → Many Issued Books
- One Book → Many Issue Records

---

## ⚙️ Installation

### Clone the repository

```bash
git clone https://github.com/moulik2901/student-library-management.git
```

### Navigate into the project

```bash
cd student-library-management
```

### Configure MySQL

Update the database configuration inside:

```
src/main/resources/application.properties
```

Example:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/librarydb
spring.datasource.username=root
spring.datasource.password=your_password

spring.jpa.hibernate.ddl-auto=update
```

### Run the application

```bash
mvn spring-boot:run
```

---

## 📌 API Endpoints

### Student APIs

| Method | Endpoint | Description |
|---------|----------|-------------|
| POST | /students | Register Student |
| GET | /students | Get All Students |
| GET | /students/{id} | Get Student |
| DELETE | /students/{id} | Delete Student |

### Book APIs

| Method | Endpoint | Description |
|---------|----------|-------------|
| POST | /books | Add Book |
| GET | /books | Get All Books |
| PUT | /books/{id} | Update Book |
| DELETE | /books/{id} | Delete Book |

### Library APIs

| Method | Endpoint | Description |
|---------|----------|-------------|
| POST | /books/issue | Issue Book |
| POST | /books/return | Return Book |

---

## 📸 Screenshots

Add screenshots here.

Example:

```
screenshots/
├── home.png
├── api.png
├── database.png
```

---

## 📖 Future Improvements

- JWT Authentication
- Role Based Authorization
- Email Notifications
- Fine Calculation
- Book Reservation
- Swagger Documentation
- Docker Support

---

## 👨‍💻 Author

**Moulik Pednekar**

GitHub: https://github.com/moulik2901

---

## ⭐ If you found this project useful

Please consider giving it a ⭐ on GitHub.
