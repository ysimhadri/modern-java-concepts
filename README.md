# Modern Java Concepts - Spring Boot Project

## Overview
This Spring Boot project demonstrates modern Java features (Java 21) including virtual threads, pattern matching, records, sealed classes, reactive programming, and functional programming patterns for interview preparation.

## Key Features Implemented

### 1. Rate Limiting with Virtual Threads
- Custom rate limiting service using Bucket4j
- Virtual thread execution for async operations
- Request interceptor for API rate limiting
- Cleanup mechanism for expired buckets

### 2. Modern Java Features (Java 21)
- **Records**: Immutable data carriers (`User`, `Event`, `Result`)
- **Sealed Classes**: Controlled inheritance hierarchy (`Event` interface)
- **Pattern Matching**: Switch expressions with pattern guards
- **Virtual Threads**: Lightweight concurrency model

### 3. REST API Examples
- User CRUD operations
- Async endpoints with CompletableFuture
- Request/Response validation
- Virtual thread execution

### 4. Reactive Programming
- WebFlux integration
- Server-Sent Events (SSE)
- Backpressure handling
- Reactive streams composition
- Parallel processing with schedulers

### 5. Functional Programming Patterns
- Monads and functors
- Currying and partial application
- Memoization
- Tail recursion optimization
- Higher-order functions
- Stream operations
- Lens pattern for immutable updates

## Project Structure
```
src/main/java/com/interview/modernjava/
├── ModernJavaApplication.java       # Main Spring Boot application
├── controllers/
│   ├── UserController.java         # REST endpoints for user management
│   └── ReactiveController.java     # Reactive streaming endpoints
├── models/
│   ├── User.java                   # Record for user data
│   ├── UserRole.java              # User role enumeration
│   ├── Event.java                 # Sealed interface for events
│   └── Result.java                # Functional result type
├── services/
│   ├── UserService.java           # User business logic
│   ├── PatternMatchingService.java # Pattern matching examples
│   └── ReactiveEventService.java  # Reactive event processing
├── ratelimit/
│   ├── RateLimitService.java      # Rate limiting implementation
│   ├── RateLimitInterceptor.java  # HTTP interceptor
│   └── RateLimitConfig.java       # Configuration
└── functional/
    ├── FunctionalPatterns.java    # Functional programming patterns
    └── FunctionalService.java     # Functional service examples
```

## Prerequisites
- Java 21 or higher
- Maven 3.8+

## Running the Application

1. **Build the project:**
```bash
mvn clean install
```

2. **Run the application:**
```bash
mvn spring-boot:run
```

The application will start on port 8080.

## API Endpoints

### User Management
- `GET /api/users` - Get all users
- `GET /api/users/{id}` - Get user by ID
- `POST /api/users` - Create new user
- `PUT /api/users/{id}` - Update user
- `DELETE /api/users/{id}` - Delete user
- `GET /api/users/search` - Search users
- `GET /api/users/active` - Get active users (virtual threads)

### Reactive Endpoints
- `GET /api/reactive/stream` - Stream events (SSE)
- `GET /api/reactive/numbers` - Stream numbers
- `GET /api/reactive/sse` - Server-sent events
- `POST /api/reactive/publish` - Publish event
- `GET /api/reactive/subscribe` - Subscribe to events

## Testing Rate Limiting

Rate limits are applied to `/api/**` endpoints (except `/api/public/**`).

Test with curl:
```bash
# Make multiple requests quickly
for i in {1..15}; do curl -X GET http://localhost:8080/api/users; done
```

Check response headers:
- `X-Rate-Limit-Remaining`: Remaining tokens
- `X-Rate-Limit-Retry-After`: Retry after (seconds)

## Interview Topics Covered

### Concurrency
- Virtual threads vs platform threads
- CompletableFuture
- Reactive streams
- Thread pools and executors

### Design Patterns
- Singleton (Spring beans)
- Factory pattern
- Strategy pattern
- Observer pattern (reactive)

### Functional Programming
- Pure functions
- Immutability
- Higher-order functions
- Lazy evaluation
- Monads and functors

### Spring Boot Features
- Dependency injection
- AOP (Aspect-Oriented Programming)
- Configuration management
- REST API development
- Reactive programming

### Java 21 Features
- Pattern matching for switch
- Record patterns
- Sealed classes
- Virtual threads
- Enhanced switch expressions

## Configuration

Application configuration in `application.yml`:
```yaml
rate-limiting:
  default:
    capacity: 10
    refill-tokens: 10
    refill-period-seconds: 1
```

## Performance Considerations

- Virtual threads provide better scalability for I/O-bound operations
- Reactive streams handle backpressure automatically
- Memoization reduces redundant calculations
- Rate limiting prevents API abuse

## Best Practices Demonstrated

1. **Immutability**: Using records and functional patterns
2. **Type Safety**: Sealed classes and pattern matching
3. **Error Handling**: Result type and Optional
4. **Async Programming**: CompletableFuture and reactive streams
5. **Resource Management**: Proper cleanup and shutdown hooks
6. **Testing**: Unit and integration test structure

## Further Reading
- [Java 21 Features](https://openjdk.org/projects/jdk/21/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Project Reactor](https://projectreactor.io/)
- [Virtual Threads (JEP 444)](https://openjdk.org/jeps/444)