Now let me fetch the project structure in more detail:Based on my analysis of the repository, here's a **deep explanation** of the Movie Ticket Booking Java Full Stack Project:

---

## 📋 **Project Overview**

This is a **Spring Boot-based movie ticket booking application** featuring an integrated seat selection mechanism. It's a full-stack Java project combining backend services with a Thymeleaf-based frontend.

**Repository Details:**
- **Owner:** vazhmuni17
- **Created:** May 12, 2026
- **Visibility:** Public
- **Language:** Java
- **Build Tool:** Maven

---

## 🏗️ **Technology Stack**

### **Backend Framework:**
- **Spring Boot 2.5.4** - Web framework for building REST APIs
- **Java 11** - Programming language
- **Maven** - Dependency management and build automation

### **Core Dependencies:**

| Component | Purpose |
|-----------|---------|
| **Spring Data JPA** | Database ORM and repository layer |
| **Spring Security** | Authentication & authorization |
| **Spring Boot Mail** | Email notifications |
| **Spring Boot WebSocket** | Real-time communication (seat updates, notifications) |
| **Spring Boot ActiveMQ** | Message queuing for asynchronous tasks |
| **JWT (jjwt 0.9.1)** | Stateless authentication with JSON Web Tokens |
| **Razorpay SDK 1.4.3** | Payment gateway integration |
| **MySQL Driver** | Relational database connectivity |
| **Thymeleaf** | Server-side template engine for HTML rendering |
| **Spring Boot DevTools** | Development productivity (auto-reload) |
| **Lombok** | Reduces boilerplate code (getters, setters, constructors) |

---

## 🎯 **Key Features** (Inferred from Dependencies)

### **1. Authentication & Security**
- User login/registration with JWT tokens
- Role-based access control (Spring Security)
- Stateless session management

### **2. Seat Selection & Booking**
- Movie seat reservation system with real-time updates
- Likely uses WebSocket for live seat availability
- Transaction-based booking to prevent double-bookings

### **3. Payment Processing**
- Razorpay integration for secure payment handling
- Support for multiple payment methods

### **4. Email Notifications**
- Booking confirmations
- Payment receipts
- Event updates

### **5. Real-Time Features**
- WebSocket for live seat updates
- ActiveMQ for background processing (booking confirmations, email sending)

### **6. Database Persistence**
- MySQL database
- JPA entities for:
  - Users
  - Movies
  - Shows/Showtimes
  - Seats & Bookings
  - Payments

---

## 📁 **Project Structure**

```
Movie-tricket-booking-Java-Full-Stack-Project/
├── pom.xml                 # Maven configuration (main)
├── mvnw                    # Maven wrapper (Linux/Mac)
├── mvnw.cmd               # Maven wrapper (Windows)
├── README.md              # Project documentation
├── .gitignore             # Git ignore rules
├── src/
│   ├── main/
│   │   ├── java/          # Java source code
│   │   └── resources/     # Application configs, templates
│   └── test/              # Unit tests
├── target/                # Compiled output (excluded from Git)
└── bin/                   # Compiled classes
```

---

## ⚙️ **Build & Deployment**

**Maven Commands:**
```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run

# Run tests
mvn test
```

**Requirements:**
- Java 11 JDK
- MySQL database server
- Maven 3.6+

---

## 🚀 **Setup Instructions**

1. **Clone the repository:**
   ```bash
   git clone https://github.com/vazhmuni17/Movie-tricket-booking-Java-Full-Stack-Project.git
   cd Movie-tricket-booking-Java-Full-Stack-Project
   ```

2. **Update JPA Configuration:**
   - Locate `src/main/resources/application.properties` (or `.yml`)
   - Update database connection details:
     ```properties
     spring.datasource.url=jdbc:mysql://localhost:3306/movie_booking
     spring.datasource.username=your_username
     spring.datasource.password=your_password
     spring.jpa.hibernate.ddl-auto=update
     ```

3. **Install dependencies:**
   ```bash
   mvn install
   ```

4. **Run the application:**
   ```bash
   mvn spring-boot:run
   ```

5. **Access the application:**
   - Default URL: `http://localhost:8080`

---

## 🔒 **Security Considerations**

- ✅ JWT for stateless authentication
- ✅ Spring Security for access control
- ✅ Razorpay PCI compliance for payments
- ⚠️ Ensure `application.properties` contains secure, environment-specific configs (not in Git)

---

## 📊 **Typical Use Cases**

1. **User Registration/Login** → JWT token issued
2. **Browse Movies & Shows** → Query database for available showtimes
3. **Select Seats** → Real-time seat availability via WebSocket
4. **Complete Payment** → Razorpay integration
5. **Confirmation** → Email sent via SMTP
6. **Booking Stored** → Persisted in MySQL with JPA

---

## 🎓 **Learning Value**

This project demonstrates:
- Full-stack Spring Boot development
- JWT-based authentication
- JPA/Hibernate ORM patterns
- WebSocket real-time communication
- Message queue async processing
- Payment gateway integration
- MVC pattern with Thymeleaf templates

This is an excellent portfolio project for Java developers! Would you like me to explore specific components or provide more details on any particular feature?

