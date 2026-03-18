# EviHash - Digital Evidence Integrity Verification System

## 📋 Project Overview

EviHash is a web-based Digital Evidence Integrity Verification System that ensures file authenticity using SHA-256 cryptographic hashing. The system generates a unique digital fingerprint for every uploaded file and stores it securely. During verification, the file's hash is regenerated and compared to detect tampering.

**Developed by:** Mauli Prakash Karande (Roll No: 25426)  
**Institution:** Sinhgad Institute of Management, Pune  
**Course:** MCA - I SEM - I  
**Academic Year:** 2025-2026

---

## 🚀 Features

### Admin Module
- Dashboard with statistics
- Case Handler management (Create, View, Edit, Delete)
- FAQ management for AI chatbot
- View all FIRs, Evidence, and Verification logs

### Case Handler Module
- Dashboard with personal statistics
- FIR management (Create, View, Edit, Update Status)
- Add Suspects and Victims to FIR
- Upload digital evidence with automatic SHA-256 hash generation
- Verify evidence integrity
- AI-powered FAQ chatbot assistance

### Security Features
- Strong password policy (8+ chars, uppercase, lowercase, digit, special character)
- Role-based access control (Admin / Case Handler)
- Encrypted password storage using BCrypt
- Session management

---

## 🛠️ Technology Stack

- **Backend:** Java 17, Spring Boot 3.2.0
- **Frontend:** Thymeleaf, HTML5, CSS3, JavaScript
- **Database:** H2 (Development) / MySQL (Production)
- **Security:** Spring Security 6
- **Build Tool:** Maven

---

## 📦 Prerequisites

1. **Java 17 or higher**
   - Download: https://adoptium.net/
   - Verify: `java -version`

2. **Maven 3.8+**
   - Download: https://maven.apache.org/download.cgi
   - Verify: `mvn -version`

3. **MySQL (Optional - for production)**
   - Download: https://dev.mysql.com/downloads/
   - Create database: `CREATE DATABASE evihash_db;`

---

## 🏃 How to Run

### Option 1: Using Maven (Recommended)

```bash
# Navigate to project directory
cd evihash

# Run the application
mvn spring-boot:run
```

### Option 2: Using JAR file

```bash
# Build the project
mvn clean package -DskipTests

# Run the JAR
java -jar target/evihash-1.0.0.jar
```

### Option 3: Using IDE (IntelliJ IDEA / Eclipse)

1. Import the project as Maven project
2. Wait for dependencies to download
3. Run `EviHashApplication.java`

---

## 🌐 Access the Application

Once running, open your browser and go to:

```
http://localhost:8080
```

### Default Admin Credentials
| Field | Value |
|-------|-------|
| **Username** | `admin` |
| **Password** | `Mauli$123` |

### H2 Database Console (Development)
```
http://localhost:8080/h2-console
```
- JDBC URL: `jdbc:h2:file:./evihash_db`
- Username: `sa`
- Password: (empty)

---

## 📁 Project Structure

```
evihash/
├── pom.xml                          # Maven configuration
├── src/
│   └── main/
│       ├── java/com/evihash/
│       │   ├── EviHashApplication.java
│       │   ├── config/              # Security, User details
│       │   ├── controller/          # Web controllers
│       │   ├── entity/              # JPA entities
│       │   ├── repository/          # Data repositories
│       │   ├── service/             # Business logic
│       │   ├── util/                # Hash & File utilities
│       │   └── validator/           # Password validator
│       └── resources/
│           ├── application.properties
│           ├── static/
│           │   ├── css/style.css
│           │   └── js/app.js
│           └── templates/           # Thymeleaf templates
│               ├── admin/
│               ├── handler/
│               └── fragments/
└── uploads/                         # Evidence storage directory
```

---

## 🔐 Password Requirements

All passwords must meet these requirements:
- Minimum 8 characters
- At least one uppercase letter (A-Z)
- At least one lowercase letter (a-z)
- At least one digit (0-9)
- At least one special character (!@#$%^&*)

---

## 📊 Database Tables

| Table | Description |
|-------|-------------|
| `admin` | System administrators |
| `case_handler` | Officers managing cases |
| `fir` | First Information Reports |
| `suspect` | Accused persons |
| `victim` | Complainants |
| `evidence` | Digital evidence with SHA-256 hash |
| `verification_log` | Verification audit trail |
| `faq` | Chatbot FAQ database |

---

## 🔄 Switching to MySQL (Production)

Edit `src/main/resources/application.properties`:

```properties
# Comment out H2 configuration
# spring.datasource.url=jdbc:h2:file:./evihash_db
# ...

# Uncomment MySQL configuration
spring.datasource.url=jdbc:mysql://localhost:3306/evihash_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQL8Dialect
```

---

## 📝 Usage Guide

### Creating a Case Handler (Admin)
1. Login as Admin
2. Go to "Case Handlers" → "Add Handler"
3. Fill in details with a strong password
4. Save

### Creating a FIR (Case Handler)
1. Login as Case Handler
2. Go to "Create New FIR"
3. Fill in crime details, suspect, and victim information
4. Submit

### Uploading Evidence
1. Open a FIR
2. Click "Upload Evidence"
3. Select file (image, video, audio, or document)
4. System auto-generates SHA-256 hash

### Verifying Evidence
1. Go to evidence details
2. Click "Verify Evidence"
3. Upload the same file
4. View verification result (Authentic/Tampered)

---

## 🤖 AI Chatbot

The system includes an FAQ-based chatbot to help users. Admin can manage FAQs from the admin panel.

---

## 📞 Support

For issues or questions, contact:
- **Developer:** Mauli Prakash Karande
- **Guide:** Dr. Milind Godase

---

## 📄 License

This project is developed for academic purposes as part of MCA curriculum at Savitribai Phule Pune University.

---

**EviHash © 2025-2026 | Digital Evidence Integrity Verification System**
"# EviHash" 
