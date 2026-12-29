# FogSense — Fog Gateway starter

Java 25, Spring Boot 4.0.0 (baseline, update to a supported patch), Maven. Port 8081.

## Run in VS Code (Windows)
1. Open this folder, not its parent. Ensure `java -version` reports Java 25.
2. Install Java and Spring Boot extension packs. Install Apache Maven 3.9+ and add its bin directory to PATH (this starter does not include Maven Wrapper binaries/scripts). Alternatively use the Maven installation managed by the VS Code Maven extension.
3. Run `mvn spring-boot:run` from the project directory.
4. Open http://localhost:8081/health or run `Invoke-RestMethod http://localhost:8081/health` in PowerShell.
5. Run `mvn test` and `mvn package` to test and package.

No Kafka broker is needed for the initial health endpoint. Kafka configuration is ready, but there are no producers or listeners yet.

## Implementation order
- Obtain the supplied device OpenAPI contract; implement `/devices/register`, `/telemetry` and `/events` using its exact schemas and responses.
- Implement provisioning consumer, local allowed-device state (SQLite), and discovery publisher. Unknown devices must be rejected; never publish raw tokens.
- Implement deduplication per device using bootId and seq.
- Implement 30-second aggregation windows and publish readings.
- Implement heartbeat/offline detection and events.
- Implement command consumption, HTTP forwarding to devices, and command-results publication.
- Add tests for rejection, duplicates, aggregation, offline transitions and commands.

Kafka topics: provisioning, discovery, readings, events, commands, command-results. SQLite driver/schema and all business logic are intentionally left for implementation. The health endpoint is a starter diagnostic, not a substitute for the device contract.

## Docker
`docker build -t fog-gateway .` then `docker run --rm -p 8081:8081 fog-gateway`.
When integrating with Compose, set KAFKA_BOOTSTRAP_SERVERS to the broker's internal advertised address.

Build and Docker execution have not been verified in the creation environment (no Maven or JDK 25 available).
