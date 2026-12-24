# Lab 12 — AI Study Assistant with Spring AI

An Enterprise Application Development (EAD) university lab project demonstrating **Spring AI** integration in **Spring Boot 3.5** with **Java 17** and **Ollama** as a local LLM provider.

---

## 1. What Is Spring AI?

**Spring AI** is an application framework from the Spring ecosystem that provides a portable, idiomatic Spring abstraction for integrating Artificial Intelligence (AI) models into Java applications.

Instead of writing raw HTTP requests for each AI vendor (OpenAI, Ollama, Anthropic, Gemini, etc.), Spring AI offers:

- A unified **`ChatClient`** fluent API for sending prompts and receiving responses.
- **Auto-configuration** via Spring Boot starters (such as `spring-ai-starter-model-ollama`).
- Externalized model configuration in `application.properties` or environment variables.
- Easy swapping of AI providers by changing a starter dependency and properties, without rewriting business logic.

---

## 2. What the AI Study Assistant Does

The **AI Study Assistant** exposes a REST API that helps university students study through three main features:

1. **AI Chat (`POST /api/ai/chat`)** — Accepts a student's question or message and returns a clear, concise answer from the AI model.
2. **Text Summarization (`POST /api/ai/summarize`)** — Accepts lecture notes or a block of academic text and generates a concise summary of the key points.
3. **Quiz Generation (`POST /api/ai/quiz`)** — Accepts a study topic and a desired number of questions (`1`–`20`) and generates a study quiz with answers.

---

## 3. Project Architecture

The project follows a clean **Controller → Service → Spring AI (`ChatClient`) → Ollama** layered architecture:

```text
lab-12-spring-ai/
├── src/
│   ├── main/
│   │   ├── java/com/example/lab12/
│   │   │   ├── Lab12Application.java
│   │   │   ├── config/
│   │   │   │   └── AiConfig.java
│   │   │   ├── controller/
│   │   │   │   └── StudyAssistantController.java
│   │   │   ├── dto/
│   │   │   │   ├── ChatRequest.java
│   │   │   │   ├── ChatResponse.java
│   │   │   │   ├── ErrorResponse.java
│   │   │   │   ├── QuizRequest.java
│   │   │   │   ├── QuizResponse.java
│   │   │   │   ├── SummarizeRequest.java
│   │   │   │   └── SummarizeResponse.java
│   │   │   ├── exception/
│   │   │   │   ├── AiServiceException.java
│   │   │   │   └── GlobalExceptionHandler.java
│   │   │   └── service/
│   │   │       └── StudyAssistantService.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/example/lab12/
│           ├── controller/
│           │   └── StudyAssistantControllerTest.java
│           └── service/
│               └── StudyAssistantServiceTest.java
├── pom.xml
├── mvnw / mvnw.cmd
└── README.md
```

### Request Flow

1. A client sends an HTTP `POST` JSON request to `/api/ai/chat`, `/api/ai/summarize`, or `/api/ai/quiz`.
2. **`StudyAssistantController`** deserializes the JSON into a request DTO and triggers Jakarta Bean Validation (`@Valid`).
3. If validation fails, **`GlobalExceptionHandler`** intercepts `MethodArgumentNotValidException` and returns HTTP `400 Bad Request` with field-level messages.
4. Otherwise, the controller delegates to **`StudyAssistantService`**, which constructs the system and user prompts and calls Spring AI's **`ChatClient`**.
5. **`ChatClient`** delegates to the auto-configured `OllamaChatModel`, which sends an HTTP request to the local Ollama server (`http://localhost:11434`).
6. **`StudyAssistantService`** wraps the AI response in a response DTO and returns it with HTTP `200 OK`. If Ollama is unreachable or returns an error, `AiServiceException` is thrown and mapped to `503 Service Unavailable` or `500 Internal Server Error`.

---

## 4. Role of Each Important Class and Annotation

