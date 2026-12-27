# BookShelf — Learning Journal

This journal documents the concepts, architectural decisions, and technical mechanisms explored while building BookShelf.

The goal is not simply to build an application, but to understand the Spring Boot mechanisms behind every implementation decision.

## 1. Project foundations

- Initialized a Maven-based Spring Boot project.
- Established the `com.interno.bookshelf` base package.
- Configured application properties using `@ConfigurationProperties`.
- Explored configuration validation with Jakarta Bean Validation.
- Examined conditional bean registration using `@ConditionalOnProperty`.

## 2. Spring MVC — HTTP request processing

### 2.1 The request lifecycle

- **Tomcat:** Receives incoming HTTP requests.
- **DispatcherServlet:** Acts as the central coordinator of Spring MVC.
- **HandlerMapping:** Identifies the appropriate handler for a request.
- **HandlerAdapter:** Invokes the selected handler.
- **HttpMessageConverter:** Converts HTTP message bodies to and from Java objects.
- **Jackson:** Performs JSON serialization and deserialization.

### 2.2 Controllers and HTTP message conversion

Concepts explored:

- `@Controller`
- `@RestController`
- `@RequestMapping` and `@GetMapping`
- `@RequestBody`
- `@ResponseBody`
- Serialization: Java object → JSON.
- Deserialization: JSON → Java object.
- `Content-Type`: Describes the representation being sent.
- `Accept`: Describes the representation the client wants to receive.

### 2.3 Important mental model

When examining a controller method, always ask:

1. What enters the method?
2. What leaves the method?

This helps identify request-body conversion and response-body conversion separately.

## 3. Development principles

- Understand framework mechanisms before relying on annotations.
- Separate responsibilities between application layers.
- Test behavior rather than merely checking whether the application starts.
- Prefer meaningful, incremental Git commits.
- Keep learning experiments distinguishable from production implementation.
- ## Spring MVC — HTTP Request Handling and Validation

### 1. From a Spring Boot application to an HTTP API

Adding `spring-boot-starter-webmvc` introduced Spring MVC and an embedded Tomcat server into the application.

Before this dependency, the application could create a Spring ApplicationContext without exposing HTTP endpoints. With the web starter, Spring Boot detects a servlet-based web application and configures the infrastructure required to receive and process HTTP requests.

Important responsibilities:

- **Tomcat:** receives HTTP requests and manages the servlet container.
- **DispatcherServlet:** acts as the front controller for Spring MVC.
- **HandlerMapping:** identifies the handler that matches an incoming request.
- **HandlerAdapter:** invokes the selected handler.
- **HttpMessageConverter:** reads and writes HTTP message bodies.
- **Jackson:** performs JSON serialization and deserialization through the appropriate converter.

The distinction between HandlerMapping and HandlerAdapter is important: finding a handler and invoking a handler are two different responsibilities.

### 2. Controllers and request mappings

The `@RestController` annotation identifies a Spring MVC controller whose handler return values are written to the HTTP response body by default.

It is conceptually equivalent to:

- `@Controller`
- `@ResponseBody`

`@GetMapping` and `@PostMapping` declare mappings for specific HTTP methods.

A controller can expose multiple endpoints:

- `GET /api/books`
- `POST /api/books`

The controller is discovered through component scanning because it resides under the application's base package.

### 3. Request and response message conversion

A controller method can involve two independent conversions.

For example:

```java
@PostMapping("/api/books")
public Book createBook(@RequestBody Book book) {
    return book;
}
```

The request-processing sequence is:

1. The client sends a JSON request body.
2. `@RequestBody` tells Spring MVC to bind the request body to the Java parameter.
3. An appropriate `HttpMessageConverter` reads the body.
4. Jackson deserializes JSON into a `Book` object.
5. The controller executes.
6. The returned `Book` is written to the response.
7. Jackson serializes the Java object into JSON through an appropriate converter.

The key habit: always examine both sides of a controller method.

- What enters the method?
- What leaves the method?

`@RequestBody` concerns incoming data. `@ResponseBody`, or the response-body behavior provided by `@RestController`, concerns outgoing data.

### 4. Content-Type and Accept

These HTTP headers have different responsibilities.

**Content-Type**

Describes the media type of the request body.

Example:

```http
Content-Type: application/json
```

Spring uses this information when selecting a converter to read the incoming body.

**Accept**

Describes the response media types the client is willing to receive.

Example:

```http
Accept: application/json
```

Spring uses this information when selecting a converter to write the response.

Important HTTP errors:

- `400 Bad Request`: the request cannot be processed, for example because JSON is malformed or deserialization fails.
- `406 Not Acceptable`: Spring cannot produce a response representation compatible with the client's Accept header.
- `415 Unsupported Media Type`: Spring cannot read the request body using its declared Content-Type.

These outcomes depend on the available converters and their configuration.

#### Experiments with response conversion

Returning a Java `String` produced an interesting result:

