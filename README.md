# Wildfire Risk Detector (California)

A weather-based wildfire danger monitoring application scoped to California, built with a React frontend, an interactive Leaflet map, and a Java REST API.

The application retrieves live weather data from Open-Meteo and calculates the Fosberg Fire Weather Index (FFWI) for seven California monitoring locations.

Rather than tracking active wildfires or predicting ignition probability, the application evaluates atmospheric conditions that contribute to wildfire danger.

## Project Layout

```text
wildfire-risk-prediction/
  backend/
    src/
      main/java/com/wildfire/tracker/
        controller/
        model/
        prediction/
        service/
      test/java/com/wildfire/tracker/
        prediction/
        service/
  frontend/
```

## Technologies

- Java 11+
- Java HttpServer and HttpClient
- React
- Vite
- Leaflet
- OpenStreetMap
- Open-Meteo Weather API

## Wildfire Danger Model

The application uses the **Fosberg Fire Weather Index (FFWI)** as its initial scientific baseline.

FFWI estimates weather-related fire danger using three atmospheric variables:

- Air temperature (°F)
- Relative humidity (%)
- Wind speed (mph)

The model calculates equilibrium moisture content using temperature and relative humidity, applies a moisture damping coefficient, and incorporates wind speed to produce a fire weather index.

The implemented index is calculated as:

```text
FFWI = η × sqrt(1 + U²) / 0.3002
```

Where:

- η is the moisture damping coefficient.
- U is wind speed in miles per hour.

The implementation constrains moisture content to the range 0–30 and the final index to 0–100.

FFWI was selected as an initial baseline because it is computationally inexpensive, interpretable, and can be calculated using current weather observations without requiring historical weather records.

### Fire Danger Classification

| FFWI Score | Classification |
|---|---|
| 0–24 | Low |
| 25–49 | Moderate |
| 50–74 | High |
| 75–100 | Extreme |
| Unavailable | Insufficient data |

These classification thresholds are provisional application-defined categories and have not been regionally calibrated or validated against historical California wildfire events.

## System Architecture

```text
Open-Meteo API
      |
WeatherService
      |
RiskZoneService <--- WildfireRiskModel
      |                     |
      |                FosbergModel
      |
Java REST API
      |
React Frontend
      |
Leaflet Map + Sidebar
```

The prediction layer uses the Strategy design pattern through the `WildfireRiskModel` interface.

`FosbergModel` implements this interface, allowing alternative wildfire danger models to be introduced without restructuring the REST API or frontend.

Constructor dependency injection also allows the weather service to be substituted during testing.

## Running the Backend

The backend uses the JDK's built-in HttpServer and HttpClient. Maven and Spring Boot are not required.

From the project root:

```bash
cd backend
mkdir -p out
javac -d out $(find src -name "*.java")
java -cp out com.wildfire.tracker.controller.ApiServer
```

The server starts at http://localhost:8080.

An internet connection is required to retrieve live weather data.

### API Endpoints

```text
GET /api/health
GET /api/risk-zones
```

Example:

```bash
curl http://localhost:8080/api/risk-zones
```

The existing `riskPct` JSON field represents the rounded FFWI score, not a percentage probability. The field name is retained for API compatibility.

## Running the Frontend

From the project root:

```bash
cd frontend
npm install
npm run dev
```

The frontend is also hosted at:

https://antonwontonn.github.io/wildfire-risk-prediction/

Live weather-based scores require a running, reachable backend.

## Testing

From the backend directory:

```bash
javac -d out $(find src -name "*.java")
```

Run the Fosberg model tests:

```bash
java -cp out com.wildfire.tracker.prediction.FosbergModelTest
```

Run the risk zone service tests:

```bash
java -cp out com.wildfire.tracker.service.RiskZoneServiceTest
```

Tests cover:

- Baseline FFWI calculations
- Temperature and wind input validation
- Humidity sensitivity and equation boundaries
- Wind sensitivity and zero-wind conditions
- Extreme weather and score clamping
- Invalid and missing weather inputs
- Individual weather request failure isolation

The service-level tests use simulated weather data and do not require an external API connection.

## Implemented Features

- Interactive California map with seven monitoring locations.
- Live temperature, humidity, and wind data from Open-Meteo.
- Weather-based fire danger calculations using FFWI.
- Color-coded and dynamically sized map markers.
- Collapsible sidebar with locations sorted by fire danger.
- Weather observation timestamps.
- Explicit unavailable states for failed weather requests.
- Independent handling of individual location failures.
- Frontend error handling when the backend is unavailable.

Missing weather values and unavailable fire danger scores are represented as `null` rather than fabricated measurements.

## Limitations and Future Work

FFWI measures weather-related fire danger and does not directly estimate the probability of wildfire ignition.

The current implementation does not account for:

- Historical precipitation and drought conditions
- Vegetation and fuel characteristics
- Terrain and elevation effects
- Human-caused or natural ignition sources
- Regional calibration of fire danger classifications

Future development may include historical wildfire validation, additional environmental datasets, alternative fire danger models, expanded geographic coverage, and production backend deployment.

## Scientific References

- [Fosberg (1978) - Weather in Wildland Fire Management: The Fire Weather Index](https://www.frames.gov/catalog/27085)
- [NOAA National Severe Storms Laboratory - Fosberg Fire Weather Index](https://cbwofs.nssl.noaa.gov/product-description)
- [Swiss Federal Institute for Forest, Snow and Landscape Research - FFWI Formulation](https://wikifire.wsl.ch/tiki-indexb1d5.html?page=Fosberg+fire+weather+index&structure=Fire)
- [NCAR - Fire Weather Indices and Alternative Models](https://github.com/NCAR/fire-indices)