| Class / Component | Role | Key Annotations |
| --- | --- | --- |
| `Lab12Application` | Entry point that boots the Spring Boot application and triggers component scanning and auto-configuration. | `@SpringBootApplication` |
| `AiConfig` | Builds and exposes the `ChatClient` bean from Spring AI's auto-configured `ChatClient.Builder` with a default system persona. | `@Configuration`, `@Bean` |
| `StudyAssistantController` | Handles HTTP `POST` requests, validates request DTOs, and returns `ResponseEntity` responses. | `@RestController`, `@RequestMapping`, `@PostMapping`, `@Valid`, `@RequestBody` |
| `StudyAssistantService` | Contains all business logic, prompt construction, `ChatClient` calls, and AI error translation. Uses constructor injection. | `@Service` |
| `ChatRequest`, `SummarizeRequest`, `QuizRequest` | Request DTOs defining the API contract and input validation rules. | `@NotBlank`, `@NotNull`, `@Min`, `@Max` |
| `ChatResponse`, `SummarizeResponse`, `QuizResponse`, `ErrorResponse` | Response DTOs that shape the JSON returned to clients without exposing internal Spring AI objects. | — |
| `AiServiceException` | Custom runtime exception representing AI provider connection failures or unexpected model errors, carrying an `HttpStatus`. | — |
| `GlobalExceptionHandler` | Centralizes exception handling across all controllers and formats validation and AI errors into `ErrorResponse` JSON. | `@RestControllerAdvice`, `@ExceptionHandler` |

---

## 5. How Spring AI's `ChatClient` Communicates with the Model

Spring AI's `spring-ai-starter-model-ollama` auto-configures:

1. **`OllamaApi`** — Low-level HTTP client pointing to `spring.ai.ollama.base-url` (default `http://localhost:11434`).
2. **`OllamaChatModel`** — Implements Spring AI's `ChatModel` interface using `OllamaApi` and the configured model options (`spring.ai.ollama.chat.options.model`).
3. **`ChatClient.Builder`** — Pre-wired with the `OllamaChatModel`.

In `AiConfig`, we inject `ChatClient.Builder` and call `.build()` to create a `ChatClient` bean. In `StudyAssistantService`, we use the fluent API:

```java
String response = chatClient.prompt()
        .system(systemPrompt)
        .user(userPrompt)
        .call()
        .content();
```

- `.prompt()` starts a new prompt specification.
- `.system(...)` sets the AI's role/instructions (e.g., university tutor or summarizer).
- `.user(...)` provides the student's input or task.
- `.call()` executes the synchronous request to Ollama's `/api/chat` endpoint.
- `.content()` extracts the generated text string from the model response.

### Core Spring AI Concepts

#### 1. `ChatModel`
`ChatModel` is Spring AI's core provider-agnostic interface for chat-based language models. It defines a standard contract for sending prompts (`Prompt`) and receiving structured completions (`ChatResponse`) regardless of which AI vendor is used underneath. Because our application targets this abstraction rather than vendor-specific HTTP payloads, our business logic stays portable across providers (Ollama, OpenAI, etc.).

#### 2. `OllamaChatModel`
`OllamaChatModel` is Spring AI's Ollama-specific implementation of the `ChatModel` interface, provided by `spring-ai-starter-model-ollama` in `pom.xml`. It uses `OllamaApi` to translate Spring AI prompts into HTTP requests to the local Ollama server (`http://localhost:11434/api/chat`) using the options configured in `src/main/resources/application.properties` (`spring.ai.ollama.base-url`, `spring.ai.ollama.chat.options.model`, and `spring.ai.ollama.chat.options.temperature`).

#### 3. `ChatClient`
`ChatClient` is Spring AI's high-level fluent API built on top of `ChatModel`. It simplifies prompt construction, system instructions, and extracting plain text responses compared to working directly with `ChatModel`. In `src/main/java/com/example/lab12/service/StudyAssistantService.java`, all three features reuse the same concise helper method:

```java
String response = chatClient.prompt()
        .system(systemPrompt)
        .user(userPrompt)
        .call()
        .content();
```

#### 4. Spring Boot Auto-Configuration
Because `pom.xml` declares `org.springframework.ai:spring-ai-starter-model-ollama`, Spring Boot automatically detects Ollama on the classpath at startup, reads `spring.ai.ollama.*` from `src/main/resources/application.properties`, and registers the required beans (`OllamaApi`, `OllamaChatModel`, and a pre-configured `ChatClient.Builder`). This allows `AiConfig` to simply declare a `ChatClient.Builder` parameter without manually instantiating HTTP clients or API adapters:

