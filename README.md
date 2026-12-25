# Quizawy - Online Exam Management and Automated Grading System

CSE447: Aspect and Service Oriented Programming (Ain Shams University)

## Architecture

Four independent Spring Boot REST services backed by **SQL Server**, communicating over HTTP/JSON via `RestClient`:

| Service | Port | Owned Entities |
|---|---|---|
| `exam-service` | `8081` | `User`, `Exam`, `Question` |
| `session-service` | `8082` | `ExamSession` |
| `grading-service` | `8083` | `GradeResult` |
| `proctoring-service` | `8084` | `ProctoringLog` |

## Spring AOP Aspects

| Aspect | Advice | Join Point | Behavior |
|---|---|---|---|
| `RoleSecurityAspect` | `@Before` | `execution(...)` on instructor endpoints | Enforces `INSTRUCTOR` role (returns HTTP 403 otherwise) |
| `TimeWindowAspect` | `@Before` | `GradingController.submitExam(..)` | Verifies active session before deadline; throws `ExamExpiredException` |
| `GradingProfilerAspect` | `@Around` | `GradingService.evaluate(..)` | Measures grading latency in ms and logs warning if > 500 ms |
| `ProctoringAuditAspect` | `@AfterReturning` | Session & Grading endpoints | Automatically records session start, tab switch, IP change, and submission events |
| `GlobalExceptionAspect` | `@AfterThrowing` | Service & Controller methods | Logs domain exceptions cleanly alongside structured JSON `ErrorDTO` responses |

## SQL Server Setup (One-Time)

1. Open **SQL Server Management Studio (SSMS)** and run `setup-sqlserver.sql` (creates database `quizawy` and login `quizawy` / `Quizawy123!`).
2. Open **SQL Server Configuration Manager** -> **SQL Server Network Configuration** -> **Protocols** -> enable **TCP/IP**, set **IPAll -> TCP Port = 1433**, and restart the SQL Server service.
3. Verify in PowerShell: `Test-NetConnection localhost -Port 1433` should show `TcpTestSucceeded : True`.

All 4 services connect automatically to `jdbc:sqlserver://localhost:1433;databaseName=quizawy;encrypt=false;trustServerCertificate=true` using `quizawy` / `Quizawy123!` (overridable via `DB_USERNAME` and `DB_PASSWORD` environment variables).

## Quick Start

```bash
mvn clean package
```

Run the 4 services manually (`ExamServiceApplication`, `SessionServiceApplication`, `GradingServiceApplication`, and `ProctoringServiceApplication` in IntelliJ or via `java -jar`), then open **http://localhost:8081**.

### Demo Accounts

- Instructor: `instructor@quizawy.com` / `instructor123`
- Student 1: `student@quizawy.com` / `student123`
- Student 2: `student2@quizawy.com` / `student123`
