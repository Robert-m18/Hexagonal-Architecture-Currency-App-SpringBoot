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

## Hexagonal structure

- **Adapters:** `CurrencyController`, `ApiExceptionHandler` (inbound); `NbpExchangeAdapter`, `FrankfurterExchangeAdapter`, `ConversionHistoryJpaAdapter` (outbound). `NbpConfig` and `FrankfurterConfig` select and configure rate providers; `ConversionHistoryEntity` and `ConversionHistoryJpaRepository` support persistence.
- **Ports:** `CurrencyConversionUseCase`, `CurrencyHistoryUseCase` (inbound); `ExchangeRateProvider`, `ConversionHistoryRepository` (outbound).
- **Application:** `CurrencyConversionService`, `CurrencyHistoryService` implement the use cases.
- **Domain:** `ConversionRecord`, `UnknownCurrencyException`, `RateUnavailableException`.
- **Bootstrap/config:** `HexagonalApplication`, `ClockConfig`.