```java
@Configuration
public class AiConfig {

    @Bean
    public ChatClient chatClient(ChatClient.Builder chatClientBuilder) {
        return chatClientBuilder
                .defaultSystem("You are a helpful, accurate, and concise university AI Study Assistant.")
                .build();
    }
}
```

### Constructor Injection and Dependency Flow

The application uses constructor-based dependency injection throughout to keep dependencies explicit, immutable (`final`), and easy to mock in unit tests:

```text
application.properties (spring.ai.ollama.*)
    ↓  (Spring Boot auto-configuration)
OllamaApi → OllamaChatModel → ChatClient.Builder
    ↓  (parameter injection into AiConfig.chatClient)
ChatClient (@Bean)
    ↓  (constructor injection into StudyAssistantService)
StudyAssistantService (@Service)
    ↓  (constructor injection into StudyAssistantController)
StudyAssistantController (@RestController)
```

In `src/main/java/com/example/lab12/service/StudyAssistantService.java`:

```java
@Service
public class StudyAssistantService {

    private final ChatClient chatClient;

    public StudyAssistantService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    // ...
}
```

---

## 6. How Ollama Is Configured

The application uses `src/main/resources/application.properties` with environment-variable fallbacks so no credentials or machine-specific URLs are hardcoded:

```properties
spring.application.name=lab-12-spring-ai
server.port=8080

# Ollama AI provider configuration (override via environment variables if needed)
spring.ai.ollama.base-url=${OLLAMA_BASE_URL:http://localhost:11434}
spring.ai.ollama.chat.options.model=${OLLAMA_MODEL:llama3.2}
spring.ai.ollama.chat.options.temperature=0.7
```

- `OLLAMA_BASE_URL` defaults to `http://localhost:11434`.
- `OLLAMA_MODEL` defaults to `llama3.2` (you can switch to `mistral`, `gemma2`, `qwen2.5`, etc. without recompiling).

---

## 7. How to Install and Run the Application

### Prerequisites

- **Java 17** (JDK 17)
- **Ollama** installed locally

### Step 1: Install Ollama and Pull a Model

If Ollama is not installed yet:

