# EchoMine Backend

EchoMine is a Spring Boot REST API for receiving environmental readings from a mine sensor or a
simulator. The current endpoint validates readings and logs accepted values; it does not persist
them yet.

## Requirements

- JDK 21

## Run locally

```bash
./mvnw spring-boot:run
```

The API starts on `http://localhost:8080`. Run the automated tests with:

```bash
./mvnw test
```

## Submit a sensor reading

Send a JSON object to `POST /api/sensor-data`:

```bash
curl -i http://localhost:8080/api/sensor-data \
  -H 'Content-Type: application/json' \
  -d '{
    "temperature": 45.6,
    "sensorId": "MINE-001",
    "gasLevel": 78.9,
    "vibration": 2.3,
    "pressure": 101325,
    "timestamp": "2026-12-23T10:15:30"
  }'
```

All six fields are required. `sensorId` must be non-blank and no longer than 64 characters.
Temperature must be between -80 and 150 °C, gas level and vibration
must be zero or greater, pressure must be greater than zero, and `timestamp` must use the ISO local
date-time format (`yyyy-MM-dd'T'HH:mm:ss`). Invalid or incomplete readings receive HTTP 400.
Accepted readings receive HTTP 200.

Fetch recent readings for a dashboard with `GET /api/sensor-data?limit=50`. The limit is optional,
defaults to 50, and accepts values from 1 to 100. Results are newest first.
`GET /api/sensor-data/summary` returns total readings, distinct sensor count, and the latest
measurement timestamp for dashboard overview cards.

The success body confirms the sensor and timestamp, for example:

```json
{
  "message": "Sensor data received successfully",
  "readingId": 42,
  "sensorId": "MINE-001",
  "timestamp": "2026-12-23T10:15:30",
  "receivedAt": "2026-12-27T19:30:00Z"
}
```

Validation failures receive HTTP 400 with a `message` and a `fieldErrors` object keyed by field
name, so a client can identify and correct each invalid value. Missing or malformed JSON also
receives HTTP 400 with the same response shape and an empty `fieldErrors` object.

## Project status

## Dashboard

Open `http://localhost:8080/` after starting the app. The dashboard shows distinct sensor IDs,
total readings, the latest measurement time, a temperature trend, and a searchable recent-reading
table. It refreshes from the API every 30 seconds. The interface is served by the same Spring Boot
application, so no separate frontend server or build step is needed.
The lightweight API greeting remains available at `GET /api/health`.

Readings are stored in the configured database. The default development setup uses an in-memory H2
database, so readings clear when the application restarts. Production database configuration,
alerts, and authentication are not implemented yet.
