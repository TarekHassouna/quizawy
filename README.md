# Quizawy - Online Exam Management and Automated Grading System

CSE447: Aspect and Service Oriented Programming (Ain Shams University)

## Architecture

Four independent Spring Boot REST services communicating over HTTP/JSON via `RestClient`:

| Service | Port | Owned Entities |
|---|---|---|
| `exam-service` | `8081` | `User`, `Exam`, `Question` |
| `session-service` | `8082` | `ExamSession` |
| `grading-service` | `8083` | `GradeResult` |
| `proctoring-service` | `8084` | `ProctoringLog` |

## Spring AOP Aspects

| Aspect | Advice | Join Point | Behavior |
|---|---|---|---|
| `RoleSecurityAspect` | `@Before` | `@InstructorOnly` methods | Enforces `INSTRUCTOR` role (returns HTTP 403 otherwise) |
| `TimeWindowAspect` | `@Before` | `GradingController.submitExam(..)` | Verifies active session before deadline; throws `ExamExpiredException` |
| `GradingProfilerAspect` | `@Around` | `GradingService.evaluate(..)` | Measures grading latency in ms and logs warning if > 500 ms |
| `ProctoringAuditAspect` | `@AfterReturning` | Session & Grading endpoints | Automatically records session start, tab switch, IP change, and submission events |
| `GlobalExceptionAspect` | `@AfterThrowing` | Service & Controller methods | Logs domain exceptions cleanly alongside structured JSON `ErrorDTO` responses |

## Quick Start

```bash
mvn clean package
```

Run each service in a separate terminal (or run `.\start-all.ps1` on Windows):

```bash
java -jar exam-service/target/exam-service-1.0.0.jar
java -jar session-service/target/session-service-1.0.0.jar
java -jar grading-service/target/grading-service-1.0.0.jar
java -jar proctoring-service/target/proctoring-service-1.0.0.jar
```

Open `http://localhost:8081` in your browser.

### Demo Accounts

- Instructor: `instructor@quizawy.com` / `instructor123`
- Student 1: `student@quizawy.com` / `student123`
- Student 2: `student2@quizawy.com` / `student123`

### Switching Database (H2 / MySQL / SQL Server)

Runs with H2 out of the box. To use MySQL or SQL Server, pass the Spring profile:

```bash
java -jar exam-service/target/exam-service-1.0.0.jar --spring.profiles.active=mysql
java -jar exam-service/target/exam-service-1.0.0.jar --spring.profiles.active=sqlserver
```
