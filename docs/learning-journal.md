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