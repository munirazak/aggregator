# Data Aggregation Service

Spring Boot service for fetching raw coffee shop data by town name and GPS.

## Why Google Places API

For this phase (town-name input), Google Places Text Search is a good fit because:

- It supports natural text search such as `coffee shop in Shah Alam`.
- It returns place metadata that is useful for later recommendation/ranking (name, address, rating, location, maps URL).
- It scales globally and can later support your GPS-based search flow as well.

## Endpoints

- Town search:
  - `GET /api/v1/coffee-shops/search?town=<townName>&limit=<1..50>`
- GPS nearby search:
  - `GET /api/v1/coffee-shops/search/nearby?lat=<latitude>&lng=<longitude>&radiusMeters=<100..50000>&limit=<1..50>`

Examples:

- `GET /api/v1/coffee-shops/search?town=Petaling Jaya&limit=15`
- `GET /api/v1/coffee-shops/search/nearby?lat=3.1390&lng=101.6869&radiusMeters=3000&limit=20`

## Implemented Features

- Pagination/limit:
  - `limit` request parameter added (default `20`, max `50`).
- Caching:
  - Town and GPS queries are cached using Caffeine for 10 minutes.
- Resilience:
  - Configurable HTTP connect/read timeout.
  - Retry with backoff for transient upstream errors.
  - Lightweight in-memory circuit behavior after repeated failures.
- GPS-ready API:
  - Added nearby endpoint and Google Places request shape using location bias.

## Contract For Recommendation Service

The recommendation API is wired to consume this service response shape directly.
Search Service can forward the aggregation response as:

- `recommendationRequest.aggregation.town` <- `CoffeeShopResponse.town`
- `recommendationRequest.aggregation.total` <- `CoffeeShopResponse.total`
- `recommendationRequest.aggregation.shops` <- `CoffeeShopResponse.shops`

This keeps DTO naming and JSON fields consistent between services.

## Configuration

Set environment variable:

- `GOOGLE_PLACES_API_KEY=<your-google-places-api-key>`

Main config is in `src/main/resources/application.yml`.
You can tune retries, timeouts, and circuit settings there.

## Logging

Logs are written to the console and to a rolling file. Defaults are in `application.yml` and can be overridden in `application.yml` or `application.properties`.

```yaml
logging:
  file:
    path: ./logs
    name: ${logging.file.path}/aggregator.log
  level:
    com.blackcoffee.aggregator: INFO
```

Examples:

- Change log directory: `logging.file.path=/var/log/aggregator`
- Change log file: `logging.file.name=/var/log/aggregator/service.log`
- Enable debug logs: `logging.level.com.blackcoffee.aggregator=DEBUG`

## Run

```bash
./gradlew bootRun
```

On Windows PowerShell:

```powershell
.\gradlew.bat bootRun
```

