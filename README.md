# Coffee Shop Aggregator

Spring Boot service that fetches raw coffee shop data from the Google Places API. It supports town-name text search and GPS-based nearby search, and exposes a stable JSON contract for downstream recommendation services.

## Features

- **Town search** — natural-language queries such as `coffee shop in Shah Alam`
- **GPS nearby search** — location-biased results within a configurable radius
- **Pagination** — `limit` parameter (default `20`, max `50`)
- **Caching** — Caffeine-backed cache with a 10-minute TTL for town and GPS queries
- **Resilience** — configurable HTTP timeouts, retry with backoff, and lightweight in-memory circuit behavior after repeated upstream failures

## Tech Stack

- Java 17
- Spring Boot 3.2
- Gradle
- Google Places API (Text Search)
- Caffeine cache

## Prerequisites

- Java 17 or later
- A [Google Places API key](https://developers.google.com/maps/documentation/places/web-service/get-api-key) with Places API (New) enabled

## Configuration

Set the required environment variable:

```bash
export GOOGLE_PLACES_API_KEY=<your-google-places-api-key>
```

On Windows PowerShell:

```powershell
$env:GOOGLE_PLACES_API_KEY = "<your-google-places-api-key>"
```

Main configuration lives in `src/main/resources/application.yml`. You can tune retries, timeouts, circuit settings, cache behavior, and the server port there.

| Setting | Default |
|---------|---------|
| Server port | `8081` |
| Cache TTL | 10 minutes |
| Connect timeout | 3000 ms |
| Read timeout | 5000 ms |
| Max retries | 2 |

## Run

```bash
./gradlew bootRun
```

On Windows PowerShell:

```powershell
.\gradlew.bat bootRun
```

The service starts on `http://localhost:8081` by default.

## API

### Search by town

```
GET /api/v1/coffee-shops/search?town=<townName>&limit=<1..50>
```

Example:

```
GET /api/v1/coffee-shops/search?town=Petaling%20Jaya&limit=15
```

### Search nearby (GPS)

```
GET /api/v1/coffee-shops/search/nearby?lat=<latitude>&lng=<longitude>&radiusMeters=<100..50000>&limit=<1..50>
```

Example:

```
GET /api/v1/coffee-shops/search/nearby?lat=3.1390&lng=101.6869&radiusMeters=3000&limit=20
```

### Response shape

```json
{
  "town": "Petaling Jaya",
  "total": 15,
  "shops": [
    {
      "id": "ChIJ...",
      "name": "Example Coffee",
      "address": "123 Main St, Petaling Jaya",
      "latitude": 3.1073,
      "longitude": 101.6067,
      "rating": 4.5,
      "userRatingCount": 120,
      "mapsUrl": "https://maps.google.com/..."
    }
  ]
}
```

## Integration with Recommendation Service

The recommendation API is wired to consume this response shape directly. A search service can forward fields as:

| Recommendation request field | Aggregator response field |
|------------------------------|---------------------------|
| `recommendationRequest.aggregation.town` | `CoffeeShopResponse.town` |
| `recommendationRequest.aggregation.total` | `CoffeeShopResponse.total` |
| `recommendationRequest.aggregation.shops` | `CoffeeShopResponse.shops` |

This keeps DTO naming and JSON fields consistent between services.

## Why Google Places API

For town-name input, Google Places Text Search is a good fit because:

- It supports natural text search such as `coffee shop in Shah Alam`
- It returns metadata useful for recommendation and ranking (name, address, rating, location, Maps URL)
- It scales globally and also supports the GPS-based nearby search flow

## Testing

```bash
./gradlew test
```

On Windows:

```powershell
.\gradlew.bat test
```

## Logging

Logs are written to the console and to a rolling file. Defaults are configured in `application.yml`:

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

## Project Layout

```
src/main/java/com/blackcoffee/aggregator/
├── coffee/                  # REST API and aggregation logic
├── integration/googleplaces/  # Google Places client and resilience
├── config/                  # External service configuration
└── common/                  # Shared exception handling
```

## License

See repository settings for license information.
