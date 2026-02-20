# University Course Management System

A comprehensive Spring Boot application for managing university academic operations including student enrollment, course scheduling, grade management, and departmental organization.

## Project Overview

This system provides role-based access control where:
- **Administrators** can manage all aspects of the system
- **Professors** can manage their courses and grade students
- **Students** can enroll in courses and track their academic progress

## Features

### Core Features
- ✅ Complete CRUD operations for all entities (Student, Course, Enrollment, Department, Professor, User)
- ✅ Business logic for GPA calculations
- ✅ Course capacity management and validation
- ✅ Enrollment validation (duplicate prevention, capacity checks)
- ✅ Advanced filtering and searching capabilities
- ✅ Role-based authentication and authorization with JWT
- ✅ Comprehensive validation and error handling
- ✅ Student transcripts generation
- ✅ Course rosters
- ✅ Academic performance analytics (Dean's List, Academic Probation)
- ✅ Department statistics

### Entities

1. **Student** - Stores student information and academic standing
2. **Course** - Manages course catalog and scheduling information
3. **Enrollment** - Links students to courses and tracks grades
4. **Department** - Organizes academic departments
5. **Professor** - Stores professor information and assignments
6. **User** - Manages authentication and authorization

## Technology Stack

- **Framework**: Spring Boot 3.2.0
- **Database**: MySQL 8.0
- **ORM**: Spring Data JPA / Hibernate
- **Security**: Spring Security with JWT
- **Validation**: Jakarta Bean Validation
- **Testing**: JUnit 5, Mockito
- **Build Tool**: Maven
- **Documentation**: Swagger/OpenAPI

## System Architecture

### Architecture Overview

The application follows a **layered architecture** pattern with clear separation of concerns:

```
┌─────────────────────────────────────────────────────────┐
│                    Presentation Layer                    │
│              (REST Controllers)                           │
│  - AuthController, StudentController, CourseController   │
│  - EnrollmentController, DepartmentController, etc.      │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                     Service Layer                        │
│              (Business Logic)                             │
│  - StudentService, CourseService, EnrollmentService      │
│  - DepartmentService, ProfessorService, AuthService      │
│  - TranscriptService                                     │
│  - GPA Calculation, Enrollment Validation, etc.         │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                    Repository Layer                      │
│              (Data Access)                               │
│  - JPA Repositories with custom queries                 │
│  - StudentRepository, CourseRepository, etc.            │
└─────────────────────────────────────────────────────────┘
                          ↓
┌─────────────────────────────────────────────────────────┐
│                    Database Layer                        │
│              (MySQL Database)                            │
│  - 6 main tables with relationships                      │
└─────────────────────────────────────────────────────────┘
```

### Key Components

1. **Controllers (REST API Layer)**
   - Handle HTTP requests and responses
   - Validate input using DTOs
   - Return appropriate HTTP status codes
   - Apply role-based security

2. **Services (Business Logic Layer)**
   - Contain core business logic
   - Implement calculations (GPA, statistics)
   - Handle validation and business rules
   - Coordinate between repositories

3. **Repositories (Data Access Layer)**
   - Abstract database operations
   - Provide custom queries for filtering/searching
   - Handle entity relationships

4. **Entities (Domain Model)**
   - Represent database tables
   - Define relationships (One-to-Many, Many-to-One, Many-to-Many)
   - Include validation annotations

5. **DTOs (Data Transfer Objects)**
   - Separate API contracts from entities
   - Request DTOs for input validation
   - Response DTOs for formatted output

6. **Security Layer**
   - JWT-based authentication
   - Role-based authorization (ADMIN, PROFESSOR, STUDENT)
   - Password encryption with BCrypt

7. **Exception Handling**
   - Custom exceptions for business errors
   - Global exception handler
   - Proper HTTP status codes

### Data Flow

1. **Request Flow**: Client → Controller → Service → Repository → Database
2. **Response Flow**: Database → Repository → Service → Controller → Client
3. **Authentication Flow**: Login → JWT Generation → Token Validation → Authorization

### Business Logic Highlights

- **GPA Calculation**: Automatically recalculated when grades are posted
- **Enrollment Validation**: Prevents duplicates and checks capacity
- **Course Capacity Management**: Real-time tracking of enrollment counts
- **Academic Analytics**: Dean's List, Academic Probation, Department Statistics

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- IDE (IntelliJ IDEA, Eclipse, or VS Code)

## Setup Instructions

### 1. Database Setup

Create a MySQL database:

```sql
CREATE DATABASE university_management;
```

Or the application will create it automatically if configured.

### 2. Configuration

Update `src/main/resources/application.properties` with your database credentials:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/university_management?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### 3. Build and Run

```bash
# Build the project
mvn clean install

# Run the application
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### Authentication

- `POST /api/auth/register` - Register a new user
- `POST /api/auth/login` - Login and get JWT token

### Students

- `GET /api/students` - Get all students (with optional filters)
- `GET /api/students/{id}` - Get student by ID
- `POST /api/students` - Create a new student
- `PUT /api/students/{id}` - Update student
- `DELETE /api/students/{id}` - Delete student
- `GET /api/students/deans-list` - Get Dean's List (GPA > 3.5)
- `GET /api/students/academic-probation` - Get students on academic probation

**Query Parameters:**
- `name` - Search by name (partial match)
- `departmentId` - Filter by department
- `major` - Filter by major
- `minGpa` / `maxGpa` - Filter by GPA range
- `studentId` - Find by student ID

### Courses

- `GET /api/courses` - Get all courses (with optional filters)
- `GET /api/courses/{id}` - Get course by ID
- `POST /api/courses` - Create a new course
- `PUT /api/courses/{id}` - Update course
- `DELETE /api/courses/{id}` - Delete course

**Query Parameters:**
- `search` - Search by course code or name
- `departmentId` - Filter by department
- `professorId` - Filter by professor
- `semester` / `academicYear` - Filter by semester/year
- `availableSeats=true` - Get courses with available seats
- `courseCode` - Find by course code

### Enrollments

- `GET /api/enrollments` - Get enrollments (with optional filters)
- `GET /api/enrollments/{id}` - Get enrollment by ID
- `POST /api/enrollments` - Enroll a student in a course
- `POST /api/enrollments/{id}/drop` - Drop an enrollment
- `POST /api/enrollments/{id}/withdraw` - Withdraw from an enrollment
- `POST /api/enrollments/grades` - Submit grades

**Query Parameters:**
- `studentId` - Get enrollments for a student
- `courseId` - Get enrollments for a course
- `status` - Filter by enrollment status
- `current=true` - Get current enrollments
- `completed=true` - Get completed enrollments
- `roster=true` - Get course roster

### Departments

- `GET /api/departments` - Get all departments
- `GET /api/departments/{id}` - Get department by ID
- `POST /api/departments` - Create a new department
- `PUT /api/departments/{id}` - Update department
- `DELETE /api/departments/{id}` - Delete department
- `GET /api/departments/{id}/statistics` - Get department statistics

### Professors

- `GET /api/professors` - Get all professors
- `GET /api/professors/{id}` - Get professor by ID
- `POST /api/professors` - Create a new professor
- `PUT /api/professors/{id}` - Update professor
- `DELETE /api/professors/{id}` - Delete professor

**Query Parameters:**
- `departmentId` - Filter by department

### Transcripts

- `GET /api/transcripts/student/{studentId}` - Get student transcript

## Authentication

The API uses JWT (JSON Web Token) for authentication. Include the token in the Authorization header:

```
Authorization: Bearer <your_jwt_token>
```

### Role-Based Access Control

- **ADMIN**: Full access to all endpoints
- **PROFESSOR**: Access to own courses, grade submission, student viewing
- **STUDENT**: Access to own enrollments, transcript, course viewing

## Business Logic

### GPA Calculation

GPA is calculated using the formula:
```
GPA = (Sum of (Grade × Credits)) / Total Credits
```

GPA is automatically recalculated when grades are posted.

### Enrollment Validation

- Prevents duplicate enrollments
- Checks course capacity before enrollment
- Validates enrollment status

### Course Capacity Management

- Tracks current enrollment count
- Prevents over-enrollment
- Updates automatically on enrollment/drop/withdraw

## Example API Requests

### Register a User

```bash
POST /api/auth/register
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123",
  "email": "admin@university.edu",
  "role": "ADMIN"
}
```

### Login

```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

