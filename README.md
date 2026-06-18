# spring-ddd-lib

A Spring/Java **DDD kernel** distilled from the `src/libs` building blocks of the
[Domain-Driven Hexagon](../domain-driven-hexagon) (TypeScript/NestJS) project.

This is intentionally small. A faithful 1:1 port of the TS `libs` re-implements a
lot of infrastructure that **Spring already ships better** (pagination, error
bodies, logging, validation, request context). So only the genuine *domain*
tactical patterns were kept; everything with a first-class Spring/Java equivalent
was removed and is listed below with its replacement.

Pure JDK, **zero external runtime dependencies**, targets **Java 25** / Maven.

```
mvn test     # builds & passes on JDK 25/26
```

## What's kept (the kernel)

| Java (`com.ddd.lib.…`) | Why it stays |
|---|---|
| `ddd.Entity` + `ddd.CreateEntityProps` | Identity-based equality, the `validate()` invariant hook, created/updated tracking. Spring has no equivalent. |
| `ddd.AggregateRoot` | **Records** domain events (does not publish them — see below). |
| `ddd.ValueObject` + `ddd.DomainPrimitive` | Standardizes the `validate()` hook + empty-check over single/composite VOs. (A bare `record` is also a perfectly good value object.) |
| `ddd.DomainEvent` + `ddd.DomainEventMetadata` | Domain event identity + correlation/causation metadata. |
| `exceptions.ExceptionBase` + `ExceptionCodes` + 6 concrete exceptions | Framework-agnostic domain exception hierarchy carrying a stable transport-safe `code`. |

## What was removed, and what to use instead

| Removed (was a port of) | Use the Spring/Java built-in |
|---|---|
| `Paginated`, `PaginatedQueryParams`, `PaginatedQueryBase`, `OrderBy`, `Direction`, `QueryBase` | **`Page<T>` / `Slice<T>`, `Pageable` / `PageRequest`, `Sort` / `Sort.Direction`** (`org.springframework.data.domain`) |
| `RepositoryPort` (generic CRUD + `transaction()`) | **`CrudRepository` / `PagingAndSortingRepository` / `JpaRepository`**; `@Transactional` / `TransactionTemplate`. Define per-aggregate domain ports if you want hexagonal purity. |
| `Mapper` | **MapStruct** (generate mapper impls) |
| `Command` / `CommandMetadata` | Belongs to your **Spring CQRS library** — don't duplicate it here. A command is a `record` implementing your CQRS marker. |
| `LoggerPort` | **SLF4J** (`@Slf4j`) — it already *is* the JVM logging port. |
| `Guard` | **`java.util.Objects`, `org.springframework.util.Assert`, `StringUtils.hasText`**, and **Jakarta Bean Validation** (`@NotNull`, `@NotEmpty`, `@Size`) at the boundary. |
| `RequestContextService` / `AppRequestContext` | **MDC** (correlation logging) + **Micrometer Tracing** (distributed correlation) + **`RequestContextHolder` / `@RequestScope`** (request data) |
| `SerializedException`, `ApiErrorResponse` | **`ProblemDetail`** (`org.springframework.http`, RFC 9457) built by a `@RestControllerAdvice` |
| `ResponseBase`, `IdResponse`, `PaginatedResponseDto` | **`ResponseEntity<T>`** + plain DTO `record`s; **`Page<T>`** for paginated bodies |
| `ConvertPropsToObject` | Jackson `ObjectMapper` / record `toString()` |
| `types/*`, `decorators/{final,frozen}`, `dotenv` | Java generics / `final` / records; Spring `application.yml` |

## Wiring the kept pieces into Spring

- **Domain events** — `AggregateRoot` only *collects* events (via `registerEvent`).
  A persistence adapter publishes them after a successful save:
  ```java
  aggregate.getDomainEvents().forEach(publisher::publishEvent); // ApplicationEventPublisher
  aggregate.clearDomainEvents();
  ```
  Or extend Spring Data's `AbstractAggregateRoot` instead and let `@DomainEvents`
  auto-publish on save (accepts coupling to Spring Data).
- **Exceptions → HTTP** — map `ExceptionBase.getCode()` / `getMessage()` /
  `getMetadata()` to a `ProblemDetail` in a `@RestControllerAdvice`, attaching the
  correlation id from `MDC`.
- **Correlation id** — set it in `MDC` (and/or Micrometer Tracing) in a request
  filter; stamp it onto `DomainEventMetadata` in the publisher if you externalize
  events.

## Layout

```
src/main/java/com/ddd/lib/
  ddd/          Entity, CreateEntityProps, AggregateRoot, ValueObject,
                DomainPrimitive, DomainEvent, DomainEventMetadata
  exceptions/   ExceptionBase, ExceptionCodes, + 6 concrete exceptions
```
# spring-ddd-base
