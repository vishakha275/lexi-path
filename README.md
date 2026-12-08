# LexiPath

A vocabulary enhancement platform that uses spaced repetition to help learners consolidate new English words and their meanings in long-term memory.

> **Status:** in progress

## Features (working today)

- Add new words with their meanings
- List all words in the database
- Look up a single word, with a 404 if it is not stored
- List all words that are due for review (due today or earlier)
- Fetch the next due word, oldest due date first
- Review a word: the next due date is rescheduled based on whether the learner remembered it
- Input validation, word normalisation (trimmed, lowercased) and a unique constraint on words
- Consistent JSON error responses (`status` plus `errors`) for validation failures (400) and duplicates (409)

## Tech stack

- Java
- Spring Boot
- Spring Data JPA (Hibernate)
- MySQL
- Maven
- Jakarta Bean Validation
- JUnit 5

## How the scheduler works

Spaced repetition means reviewing material after gradually increasing gaps of time, which consolidates it in memory far better than cramming. LexiPath applies this idea with a simple rule:

- A new word starts with a gap of 0 days and is due immediately.
- If the learner **remembers** the word, the gap doubles. A gap of 0 becomes 1.
- If the learner **forgets** the word, the gap resets to 1.
- The next due date is today's date plus the new gap.

| Answer | Gap before review | New gap after review | Next due |
|---|---|---|---|
| remembered | 0 | 1 | Tomorrow |
| remembered | 4 | 8 | In 8 days |
| forgot | 8 | 1 | Tomorrow |

The rule lives in one method on the `Word` entity (`applyReview`), which is covered by unit tests.

## Architecture

```
Controller  ->  Service  ->  Repository  ->  MySQL
                  |
        GlobalExceptionHandler (turns exceptions into JSON error responses)
```

1. **Controller:** exposes the API endpoints and checks the format of the input (`@NotBlank`, `@Size`, `@Pattern`) before passing the request to the service.
2. **Service:** normalises words, checks for duplicates, applies the spaced repetition scheduling and updates the word. It throws exceptions (for example `DuplicateWordException`) rather than building HTTP responses.
3. **Repository:** talks to the database through Spring Data JPA, using derived queries such as `findByWord`. It covers creating, reading and updating words.
4. **GlobalExceptionHandler:** a `@RestControllerAdvice` class that converts validation failures and conflicts into JSON responses with one consistent shape.
5. **MySQL:** stores each word with its meaning, ID, due date and current gap.

## API endpoints

| Method | Path | Parameters | Success | Errors |
|---|---|---|---|---|
| POST | `/words` | `word`, `meaning` (query parameters) | 201 Created | 400 Bad Request, 409 Conflict |
| GET | `/words` | none | 200 OK | none |
| GET | `/words/{word}` | `word` (path) | 200 OK | 404 Not Found |
| GET | `/words/due-today` | none | 200 OK | none |
| GET | `/words/next` | none | 200 OK | 404 Not Found (nothing is due) |
| POST | `/words/{id}/review` | `id` (path), `remembered` (query, `true` or `false`) | 200 OK | 404 Not Found, 400 Bad Request (missing or invalid `remembered`) |

Example:

```
POST http://localhost:8080/words?word=ephemeral&meaning=lasting a very short time
POST http://localhost:8080/words/1/review?remembered=true
GET  http://localhost:8080/words/next
```

### Error response format

Validation failures (400) and duplicates (409) share one format. Each entry in `errors` names the field and the problem.

400 Bad Request:

```json
{
    "errors": [
        {
            "field": "word",
            "message": "Words cannot exceed 50 characters"
        },
        {
            "field": "meaning",
            "message": "Meanings must be within 350 characters"
        }
    ],
    "status": 400
}
```

409 Conflict:

```json
{
    "errors": [
        {
            "field": "word",
            "message": "That word already exists"
        }
    ],
    "status": 409
}
```

Note: the 404 responses currently have an empty body, and a missing or malformed `remembered` parameter returns Spring's default 400 body. Bringing these into the same format is planned.

## Validation rules

Input is processed in this order: format validation, then normalisation, then the duplicate check.

**word**
- Must not be blank and at most 50 characters.
- Must contain only letters (including accented letters), with a single hyphen, apostrophe or space between letter groups. It must start and end with a letter, so `-hello` and `hello-` are rejected, while `well-being`, `don't` and `ad hoc` are accepted.
- Format validation runs on the raw input, so a word with leading or trailing spaces is rejected with a 400.
- After validation it is normalised: whitespace is collapsed, then it is trimmed and lowercased. Lookups use the same normalisation, so `GET /words/EPHEMERAL` finds `ephemeral`.
- A word that already exists is rejected with a 409 Conflict. A unique database constraint backs this up.

**meaning**
- Must not be blank and at most 350 characters.
- After validation it is trimmed, but not lowercased, because that would change a definition.

## Running locally

**Prerequisites:** Java 25 or newer, and MySQL 8 running locally. Maven is not needed, because the project includes the Maven Wrapper.

1. Clone the repository and open the project folder.
2. Create the database in MySQL:
   ```sql
   CREATE DATABASE lexipath;
   ```
3. Copy `src/main/resources/application-example.properties` to `src/main/resources/application.properties`, then set your MySQL username and password in it. This file is listed in `.gitignore`, so your credentials are never committed.
4. Start the application:
   ```
   .\mvnw spring-boot:run
   ```
   On macOS or Linux, use `./mvnw spring-boot:run`.
5. The API is available at `http://localhost:8080`. Hibernate creates the `words` table automatically on first start.

## Running the tests

```
.\mvnw test
```

**What is covered:**
- Unit tests for the spaced repetition rule (`Word.applyReview`): the first success, a forgotten word, and gap doubling.
- A context-load test (`LexiApplicationTests`) that starts the application. It needs MySQL running and a valid `application.properties`.

**Not covered yet:**
- Service logic, including word normalisation and the duplicate check
- The exception handlers
- The controller endpoints

Service-layer tests with Mockito are on the roadmap.

## Roadmap

- [ ] Plain HTML frontend (review session, add-word form)
- [ ] User accounts and JWT authentication
- [ ] Per-user review schedules
- [ ] Service-layer tests with Mockito
- [ ] Swagger / OpenAPI docs
- [ ] Dockerfile
- [ ] GitHub Actions to run tests on every push
