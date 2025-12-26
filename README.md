# Phone2Book

A simple phone book application with natural language command support powered by an LLM (Large Language Model).  
Allows adding, updating, deleting, and searching contacts using plain English commands.

---

## Features

- Add, update, delete, and search contacts via natural language commands
- Fallback parser in case LLM returns invalid JSON or is unavailable
- Paginated retrieval of contacts
- REST API with Spring Boot backend
- Web UI to interact with phone book

---

## Diagrams (HLD)

path: phone2book/diagrams:
1. Sequence diagrams
2. Component diagram

---

## Screenshots/E2E

path: phone2book/screens: CRUD operations

---

## Technologies Used

- Java 21
- Spring Boot 3.5
- Spring Data JPA (Hibernate)
- Spring AI and Spring Ollama
- REST API
- PostgreSQL 16
- Lombok
- Jackson for JSON serialization
- JUnit 5 and Mockito for unit testing
- Docker & Docker Compose
- HTML + JavaScript for frontend

---

## Mandatory prerequisites

1. Install Java (v21)
2. Install Docker https://www.docker.com/
3. Install and run Spring Ollama AI: https://docs.spring.io/spring-ai/reference/api/chat/ollama-chat.html

## Project Structure

```
src/main/java
 ├── com.redfury.phone2book
 │   ├── controller     # REST API controllers
 │   ├── exception      # Custom exception classes & GlobalExceptionHandler
 │   ├── model          # Entities, DTOs, records, enums
 │   ├── repository     # Spring Data JPA repositories
 │   └── service        # Business logic: ContactService, LlmService
src/main/resources
 ├── application.yml    # DB and app configuration
src/main/resources/static
 └── index.html         # Frontend page with JS
 db/init.sql           # initial SQL DB creation
```

---

## Initial DB creation

The database schema is created automatically on container startup.

PostgreSQL executes the SQL script located in `db/init.sql` during the first container start.
This file is mounted to `/docker-entrypoint-initdb.d/init.sql`.

---

## Build & Run with Maven

```bash
# Build the project
mvn clean package

# Run Spring Boot app
java -jar target/phone2book-0.0.1-SNAPSHOT.jar
```

---

## Build & Run with Docker

1. Build the Docker image:

```bash
docker-compose up --build
```

2. Stop and clean enviroment

```bash
docker-compose down -v
```

3. Access the UI in your browser:

```
http://localhost:8080/index.html
```

---

## REST API

### POST `/v1/api/command`

- **Request Body**: plain text user command, e.g. `"Add John 12345"`
- **Response**: JSON containing message and updated list of contacts

### GET `/v1/api/contacts?page=0&size=20`

- Returns paginated list of contacts

---

## Frontend UI

- HTML + JavaScript page
- Input field for natural language commands
- "Send" button to submit commands
- Table for displaying contacts
- Pagination buttons to navigate pages
- Fetches data from backend and updates table dynamically

---

## Exception Handling

Global exception handler returns JSON responses:

| Exception                     | HTTP Status              | Description                            |
|-------------------------------|--------------------------|----------------------------------------|
| `InvalidContactDataException` | 400 Bad Request          | Invalid name/phone or missing fields   |
| `ContactNotFoundException`    | 404 Not Found            | Contact not found for given query      |
| `UnknownCommandException`     | 400 Bad Request          | Command not recognized by LLM/fallback |
| `LlmUnavailableException`     | 503 Service Unavailable  | LLM service unreachable                |
| `LlmParseException`           | 422 Unprocessable Entity | Failed to parse command                |

---

## Unit Testing

- Implemented using **JUnit 5** and **Mockito**
- Tests for:
    - `ContactService` (CRUD operations, validation, exception handling)
    - `LlmService` (LLM parsing, fallback parser, error handling)
- Run tests:

```bash
mvn test
```

---

## AI Information

Application can react for user input and parse it throw Spring Ollama.

Example of configuration:

You are a phone book assistant.

                    Convert user input into JSON with fields:
                    - action: ADD | GET | DELETE | UPDATE
                    - name: contact name
                    - phone: phone number (only for ADD and UPDATE)
                    
                    Rules:
                    - UPDATE is used when the user wants to change an existing phone number
                    - Respond ONLY with valid JSON
                    - No explanations
                    
                    Examples:
                    
                    Input: "Add John 12345"
                    Output: {"action":"ADD","name":"John","phone":"12345"}
                    
                    Input: "Please add a record for Joanna with the number 222333444."
                    Output: {"action":"ADD","name":"Joanna","phone":"222333444"}
                    
                    Input: "What is the phone number for Joanna?"
                    Output: {"action":"GET","name":"Joanna"}
                    
                    Input: "Update Joanna phone to 555777"
                    Output: {"action":"UPDATE","name":"Joanna","phone":"555777"}
                    
                    Input: "Delete Alex"
                    Output: {"action":"DELETE","name":"Alex"}
                    
                    Input: "Remove contact Andrey"
                    Output: {"action":"DELETE","name":"Andrey"}
                    
                    Input: "Delete Alex with phone 12345"
                    Output: {"action":"DELETE","name":"Alex", "phone":"12345"}

---
## Restrictions/TODO

1. The test/tech task didn't specify a condition for one contact to have multiple numbers. 
Therefore, this case needs to be addressed, and in this case, the system doesn't allow creating contacts with an existing name.

2. Upgrade frontend part with React/Angular
---

## Notes

- Ensure PostgreSQL (or configured DB) is running before starting the app
- Adjust `application.yml` for database credentials and port
- LLM integration currently uses Spring AI ChatClient with fallback parser
- The frontend automatically fetches paginated contacts and updates after commands