- **Windows / macOS / Linux:** Download and install from [https://ollama.com/download](https://ollama.com/download).

Start the Ollama server (if not already running as a background service) and download the default model:

```bash
ollama serve
```

In another terminal, pull the model:

```bash
ollama pull llama3.2
```

Verify the model is available:

```bash
ollama list
```

### Independent Ollama CLI Testing (Verified)

Ollama `0.40.25` was started locally in headless mode (`ollama serve`), listening on `127.0.0.1:11434`.

`ollama list` showed the locally installed model:

```text
NAME            ID              SIZE      MODIFIED
qwen2.5:1.5b    65ec06548149    986 MB    13 days ago
```

*(Note: `llama3.2` remains the default in `application.properties`, overrideable via `OLLAMA_MODEL`. Live verification was performed with the already-installed `qwen2.5:1.5b` model because the machine had ~2.3 GiB RAM available for CPU inference.)*

Independent CLI prompt (outside Spring Boot):

```powershell
"In one concise sentence, what is Spring AI?" | ollama run qwen2.5:1.5b --nowordwrap
```

Actual generated response:

```text
Spring AI is a framework for building machine learning applications.
```

### Test Verification Summary (Mocked vs. Live)

- **Automated tests (mocked AI, no Ollama required):**
  - `.\mvnw.cmd clean package` passes all **15** JUnit 5 / MockMvc tests (`StudyAssistantControllerTest`: 9, `StudyAssistantServiceTest`: 6; 0 failures, 0 errors).
  - `ChatClient` and `StudyAssistantService` are mocked in these tests so CI and offline builds stay deterministic.
- **Live end-to-end tests (real Ollama `qwen2.5:1.5b` via `$env:OLLAMA_MODEL="qwen2.5:1.5b"`):**
  - `POST /api/ai/chat` returned `200 OK`:
    > "Constructor injection is a dependency injection pattern in Spring where dependencies are injected into the class through the constructor."
  - `POST /api/ai/summarize` returned `200 OK`:
    > "Spring AI is a tool that allows developers to easily integrate AI models into Spring Boot applications. It uses the ChatClient to send prompts to AI providers like Ollama without requiring developers to rewrite their business logic. This approach makes it easier for developers to use AI in their applications while maintaining a clean separation of concerns."
  - `POST /api/ai/quiz` (`{"topic":"Java OOP","numberOfQuestions":2}`) returned `200 OK` with two multiple-choice questions (encapsulation and inheritance) and answers.

### Step 2: Run Tests and Build with Maven Wrapper

From the repository root:

**Windows (PowerShell / CMD):**
```powershell
.\mvnw.cmd clean test
.\mvnw.cmd clean package
```

**macOS / Linux:**
```bash
./mvnw clean test
./mvnw clean package
```

### Step 3: Run the Spring Boot Application

**Windows:**
```powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**
```bash
./mvnw spring-boot:run
```

The API will be available at `http://localhost:8080`.

To use a different model at runtime:
```powershell
$env:OLLAMA_MODEL="mistral"
.\mvnw.cmd spring-boot:run
```

---

## 8. How to Test All Three Endpoints (curl & Postman)

In Postman, set the method to **POST**, set the header `Content-Type: application/json`, select **Body → raw → JSON**, and send the payloads below.

### Endpoint 1: AI Chat — `POST /api/ai/chat`

```bash
curl -X POST http://localhost:8080/api/ai/chat \
  -H "Content-Type: application/json" \
  -d '{"message": "Explain dependency injection in Spring Boot in simple terms."}'
```

### Endpoint 2: Text Summarization — `POST /api/ai/summarize`

```bash
curl -X POST http://localhost:8080/api/ai/summarize \
  -H "Content-Type: application/json" \
  -d '{"text": "Enterprise Application Development focuses on building scalable, maintainable, and secure software systems. Spring Boot simplifies this by providing auto-configuration, embedded servers, and production-ready features like Actuator."}'
```

### Endpoint 3: Quiz Generation — `POST /api/ai/quiz`

```bash
curl -X POST http://localhost:8080/api/ai/quiz \
  -H "Content-Type: application/json" \
  -d '{"topic": "Object-Oriented Programming in Java", "numberOfQuestions": 3}'
```

---

## 9. Sample Request and Response JSON

### A. AI Chat

**Request:**
```json
{
  "message": "Explain dependency injection in Spring Boot in simple terms."
}
```

**Response (`200 OK`):**
```json
{
  "reply": "Dependency Injection (DI) means Spring creates and supplies the objects (dependencies) a class needs instead of the class creating them itself with 'new'. Using constructor injection makes your code cleaner, loosely coupled, and easier to unit test.",
  "timestamp": "2026-12-24T00:00:00Z"
}
```

### B. Text Summarization

**Request:**
```json
{
  "text": "Enterprise Application Development focuses on building scalable, maintainable, and secure software systems. Spring Boot simplifies this by providing auto-configuration, embedded servers, and production-ready features like Actuator."
}
```

**Response (`200 OK`):**
```json
{
  "summary": "Enterprise Application Development builds scalable, maintainable, and secure systems, and Spring Boot streamlines this with auto-configuration, embedded servers, and built-in monitoring via Actuator.",
  "timestamp": "2026-12-24T00:00:00Z"
}
```

### C. Quiz Generation

**Request:**
```json
{
  "topic": "Object-Oriented Programming in Java",
  "numberOfQuestions": 3
}
```

**Response (`200 OK`):**
```json
{
  "topic": "Object-Oriented Programming in Java",
  "numberOfQuestions": 3,
  "quiz": "1. What is encapsulation?\n2. What is the difference between an interface and an abstract class?\n3. What is method overriding?\n\nAnswers:\n1. Bundling data and methods inside a class and restricting direct access.\n2. ...\n3. ...",
  "timestamp": "2026-12-24T00:00:00Z"
}
```

### D. Validation Error Example (`400 Bad Request`)

**Request:**
```json
{
  "topic": "",
  "numberOfQuestions": 0
}
```

**Response (`400 Bad Request`):**
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Input validation failed",
  "timestamp": "2026-12-24T00:00:00Z",
  "validationErrors": {
    "topic": "Topic must not be blank",
    "numberOfQuestions": "Number of questions must be at least 1"
  }
}
```

### E. Ollama Unavailable Error Example (`503 Service Unavailable`)

```json
{
  "status": 503,
  "error": "Service Unavailable",
  "message": "Unable to connect to the AI model provider (Ollama). Ensure Ollama is running and the model is pulled.",
  "timestamp": "2026-12-24T00:00:00Z",
  "validationErrors": null
}
```

---

## 10. Troubleshooting Common Errors

| Symptom | Cause | Solution |
| --- | --- | --- |
| `503 Service Unavailable` with connection message | Ollama server is not running on port `11434`. | Run `ollama serve` in a terminal or start the Ollama desktop app. |
| Model not found error from Ollama | The configured model (e.g., `llama3.2`) has not been downloaded yet. | Run `ollama pull llama3.2` and verify with `ollama list`. |
| `400 Bad Request` on `/api/ai/quiz` | `numberOfQuestions` is missing, `< 1`, or `> 20`, or `topic` is blank. | Send a non-blank `topic` and an integer `numberOfQuestions` between `1` and `20`. |
| Port `8080` already in use | Another Spring Boot service (e.g., Lab 11 `order-service`) is running on `8080`. | Stop the other app or run with `--server.port=8081`. |
| Maven build fails with Java version error | Active `JAVA_HOME` is older than Java 17. | Set `JAVA_HOME` to a JDK 17 installation. |

---

## 11. Questions for University Demonstration

### Q1: What is Spring AI, and why did you use it instead of calling Ollama directly with `RestTemplate` or `RestClient`?
**Answer:** Spring AI provides a standardized abstraction (`ChatClient` and `ChatModel`) over different LLM providers. If we used `RestClient` directly, our service would be tightly coupled to Ollama's specific JSON format. With Spring AI, switching from Ollama to OpenAI or Azure OpenAI only requires changing the Maven starter and `application.properties`—our controller and service code stay the same.

### Q2: What is `ChatClient` and how is it created in this project?
**Answer:** `ChatClient` is Spring AI's fluent API for sending prompts (system + user messages) and reading responses. Spring AI's Ollama starter auto-configures a `ChatClient.Builder` bean. In `AiConfig`, we inject that builder and call `.build()` with a default system prompt to register a reusable `ChatClient` bean.

### Q3: Why did you choose Ollama as the model provider?
**Answer:** Ollama runs open-source LLMs locally on `http://localhost:11434` without requiring a paid API key or internet access during demos. All connection settings (`base-url` and `model`) are externalized in `application.properties` with environment variable overrides.

