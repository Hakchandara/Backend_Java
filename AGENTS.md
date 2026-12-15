# Repository Guidelines

## Project Structure

This workspace contains two independent Spring Boot projects, each with its own Gradle build and wrapper.

- `b02-e1-rest-api/` contains the REST API under `kh.edu.istad.restapi`. Controllers handle HTTP requests, services hold business logic, repositories handle persistence, and MapStruct mappers convert between models and DTOs.
- `b02-e1-spring-ioc-container/` demonstrates bean configuration and dependency injection under `kh.edu.istad.app`.

In each project, Java sources live in `src/main/java`, tests in `src/test/java`, and application configuration in `src/main/resources/application.properties`.

## Build and Run

Use JDK 25 and run the wrapper from the project directory you are changing. On Windows PowerShell, use `.\gradlew.bat` in place of `./gradlew`.

- `./gradlew build` compiles, tests, and packages the project.
- `./gradlew test` runs the project's test suite.
- `./gradlew bootRun` starts the application. The REST API uses port `10003`, and the IoC demo uses port `10000`.

Before running the REST API or its test suite, start a local PostgreSQL instance and create `e1_pg_db`. The default connection points to `localhost:5432`. Override credentials with `SPRING_DATASOURCE_USERNAME` and `SPRING_DATASOURCE_PASSWORD` as needed. Keep personal credentials out of commits.

## Coding Style

Use four spaces for indentation, PascalCase for types, camelCase for methods and fields, and lowercase package names. Follow the REST API's role-based names, such as `UserController`, `UserServiceImpl`, and `UserAddDto`. Match nearby formatting. Neither build configures a formatter or linter.

## Testing

Both projects use JUnit Jupiter and Spring Boot's `@SpringBootTest` for context tests. Mirror production packages under `src/test/java`, name test classes `*Test` or `*Tests`, and name methods for the behavior they check. Run `./gradlew test --tests '*ProductRepositoryTest'` from the REST API project to focus on its repository tests. The builds define no coverage threshold.

## Commits and Pull Requests

Follow the initial commit's `feat:` prefix for feature work and write a short, descriptive subject. In pull requests, identify the affected project, summarize the behavior change, and include test results. Link the issue if one exists. For endpoint changes, include a sample request and expected response.
