# Smart Campus Complaint Management System

An Agile-based platform where students submit and track campus complaints and administrators manage them.
Group project – *Agile Software Development* (Ishika Gupta, Khushi Yadav, Udita Kalra).

**Stack:** Java 21 · Spring Boot 3.3 · MySQL · HTML/CSS/JavaScript · JUnit 5 · Maven · Git

## Run it

Prerequisites: JDK 17+, Maven 3.9+, and (for the real setup) MySQL 8.

```bash
# Option A – MySQL (default). Database is created automatically.
export DB_USERNAME=root DB_PASSWORD=your_password      
mvn spring-boot:run

# Option B – no MySQL needed (in-memory H2, data lost on restart)
mvn spring-boot:run -Dspring-boot.run.profiles=h2
```

Open <http://localhost:8080>.

| Role    | How to log in |
|---------|---------------|
| Student | Use the **Register** tab, then log in with your email |
| Admin   | **Admin** tab – default `admin` / `admin123` (change with `ADMIN_USERNAME` / `ADMIN_PASSWORD`) |

## Run the tests
```bash
mvn test          # JUnit 5, uses in-memory H2 – no MySQL required
```
Tests follow the deck's list: complaint creation, status changes, student registration, retrieval,
validation, service-layer logic, plus API integration tests.

## Features (V1)
* **Student:** register / login, submit complaint (category, location, description), complaint history, status tracking, admin remarks.
* **Complaint:** 5 categories, timestamps, lifecycle `Submitted → In Progress → Resolved` (forward only).
* **Admin:** dashboard metrics (Total / Submitted / In Progress / Resolved), filter by category & status, update status with remarks.

## Added in V2
* Admin keyword search and sorting (newest, oldest, most urgent).
* Priority levels (Low, Medium, Urgent): chosen by the student, adjustable by the admin.
* Status history timeline for students and admins.
* Dashboard charts by category and priority.

## REST API
| Method | Path | Who | Purpose |
|---|---|---|---|
| POST | `/api/students/register` | public | Register student |
| POST | `/api/auth/student/login`, `/api/auth/admin/login` | public | Returns a bearer token |
| POST | `/api/auth/logout` | public | Invalidate token |
| GET | `/api/meta/categories`, `/api/meta/statuses` | public | Lookup lists |
| POST | `/api/complaints` | student | Submit complaint |
| GET | `/api/complaints/mine`, `/api/complaints/{id}` | student | Own history / detail |
| GET | `/api/admin/complaints?category=&status=` | admin | List + filter |
| PATCH | `/api/admin/complaints/{id}/status` | admin | Body `{"status":"IN_PROGRESS","remarks":"..."}` |
| PATCH | `/api/admin/complaints/{id}/priority` | admin | Body `{"priority":"URGENT"}` |
| GET | `/api/complaints/{id}/history`, `/api/admin/complaints/{id}/history` | student / admin | Status timeline |
| GET | `/api/admin/stats` | admin | Dashboard numbers |

Send the token as `Authorization: Bearer <token>`.

## Project layout
```
src/main/java/com/smartcampus/complaint
 ├─ model/       Student, Admin, Complaint, Category, Status
 ├─ repository/  Spring Data JPA repositories
 ├─ service/     StudentService, AdminService, ComplaintService (business rules)
 ├─ controller/  REST controllers (+ MetaController)
 ├─ security/    token sessions + role interceptor
 ├─ dto/ exception/ config/
src/main/resources/static   index.html, student.html, admin.html, css/, js/
src/test/java               JUnit 5 tests
docs/schema.sql             reference MySQL schema
```

## Sprint mapping (from the project plan)
| Sprint | Scope | Where in the code |
|---|---|---|
| 1 | Project setup + Student module | `pom.xml`, `Student*`, `AuthController`, `index.html` |
| 2 | Complaint submission + tracking | `Complaint*`, `ComplaintService`, `ComplaintController`, `student.html` |
| 3 | Admin dashboard + status management | `AdminController`, `Status`, `admin.html` |
| 4 | Testing + integration + improvements | `src/test`, `ComplaintApiIntegrationTest` |

## Suggested Git workflow
```bash
git init && git add . && git commit -m "Initial project setup"
git checkout -b feature/student-module      # one feature branch per backlog item
# red -> green -> refactor, commit small, open a pull request into main
```

## Known V1 limitations
Sessions are in memory (lost on restart); no password reset; no email notifications; no file attachments.

## File Structure

```
smart-campus-complaint-system
├─ README.md
├─ docs
│  └─ schema.sql
├─ pom.xml
└─ src
   ├─ main
   │  ├─ java
   │  │  └─ com
   │  │     └─ smartcampus
   │  │        └─ complaint
   │  │           ├─ SmartCampusApplication.java
   │  │           ├─ config
   │  │           │  ├─ DataInitializer.java
   │  │           │  └─ WebConfig.java
   │  │           ├─ controller
   │  │           │  ├─ AdminController.java
   │  │           │  ├─ AuthController.java
   │  │           │  ├─ ComplaintController.java
   │  │           │  ├─ MetaController.java
   │  │           │  └─ StudentController.java
   │  │           ├─ dto
   │  │           │  ├─ ComplaintRequest.java
   │  │           │  ├─ ComplaintResponse.java
   │  │           │  ├─ LoginRequest.java
   │  │           │  ├─ LoginResponse.java
   │  │           │  ├─ RegisterRequest.java
   │  │           │  ├─ StatsResponse.java
   │  │           │  ├─ StatusUpdateRequest.java
   │  │           │  └─ StudentResponse.java
   │  │           ├─ exception
   │  │           │  ├─ AccessDeniedException.java
   │  │           │  ├─ AuthenticationFailedException.java
   │  │           │  ├─ DuplicateResourceException.java
   │  │           │  ├─ GlobalExceptionHandler.java
   │  │           │  ├─ InvalidOperationException.java
   │  │           │  └─ ResourceNotFoundException.java
   │  │           ├─ model
   │  │           │  ├─ Admin.java
   │  │           │  ├─ Category.java
   │  │           │  ├─ Complaint.java
   │  │           │  ├─ Status.java
   │  │           │  └─ Student.java
   │  │           ├─ repository
   │  │           │  ├─ AdminRepository.java
   │  │           │  ├─ ComplaintRepository.java
   │  │           │  └─ StudentRepository.java
   │  │           ├─ security
   │  │           │  ├─ AuthInterceptor.java
   │  │           │  └─ AuthService.java
   │  │           └─ service
   │  │              ├─ AdminService.java
   │  │              ├─ ComplaintService.java
   │  │              └─ StudentService.java
   │  └─ resources
   │     ├─ application-h2.properties
   │     ├─ application.properties
   │     └─ static
   │        ├─ admin.html
   │        ├─ css
   │        │  └─ style.css
   │        ├─ index.html
   │        ├─ js
   │        │  └─ app.js
   │        └─ student.html
   └─ test
      ├─ java
      │  └─ com
      │     └─ smartcampus
      │        └─ complaint
      │           ├─ controller
      │           │  └─ ComplaintApiIntegrationTest.java
      │           ├─ model
      │           │  ├─ ComplaintTest.java
      │           │  └─ StatusTest.java
      │           └─ service
      │              ├─ ComplaintServiceTest.java
      │              └─ StudentServiceTest.java
      └─ resources
         └─ application.properties

```