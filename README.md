# Backend_Java

Learn Spring Boot in two steps. Start with an in-memory project to see how Spring creates objects and connects them. Then follow a real HTTP request through a controller, a service, a repository, and PostgreSQL.

| Project | What you will learn | Local port |
| --- | --- | --- |
| [Spring IoC Container](b02-e1-spring-ioc-container/) | Beans, dependency injection, startup hooks, and simple JSON endpoints | `10000` |
| [REST API](b02-e1-rest-api/) | Spring Web MVC, validation, DTOs, JPA, PostgreSQL, transactions, and integration tests | `10003` |

## What these projects teach

| Lesson | What you will be able to do |
| --- | --- |
| [Java and Gradle setup](#1-set-up-your-tools) | Configure the IntelliJ SDK, check the Gradle toolchain, and run, build, or test either project. |
| [Spring IoC and beans](#2-learn-spring-ioc-and-dependency-injection) | Explain how Spring creates and manages objects with `@Component`, `@Configuration`, and `@Bean`. |
| [Dependency injection](#2-learn-spring-ioc-and-dependency-injection) | Read constructor and setter injection, choose between beans with `@Primary` and `@Qualifier`, and recognize a startup hook. |
| [PostgreSQL setup and seed data](#3-run-the-rest-api-with-postgresql) | Connect the app to a local database and load repeatable sample data. |
| [Layered REST architecture](#4-follow-a-request-through-the-rest-layers) | Trace a request through the controller, service, repository, and database, then follow the response back. |
| [Spring MVC and validation](#lesson-a-route-bind-and-validate-a-request) | Bind path variables, query parameters, and JSON bodies, and reject invalid input. |
| [DTOs, Lombok, and MapStruct](#lesson-b-use-dtos-mappers-and-annotation-processing) | Define the public JSON shape with records and follow the generated constructors and mapping code. |
| [JPA entities and relationships](#lesson-c-map-java-objects-to-postgresql) | Map classes to tables and identify primary keys, foreign keys, and the owning side of a relationship. |
| [Repository queries](#lesson-d-choose-a-repository-query-style) | Choose between built-in methods, derived queries, native SQL, and JPQL. |
| [Transactions and API errors](#lesson-e-update-data-within-a-transaction) | Update stock in a transaction, check the affected-row count, and interpret `400`, `404`, and `409` responses. |
| [Hands-on API practice](#5-practice-with-the-api) | Create a business and product, update stock, filter products, and inspect requests in Swagger UI. |
| [Automated testing](#6-learn-what-the-tests-prove) | Explain what a startup test proves, write assertions for database behavior, and follow a MockMvc request through the application. |

## 1. Set up your tools

Install **JDK 25** for the Gradle toolchains in both projects. If your computer defaults to Java 27, Gradle can still compile and test with an installed JDK 25. The Windows Java default, IntelliJ's Project SDK, and the Gradle toolchain are three separate settings.

If IntelliJ shows **Project JDK is not defined**, choose **Setup SDK → Add JDK from disk** or select a registered JDK. Open or import each project through its own `build.gradle` to load its dependencies and test configuration.

The commands below use PowerShell. Run the wrapper from the folder of the project you are working on. On macOS or Linux, use `sh ./gradlew` in place of `.\gradlew.bat`.

| Command | What it does |
| --- | --- |
| `.\gradlew.bat -q javaToolchains` | Lists the JDKs Gradle detects. Check for language version 25. |
| `.\gradlew.bat bootRun` | Starts the application in the terminal. Stop it with Ctrl+C. |
| `.\gradlew.bat test` | Runs the project's JUnit tests. |
| `.\gradlew.bat build` | Compiles the project, runs tests, and packages it. |

Each project uses `src/main/java` for Java source, `src/main/resources` for configuration, and `src/test/java` for tests. Each has its own wrapper and can be built independently.

## 2. Learn Spring IoC and dependency injection

From the repository root, start the IoC application in one terminal.

```powershell
cd b02-e1-spring-ioc-container
.\gradlew.bat bootRun
```

Send these requests from another terminal.

```powershell
Invoke-RestMethod http://localhost:10000/api/data
Invoke-RestMethod http://localhost:10000/api/products | ConvertTo-Json -Depth 4
```

The first response contains Apple, Banana, Car, and Door under `data`. The second contains Pro Vida under `data` and High Tech under `data2`. Read the code in this order.

1. [B02E1SpringIocContainerApplication](b02-e1-spring-ioc-container/src/main/java/kh/edu/istad/app/B02E1SpringIocContainerApplication.java) starts Spring. Its constructor receives `MyBean`. After the application context starts, Spring calls the application's `CommandLineRunner.run()`, which uses that bean to print its name.
2. [Database](b02-e1-spring-ioc-container/src/main/java/kh/edu/istad/app/Database.java) is a `@Component` that returns a fixed list from memory. Spring discovers it through component scanning. [ApiController](b02-e1-spring-ioc-container/src/main/java/kh/edu/istad/app/ApiController.java) receives it through an `@Autowired` setter. The controller responds to `GET /api/data` with a map that Spring serializes into JSON.
3. [JavaBeanConfiguration](b02-e1-spring-ioc-container/src/main/java/kh/edu/istad/app/JavaBeanConfiguration.java) demonstrates explicit registration. Its two `@Bean` methods create records of the same Java type. Each generates a UUID when Spring creates the bean, so the IDs stay stable across requests within one application run.
4. [ProductController](b02-e1-spring-ioc-container/src/main/java/kh/edu/istad/app/ProductController.java) demonstrates constructor injection with two candidates of the same type. `@Primary` makes `createProductBean` the default candidate. `@Qualifier("createProductBean2")` selects the named bean for the second parameter.

**Inversion of Control (IoC)** means Spring manages the objects and their lifecycle. A **bean** is an object managed by Spring. **Dependency injection** is how Spring supplies a bean with the other objects it needs. Follow the constructor parameters to see what a class needs before it can work.

## 3. Run the REST API with PostgreSQL

Start PostgreSQL. Use a local development database named `e1_pg_db`. If you have the PostgreSQL command-line tools, create it once with the following command. Replace `postgres` with your local PostgreSQL administrator role if needed.

```powershell
psql -h localhost -U postgres -d postgres -c 'CREATE DATABASE e1_pg_db;'
```

From the repository root, set the connection in the same terminal you use to launch Gradle. Use your own local database password.

```powershell
cd b02-e1-rest-api
$env:SPRING_DATASOURCE_URL = 'jdbc:postgresql://localhost:5432/e1_pg_db'
$env:SPRING_DATASOURCE_USERNAME = 'postgres'
$env:SPRING_DATASOURCE_PASSWORD = Read-Host 'Local PostgreSQL password' -MaskInput
.\gradlew.bat bootRun
```

[Application configuration](b02-e1-rest-api/src/main/resources/application.properties) sets port `10003`, enables SQL logging, and uses `spring.jpa.hibernate.ddl-auto=update` to let Hibernate update the local schema at startup. The database itself must already exist. [UserInitialize](b02-e1-rest-api/src/main/java/kh/edu/istad/restapi/init/UserInitialize.java) creates two demo users when the users table is empty.

For extra sample data, run [dev/seed.sql](b02-e1-rest-api/dev/seed.sql) manually after the app has created its tables. The script uses a transaction, generates UUIDs, finds ISTAD by brand when linking products, and skips duplicates by brand, SKU, or username.

```powershell
# Run from b02-e1-rest-api in a second terminal.
psql -h localhost -U postgres -d e1_pg_db -v ON_ERROR_STOP=1 -f dev/seed.sql
```

Use disposable data in this classroom application. The user endpoints currently have no authentication or authorization, and passwords are stored as plain text. Keep credentials out of commits and use the environment variables to supply local connection settings.

## 4. Follow a request through the REST layers

```mermaid
flowchart LR
    Client["HTTP client"] -->|"JSON request"| Web["Web layer<br/>Controller and request DTO"]
    Web --> Service["Service layer<br/>Rules and transaction"]
    Service --> Repo["Repository layer<br/>Spring Data JPA"]
    Repo --> DB[("PostgreSQL")]
    Repo -->|"Entity or query result"| Service
    Service -->|"Response DTO via mapper"| Web
    Web -->|"JSON response or HTTP status"| Client
```

| Package | Responsibility | Where to start |
| --- | --- | --- |
| `controller` | Routes, request parsing, input validation, status codes, and response headers | [ProductController](b02-e1-rest-api/src/main/java/kh/edu/istad/restapi/controller/ProductController.java) |
| `dto` | Request and response shapes made with Java records | [ProductAddDto](b02-e1-rest-api/src/main/java/kh/edu/istad/restapi/dto/ProductAddDto.java) and [ProductDto](b02-e1-rest-api/src/main/java/kh/edu/istad/restapi/dto/ProductDto.java) |
| `service` and `service.impl` | Service contracts, business rules, and transaction boundaries | [ProductService](b02-e1-rest-api/src/main/java/kh/edu/istad/restapi/service/ProductService.java) and [ProductServiceImpl](b02-e1-rest-api/src/main/java/kh/edu/istad/restapi/service/impl/ProductServiceImpl.java) |
| `repository` | Database reads and writes using repository interfaces and queries | [ProductRepository](b02-e1-rest-api/src/main/java/kh/edu/istad/restapi/repository/ProductRepository.java) |
| `model` | JPA entities, table mappings, and relationships | [Product](b02-e1-rest-api/src/main/java/kh/edu/istad/restapi/model/Product.java) and [Business](b02-e1-rest-api/src/main/java/kh/edu/istad/restapi/model/Business.java) |
| `mapper` | Conversions between entities and DTOs | [ProductMapper](b02-e1-rest-api/src/main/java/kh/edu/istad/restapi/mapper/ProductMapper.java) |
| `exception.handler` | Shared HTTP error responses for explicit service failures | [GlobalExceptionHandler](b02-e1-rest-api/src/main/java/kh/edu/istad/restapi/exception/handler/GlobalExceptionHandler.java) |

### Lesson A. Route, bind, and validate a request

`@RestController` lets Spring MVC serialize a return value as the response body. `@RequestMapping` sets a common path for the class. `@GetMapping`, `@PostMapping`, `@PutMapping`, and `@DeleteMapping` select the HTTP method and endpoint. Follow these inputs in `ProductController`.

- `@PathVariable` reads a value from the URL, such as the UUID in `/products/{id}`.
- `@RequestParam` reads query parameters, such as `available=true`.
- `@RequestBody` binds JSON to a request record. `@Valid` applies Jakarta Bean Validation constraints such as `@NotBlank`, `@NotNull`, `@Size`, and `@PositiveOrZero`.

For `POST /api/v1/products`, Spring checks the body first. The service looks up the requested business, maps the product fields to an entity, sets its business, and persists it. A successful response includes `201 Created`, a `Location` header pointing to the new resource, and a DTO with its `id` and `businessId`.

### Lesson B. Use DTOs, mappers, and annotation processing

The public JSON contract is defined by DTO records. For example, `ProductDto` exposes the business ID, and `UserDto` exposes only the user's ID and full name. This controls which fields cross the HTTP boundary and avoids serializing a bidirectional relationship as nested objects.

Lombok generates entity accessors and constructors at compile time. In controllers and services, `@RequiredArgsConstructor` generates a constructor for the `final` dependencies. MapStruct generates implementations of `@Mapper(componentModel = "spring")` interfaces so they can also be injected as beans. After compilation, look under `b02-e1-rest-api/build/generated/sources/annotationProcessor/java/main` for generated mapper code. The Gradle build configures both annotation processors and the Lombok–MapStruct binding.

### Lesson C. Map Java objects to PostgreSQL

JPA defines entity annotations and persistence APIs. Hibernate implements JPA and translates persistence operations into database queries. PostgreSQL stores the rows and enforces constraints. In a JPA entity, `@Entity` marks a class as persistent, `@Table` maps it to a table, `@Id` marks the primary key, and `@Column` defines properties such as uniqueness, nullability, and length.

| Entity and table | ID | Relationship |
| --- | --- | --- |
| `Business` → `e1_businesses` | JPA-generated UUID | One business can have many products. `mappedBy = "business"` points to the owning field on `Product`. |
| `Product` → `e1_products` | JPA-generated UUID | `@ManyToOne` on `Product.business` owns the relationship and maps the foreign key. |
| `User` → `e1_users` | UUID assigned in Java | The reverse side of a one-to-one relationship with `Customer`. |
| `Customer` → `e1_customers` | Database-generated integer | `@OneToOne` on `Customer.user` owns the foreign key. |

The product uses `BigDecimal` for price. The catalog API validates nonnegative price and quantity, while the database enforces rules such as unique SKUs and brands. `Customer` has an entity and repository for studying relationships.

### Lesson D. Choose a repository query style

`JpaRepository<Product, UUID>` provides common operations such as `findById`, `save`, `findAll`, `count`, and `deleteById`. Spring Data can also derive queries from names. [UserRepository](b02-e1-rest-api/src/main/java/kh/edu/istad/restapi/repository/UserRepository.java) demonstrates that with `existsByUsername` and `findByFullName`.

`ProductRepository` shows two explicit ways to express the same availability filter.

| Query style | Expression | Vocabulary |
| --- | --- | --- |
| Native SQL | `SELECT * FROM e1_products WHERE is_available = ?1 AND quantity > ?2` | PostgreSQL table and column names, with positional parameters |
| JPQL | `SELECT p FROM Product p WHERE p.isAvailable = :isAvailable AND p.quantity > :quantity` | Java entity and property names, with named parameters |

The product endpoint uses the separate `findByFilters` JPQL query. Both query parameters are optional. `available=false` selects unavailable products, and `quantityGreaterThan=10` excludes products with exactly 10 units. Compare the query text with the SQL logged by Hibernate when you call the endpoint.

### Lesson E. Update data within a transaction

Follow `PUT /api/v1/products/{id}/quantity` from the controller to the repository.

1. `ProductQuantityUpdateDto` requires a nonnegative integer.
2. The service calls `updateProductQuantity` in a write transaction. The repository uses a parameterized JPQL `UPDATE` with `@Modifying`.
3. `flushAutomatically` sends pending entity changes to the database before the update. `clearAutomatically` clears managed entities after the bulk update so a subsequent lookup can read fresh state.
4. The update returns an affected-row count. The service turns zero into `404`. A successful update returns `204 No Content`.

Sending `{"quantity":12}` sets the stock to 12. Sending it again leaves the stock at 12. For a future stock-adjustment operation, use an arithmetic update in the database so concurrent adjustments can apply without overwriting each other.

Business and product creation use `saveAndFlush` so the service can handle database uniqueness failures during the request. A duplicate brand or SKU becomes `409 Conflict`. The shared exception handler turns those explicit errors, and service-level `404` errors, into a response with HTTP status and a problem detail.

## 5. Practice with the API

All routes in the table start with `/api/v1` on port `10003`.

| Resource | Requests | What to observe |
| --- | --- | --- |
| Businesses | `GET /businesses`, `GET /businesses/{id}`, `POST /businesses` | Create a business, then use its ID for a product. |
| Products | `GET /products`, `GET /products/{id}`, `POST /products`, `PUT /products/{id}/quantity` | List filters, create a product, and set its quantity. |
| Users | `GET /users`, `GET /users/{id}`, `POST /users`, `PUT /users/{id}`, `DELETE /users/{id}`, `GET /users/count` | Practice CRUD. Update accepts `fullName`, and count returns an object containing `count`. |

Run this PowerShell exercise with the REST API running. It creates a business and a product with unique values so you can repeat the exercise.

```powershell
$api = 'http://localhost:10003/api/v1'
$suffix = [guid]::NewGuid().ToString('N').Substring(0, 8)

$businessBody = @{
    brand = "Student Coffee $suffix"
    isActive = $true
} | ConvertTo-Json
$business = Invoke-RestMethod -Uri "$api/businesses" -Method Post -ContentType 'application/json' -Body $businessBody

$productBody = @{
    skuCode = "COF-$suffix"
    name = 'Iced Latte'
    price = 5000
    quantity = 10
    isAvailable = $true
    businessId = $business.id
} | ConvertTo-Json
$product = Invoke-RestMethod -Uri "$api/products" -Method Post -ContentType 'application/json' -Body $productBody

$productUrl = "$api/products/$($product.id)"
$response = Invoke-WebRequest -Uri "$productUrl/quantity" -Method Put -ContentType 'application/json' -Body '{"quantity":12}'
$response.StatusCode
(Invoke-RestMethod -Uri $productUrl).quantity
Invoke-RestMethod -Uri "$api/products?available=true&quantityGreaterThan=10"
Invoke-RestMethod -Uri "$api/users/count"
```

You should see `204` for the update and `12` for the quantity on the next read. To study error paths, try a negative quantity for `400`, an unused UUID for `404`, or send the same product creation request twice for `409`. With the app running, you can try requests in [Swagger UI](http://localhost:10003/swagger-ui/index.html) and inspect the [OpenAPI JSON](http://localhost:10003/v3/api-docs).

## 6. Learn what the tests prove

Run each command from its project folder. Keep PostgreSQL running for the REST tests and point the datasource at a disposable test database. Spring Boot can update the schema and create demo users when it starts the test context.

```powershell
# In either project
.\gradlew.bat test

# In b02-e1-rest-api
.\gradlew.bat test --tests '*ProductRepositoryTest'
.\gradlew.bat test --tests '*CatalogApiTests'
```

| Test | What it demonstrates |
| --- | --- |
| [IoC context test](b02-e1-spring-ioc-container/src/test/java/kh/edu/istad/app/B02E1SpringIocContainerApplicationTests.java) | A Spring context can start and wire its beans. The test body contains no HTTP assertions. |
| [REST context test](b02-e1-rest-api/src/test/java/kh/edu/istad/restapi/B02E1RestApiApplicationTests.java) | The REST context can start with the configured database. |
| [ProductRepositoryTest](b02-e1-rest-api/src/test/java/kh/edu/istad/restapi/repository/ProductRepositoryTest.java) | The SQL and JPQL examples run and print matching rows. The quantity test creates its own row, asserts one update and a persisted quantity of 12, and rolls back the fixture. |
| [CatalogApiTests](b02-e1-rest-api/src/test/java/kh/edu/istad/restapi/controller/CatalogApiTests.java) | MockMvc sends requests through Spring MVC to the services and PostgreSQL. Assertions cover creation, filtering boundaries, quantity updates, validation, conflicts, and counting users. |

Open `build/reports/tests/test/index.html` in the project you tested. A passing startup test shows that the context starts. A behavioral test needs assertions on the results a caller can observe. For a practice exercise, replace the print-only repository examples with assertions against known fixtures, and cover available, unavailable, and exact-threshold products.

## Troubleshooting

| Symptom | What to check |
| --- | --- |
| Gradle cannot find a Java 25 installation | Check `.\gradlew.bat -q javaToolchains` and install JDK 25 if it is absent. |
| IntelliJ shows an undefined SDK or unresolved imports | Assign the Project SDK and reload the Gradle project. Check that you imported the project folder with its own build file. |
| PostgreSQL connection is refused | Check that PostgreSQL is running and that the datasource URL points to its host and port. |
| PostgreSQL rejects the login or the database is missing | Verify the local role, password, and database name in the environment variables. |
| The product list is empty | Create a product through the API or run the seed script. Then check whether a filter excludes it. |
