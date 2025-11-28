# FiPrices

FiPrices is a Spring Boot application that imports Finnish electricity spot prices from ENTSO-E, stores them in a PostgreSQL database (Supabase), and provides REST endpoints for retrieving hourly prices and calculating averages.

## Features

- Imports day-ahead electricity prices (document type A44) from ENTSO-E.
- Stores prices as cents per kWh, VAT included.
- Supports hourly and quarter-hour data.
- Calculates averages for selected hours (default 9–22).
- Provides REST API endpoints for price data.
- Uses Spring Security with basic authentication.
- Supports two profiles:
  - `dev`: H2 in-memory
  - `prod`: Supabase PostgreSQL

## How to Run (Development Mode)

No external database is required.

```
./mvnw spring-boot:run
```

This uses the H2 in-memory database.

## How to Run (Production Mode)

Set the profile and ENTSO-E API token:

```
SPRING_PROFILES_ACTIVE=prod \
ENTSOE_API_TOKEN=YOUR_API_TOKEN \
./mvnw spring-boot:run
```

The PostgreSQL connection details are defined in `application-prod.properties`.

## Importing Data

Only admin users can perform imports.  
Default credentials:
- Username: admin  
- Password: admin123

### Import a single month
```
POST /api/admin/import/{year}/{month}
```

Example:
```
curl -u admin:admin123 -X POST "http://localhost:8080/api/admin/import/2024/10"
```

### Import last N years
```
POST /api/admin/import-last-years/{years}
```

## Public Price Endpoints

- `GET /api/prices/all`
- `GET /api/prices/month/{year}/{month}`
- `GET /api/prices/month/{year}/{month}/average`
- `GET /api/prices/day/{year}/{month}/{day}/average`

## VAT and Hour Filtering

- VAT multiplier: `1.255`
- Average calculations use hours 9–22 by default (can be changed in `PriceStatisticsServiceImpl`).

## Security

Two in-memory users:
- `student` / `password` (USER role)
- `admin` / `admin123` (ADMIN role)

## Database

- Dev mode uses H2.
- Prod mode uses Supabase PostgreSQL.
- Stores raw hourly or quarter-hour price data exactly as received from ENTSO-E.

## Project Structure

- `controller` – REST controllers
- `service` – services for import and statistics
- `repository` – Spring Data JPA repository
- `model` – entity classes
- `config` – WebClient configuration for ENTSO-E

## Requirements

- Java 17+
- Maven
- ENTSO-E API token (for production mode)