# ConfigChangeTracker
### Version 1.0.1
It logs, stores, retrieves changes and notify an external monitoring service of any critical changes in configuration.

This is the Demo project with SpringBoot 3 backend and hexagonal architecture.

You can use only Maven for testing, building and running. For this, you need to use the following commands from section Maven. And
then, just open the http://localhost:8083 in the browser and use.

You can use Docker to pack image, run it in container, open http://localhost:8083 in browser and use.

Or you can use Maven + Docker to automatically build, test, pack and run service by one command, open http://localhost:8083 in browser and 
use.

# Maven

### Test
- Open console on project root
- Run tests for service:

`mvn test -Dskip.integration.tests=true` for unit tests

`mvn verify -Dskip.unit.tests=true` for integration tests

`mvn verify` for all tests

### Build
- Open console on project root
- Build service:

`mvn clean package -DskipTests`

### Run
- Open console on project root
- Run service:

`java -jar target/configchangetracker-1.0.1.jar`

- Open http://localhost:8083/swagger in you favorite browser and use
- Use http://localhost:8084/actuator/health as health endpoint
- Use http://localhost:8084/actuator/metrics for metrics

### Stop
Use `ctrl-c` to stop service.

# Docker
### Pack
- Open console on project root
- Pack service image:

`docker build . -t config-service`

### Run
- Run service container:

`docker run -d --name config-service config-service`

- Open http://localhost:8083/swagger in your favorite browser and use
- Use http://localhost:8084/actuator/health as health endpoint
- Use http://localhost:8084/actuator/metrics for metrics

### Stop
Use next commands to stop:

`docker stop config-service`

# Maven + Docker
- Open console on project root
- Run command:

`docker-compose up -d`

- Open http://localhost:8083/swagger in your favorite browser and use
- Use http://localhost:8084/actuator/health as health endpoint
- Use http://localhost:8084/actuator/metrics for metrics

### Stop
Use next commands to stop and remove container:

`docker-compose down`