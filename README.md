# Currency Conversion API

![Java 21](https://img.shields.io/badge/Java-21-blue?logo=openjdk&logoColor=white)
![Spring Boot 4.2.0](https://img.shields.io/badge/Spring%20Boot-4.2.0-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL 17](https://img.shields.io/badge/PostgreSQL-17-4169E1?logo=postgresql&logoColor=white)

A Spring Boot REST API that converts currencies to PLN. Exchange rates come from NBP by default, and each conversion is stored in PostgreSQL.

## Requirements

- Java 21
- Docker with Docker Compose
- Internet access for the exchange-rate provider

## Run

From the project directory, start PostgreSQL and the application:

```powershell
docker compose up -d
.\mvnw.cmd spring-boot:run
```

The database is created and migrated automatically. No environment variables or `.env` file are needed for local use: Docker Compose and Spring Boot both use the default password `change-me`. If you change the database password, update both `docker-compose.yml` and `src/main/resources/application.yaml` to match.

Convert an amount with:

```text
GET http://localhost:8080/convert?amount=100&currency=USD
```

To use Frankfurter instead of NBP, set `rates.provider` to `frankfurter` in `src/main/resources/application.yaml`.

## Run the Docker image

Start PostgreSQL, then build the application image locally.

```powershell
docker compose up -d postgres
docker build -t currency-api .
```

On Linux, use the same commands:

```bash
docker compose up -d postgres
docker build -t currency-api .
```

Run the app container and connect it to PostgreSQL on your machine. In PowerShell:

```powershell
docker run --rm --name currency-api -p 8080:8080 --add-host=host.docker.internal:host-gateway -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/currency -e SPRING_DATASOURCE_USERNAME=postgres -e SPRING_DATASOURCE_PASSWORD=change-me currency-api
```

On Linux, use:

```bash
docker run --rm --name currency-api -p 8080:8080 --add-host=host.docker.internal:host-gateway -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/currency -e SPRING_DATASOURCE_USERNAME=postgres -e SPRING_DATASOURCE_PASSWORD=change-me currency-api
```

To run an image published to GitHub Container Registry, pull a published version tag and use that image name in place of `currency-api`. PowerShell:

```powershell
docker pull ghcr.io/robert-m18/hexagonal-architecture-currency-app-springboot:<version>
```

Linux:

```bash
docker pull ghcr.io/robert-m18/hexagonal-architecture-currency-app-springboot:<version>
```

For example, replace `<version>` with a tag such as `v1.0.0`. If the package is private, authenticate first with `docker login ghcr.io`.

## Hexagonal structure

- **Adapters:** `CurrencyController`, `ApiExceptionHandler` (inbound); `NbpExchangeAdapter`, `FrankfurterExchangeAdapter`, `ConversionHistoryJpaAdapter` (outbound). `NbpConfig` and `FrankfurterConfig` select and configure rate providers; `ConversionHistoryEntity` and `ConversionHistoryJpaRepository` support persistence.
- **Ports:** `CurrencyConversionUseCase`, `CurrencyHistoryUseCase` (inbound); `ExchangeRateProvider`, `ConversionHistoryRepository` (outbound).
- **Application:** `CurrencyConversionService`, `CurrencyHistoryService` implement the use cases.
- **Domain:** `ConversionRecord`, `UnknownCurrencyException`, `RateUnavailableException`.
- **Bootstrap/config:** `HexagonalApplication`, `ClockConfig`.
