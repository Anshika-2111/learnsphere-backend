# LearnSphere Backend

LearnSphere is a Java REST API for students preparing for internships and campus placements. It manages student profiles and resumes and uses external services to generate career guidance and resume feedback.

**Status:** Under active development. Comprehensive testing is pending. The features below describe the implementation in this repository. End-to-end behavior, including the external integrations, remains unverified.

## Implemented API

| Area | Endpoints | Behavior |
| --- | --- | --- |
| Authentication | `POST /api/auth/register`, `POST /api/auth/login` | Registers users, hashes passwords with BCrypt, and issues JWTs. |
| Student profile | `GET /api/profile`, `PUT /api/profile` | Reads and updates the authenticated student's profile. |
| Career guidance | `POST` to `/api/ai/roadmap`, `/api/ai/skill-gap`, `/api/ai/projects`, or `/api/ai/placement-plan` | Uses profile context and Groq to generate a learning roadmap, skill-gap guidance, project ideas, and a placement preparation plan. |
| Chat | `POST /api/chat`, `GET /api/chat/history`, `DELETE /api/chat/history` | Generates replies through Groq and stores per-user chat history in MySQL. |
| Resumes | `POST /api/resume/upload`, `GET /api/resume`, `GET /api/resume/latest`, `GET /api/resume/{id}` | Accepts text-based PDFs up to 5 MB, extracts text with PDFBox, and stores resume records for the authenticated user. Uploads use the multipart field `file` and accept an optional `targetRole`. |
| Resume analysis | `POST /api/resume/analyze` | Sends extracted text to a separate scoring service and uses Groq to generate feedback based on its results. |

The authentication routes are public. Other API requests require an `Authorization: Bearer <token>` header.

## Stack and architecture

The project targets **Java 21** and uses **Spring Boot 4.1.1**, Spring MVC, Spring Security, Bean Validation, Spring Data JPA with Hibernate, and MySQL. Maven manages the build. JJWT handles token signing and validation, Apache PDFBox extracts resume text, and Lombok reduces Java boilerplate.

- `controller` and `dto` define the HTTP API and its request and response types.
- `service` contains application logic. `repository` and `entity` handle MySQL persistence.
- `security` and `config` configure stateless JWT authentication and Spring beans.
- `llm` contains Groq HTTP clients. `ResumeMlClient` calls the separate resume scoring service.

## Local setup

1. Install JDK 21 and start MySQL. Create a local database with `CREATE DATABASE learnsphere_db;` and grant a dedicated local user access to that schema, including permission for Hibernate to create or update tables.
2. Set the following environment variables in the shell or IDE run configuration. Use fresh credentials and a randomly generated signing secret.

   | Variable | Purpose |
   | --- | --- |
   | `DB_URL` | Optional. Defaults to `jdbc:mysql://localhost:3306/learnsphere_db`. |
   | `DB_USERNAME` | MySQL user with access to the application schema. |
   | `DB_PASSWORD` | Password for that MySQL user. |
   | `JWT_SECRET` | JWT signing secret. Use a random value of at least 32 ASCII characters. |
   | `GROQ_API_KEY` | Groq API key. |
   | `RESUME_ML_URL` | Optional base URL for the scoring service. Defaults to `http://localhost:8001`. |

3. Run the backend from the project root.

   ```powershell
   .\mvnw.cmd spring-boot:run
   ```

   On macOS or Linux, use `sh ./mvnw spring-boot:run`. With Maven 3.9.16 installed, run `mvn spring-boot:run`. The API listens on `http://localhost:8080` by default.

4. For resume analysis, start the separate scoring service and set `RESUME_ML_URL` if it runs elsewhere. The backend calls its `POST /analyze` endpoint. Use synthetic resumes for demos because analysis sends extracted resume text to the scoring service and Groq.

## Build and tests

```powershell
.\mvnw.cmd -DskipTests compile
.\mvnw.cmd test
```

On macOS or Linux, use `sh ./mvnw` with the same arguments. With Maven installed, use `mvn`. The current suite contains one Spring context-load test. It uses the application configuration above and should be run against a disposable MySQL database. Comprehensive feature and integration testing is pending.

During the public repository preparation, a clean Maven build compiled 45 application sources and 1 test source for Java 21 using JDK 25. The context-load test ran and recorded one error because MySQL rejected the test credentials. No external integration was verified.
