# EchoMine Backend

EchoMine is a backend system designed to support smart mining solutions in Zambia and beyond. It processes sensor data from mining sites in real-time using a RESTful Spring Boot API architecture.

## Features
- Accepts sensor data via HTTP POST requests in JSON format.
- Converts incoming JSON data into Java objects.
- Designed to be extended with real-time monitoring dashboards.
- Modular backend ready for integration with MySQL or other databases.
- Prepares for future features like alerts, reports, and analytics.

## 🚀 Technologies Used
- Java 17+
- Spring Boot (REST API)
- JSON (data exchange format)
- IntelliJ IDEA (IDE)
- Git & GitHub (version control)

##  API Endpoint

- `POST /api/sensor-data` — Receives and logs mining sensor data.

### Sample JSON Payload:
```json
{
  "sensorId": "MINE-001",
  "temperature": 45.6,
  "humidity": 78.9,
  "vibrationLevel": 2.3
}

How to Run Locally
	1.	Clone the repository:
git clone https://github.com/MunchoTech/echomine.git
2.	Open the project in IntelliJ IDEA.
	3.	Make sure you have Java 17+ installed.
	4.	Run the main() method in:
src/main/java/com/ecomine/echomine.backends/EchoMineApplication.java
Use Postman to send a POST request to:
http://localhost:8080/api/sensor-data
with the sample JSON payload shown above.

Project Structure
EchoMine/
├── controller/         → Handles incoming API requests
├── model/              → Contains SensorData class (data model)
├── EchoMineApplication.java → Main Spring Boot runner
Next Steps
	•	Connect to MySQL for persistent sensor data storage.
	•	Add validation to check for incorrect sensor data.
	•	Build a front-end dashboard to visualize data.
	•	Set up alert system for critical readings (e.g., high temperature or vibration).
	•	Deploy to a live server or cloud platform.

 About the Project

This project is part of the EchoMine smart mining innovation built by Robert Musomela to support safe, data-driven, and efficient mining operations using modern software engineering techniques.