### Create a Student

```bash
POST /api/students
Authorization: Bearer <token>
Content-Type: application/json

{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@university.edu",
  "studentId": "STU001",
  "major": "Computer Science",
  "departmentId": 1
}
```

### Enroll Student in Course

```bash
POST /api/enrollments
Authorization: Bearer <token>
Content-Type: application/json

{
  "studentId": 1,
  "courseId": 1
}
```

### Submit Grades

```bash
POST /api/enrollments/grades
Authorization: Bearer <token>
Content-Type: application/json

{
  "enrollmentId": 1,
  "midtermGrade": 3.5,
  "finalGrade": 3.8,
  "attendancePercentage": 95.0
}
```

## Testing

Run all tests:

```bash
mvn test
```

The project includes unit tests for:
- StudentService
- CourseService
- EnrollmentService
- StudentController

## Project Structure

```
src/main/java/com/university/management/
├── config/          # Configuration classes
├── controller/      # REST controllers
├── dto/             # Data Transfer Objects
│   ├── request/     # Request DTOs
│   └── response/    # Response DTOs
├── entity/          # JPA entities
├── enums/           # Enumeration types
├── exception/       # Custom exceptions
├── repository/      # Data access layer
├── security/        # Security configuration
├── service/         # Business logic
└── util/            # Utility classes
```

## Database Schema

The application uses JPA/Hibernate with automatic schema generation. Key relationships:

- **Department** → **Student** (One-to-Many)
- **Department** → **Course** (One-to-Many)
- **Department** → **Professor** (One-to-Many)
- **Professor** → **Course** (One-to-Many)
- **Student** ↔ **Course** (Many-to-Many via Enrollment)

## Error Handling

The application includes comprehensive error handling:

- Custom exception classes for different error scenarios
- Global exception handler with proper HTTP status codes
- Validation error responses with detailed messages
- Graceful handling of database constraints

## Future Enhancements

- Prerequisite checking for course enrollment
- Course scheduling and time conflict validation
- Email notifications for enrollment and grade updates
- Advanced reporting and analytics
- File upload for course materials

## Authors

- **Hamza Ferati** - ID: 131256
- **Hani Rushidi** - ID: 130689

## License

This project is developed as a final project for a Spring Boot course.

## Support

For issues or questions, please contact the development team.