- `Accept: application/json` produced a response declared as JSON.
- `Accept: text/plain` produced a response declared as plain text.
- `Accept: application/xml` produced a response declared as XML.

However, the body remained the literal text `Books`.

This demonstrated an important distinction: a Content-Type header declares the representation's media type; it does not automatically transform arbitrary text into valid JSON or XML syntax.

Returning a Java `Map` produced different behavior:

- JSON was supported by the configured Jackson converter.
- `text/plain` and XML were not supported for that return type in our configuration, producing `406 Not Acceptable`.

The controller does not need to manually construct JSON. Spring MVC selects a suitable converter based on the Java return type and negotiated media type.

### 5. Modeling the request with a Java record

The `Book` model was introduced as:

```java
public record Book(
        @NotBlank String title,
        @NotBlank String author
) {
}
```

Jackson can deserialize JSON properties into the corresponding record components.

For example:

```json
{
  "title": "Effective Java",
  "author": "Joshua Bloch"
}
```

The JSON property names correspond to the record component names.

At this stage, the model represents incoming and outgoing API data. It is not yet persisted in a database.

### 6. Bean Validation

The Jakarta Bean Validation API allows constraints to be declared on model properties.

`@NotBlank` requires a String to be non-null and contain at least one non-whitespace character.

Examples:

| Value | Result |
|---|---|
| `"Effective Java"` | Valid |
| `""` | Invalid |
| `"   "` | Invalid |
| `null` | Invalid |

Declaring a constraint and triggering validation are separate responsibilities:

- `@NotBlank` declares the validation rule.
- `@Valid` triggers validation of the request object in the controller.

Example:

```java
@PostMapping("/api/books")
public Book createBook(@Valid @RequestBody Book book) {
    return book;
}
```

The relevant processing sequence is:

1. Spring MVC receives the request.
2. Jackson attempts to deserialize the JSON.
3. If deserialization succeeds, Bean Validation evaluates the constraints.
4. If validation succeeds, the controller method executes.
5. If validation fails, Spring raises `MethodArgumentNotValidException` and the controller method is not executed.

This distinguishes three separate stages:

- JSON syntax validity.
- Successful conversion into a Java object.
- Application-level validation.

### 7. Centralized exception handling

Instead of allowing every controller to implement its own validation error handling, we introduced `GlobalExceptionHandler`.

```java
@RestControllerAdvice
public class GlobalExceptionHandler {
    // Exception handling methods
}
```

`@RestControllerAdvice` provides centralized exception handling across REST controllers.

`@ExceptionHandler(MethodArgumentNotValidException.class)` associates a handler method with validation exceptions.

The handler extracts field errors from the exception:

```java
exception.getBindingResult()
        .getFieldErrors()
```

It then collects the field names and their corresponding validation messages into a Map.

This produces a response that identifies exactly which fields failed validation.

### 8. HTTP status versus response body

An important debugging discovery occurred when the exception handler initially returned a `Map` containing:

```json
{
  "status": 400,
  "error": "Validation failed"
}
```

Although the body contained `"status": 400`, the actual HTTP response status was still `200 OK`.

Why?

The Map was simply the response body. Its contents do not determine the HTTP status.

We corrected this by returning `ResponseEntity`:

```java
return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(body);
```

`ResponseEntity` represents the HTTP response, including:

- Status code.
- Headers.
- Body.

The body is still serialized by the appropriate `HttpMessageConverter`, but the HTTP status is explicitly controlled.

This distinction is fundamental: the HTTP status line and the JSON response body are separate parts of an HTTP response.

### 9. Practical verification with curl

We used `curl` to inspect actual HTTP responses.

Useful options:

- `-i`: include response headers in the output.
- `-X`: specify the HTTP method.
- `-H`: add an HTTP header.
- `-d`: provide request data.

Validation tests confirmed:

- Both fields empty: HTTP `400`.
- Only the title empty: HTTP `400`.
- Both fields valid: HTTP `200`.

The invalid requests returned field-specific messages, while the valid request reached the controller and returned a JSON representation of the submitted Book.

### 10. Current implementation and architectural boundaries

At the end of this milestone, BookShelf exposes:

- `GET /api/books`
- `POST /api/books`

The POST endpoint currently returns the submitted Book without persisting it. The GET endpoint returns a hardcoded example.

These are intentional learning-stage implementations, not the final application architecture.

Persistence, service-layer responsibilities, repository abstractions, and a consistent application error model will be introduced in subsequent milestones.

### Key lessons

1. Spring MVC separates request routing, handler invocation, and message conversion.
2. Request deserialization and response serialization are independent operations.
3. `Content-Type` describes incoming data; `Accept` describes acceptable outgoing data.
4. A valid JSON document is not necessarily a valid application request.
5. Declaring validation constraints and triggering validation are separate operations.
6. Centralized exception handling keeps controllers focused on request handling.
7. HTTP status codes must be set on the HTTP response, not merely written into its body.
8. Testing with curl helps distinguish what the server actually sends from what the application intends to send.