### Q4: Why use constructor-based dependency injection instead of `@Autowired` on fields?
**Answer:** Constructor injection makes dependencies explicit (`final` fields), guarantees the bean is initialized in a valid state, prevents circular dependencies from hiding, and makes unit testing easy because tests can pass a Mockito mock directly into `new StudyAssistantService(chatClient)` without starting a Spring context.

### Q5: Why did you create separate Request and Response DTOs?
**Answer:** DTOs (Data Transfer Objects) define a clean, stable API contract, allow us to attach Jakarta Validation annotations (`@NotBlank`, `@Min`, `@Max`) directly to incoming JSON fields, and prevent internal Spring AI objects or stack traces from leaking to API clients.

### Q6: Walk me through what happens when a student sends a request to `POST /api/ai/quiz`.
**Answer:**
1. Spring MVC routes the `POST` request to `StudyAssistantController.generateQuiz()`.
2. `@Valid` validates `QuizRequest` (`topic` not blank, `numberOfQuestions` between 1 and 20).
3. The controller calls `StudyAssistantService.generateQuiz(request)`.
4. The service builds a tutor system prompt and user prompt, calls `chatClient.prompt().system(...).user(...).call().content()`, and returns a `QuizResponse`.
5. If Ollama is down, the service throws `AiServiceException(SERVICE_UNAVAILABLE)`, which `GlobalExceptionHandler` turns into a `503` JSON `ErrorResponse`.

### Q7: How are your automated tests able to pass without a running Ollama server?
**Answer:** In `StudyAssistantServiceTest`, `ChatClient` is mocked with Mockito so we verify prompt handling and exception translation deterministically. In `StudyAssistantControllerTest`, `@WebMvcTest` + `MockMvc` + `@MockitoBean` test HTTP routing, JSON serialization, `@Valid` validation errors, and `GlobalExceptionHandler` status codes without needing an external LLM.
