# Backend - Medimon SpringBoot Application

## 💡 Overview

This SpringBoot application handles communication between frontend and a Raspberry Pi client using a message queue (
RabbitMQ).
It receives vital data sent through RabbitMQ, processes it, and transfer it via WebSockets for frontend subscribers.

## 🛠️ Requirements

The project requires the following software on your local system before starting:

- **Docker**
- **Docker Compose**
- **Apache Maven 3.6.x** (or Maven 3.x)
- **PgAdmin4**
    - Default DB credentials: username `postgres`, password `admin`
    - Values can be changed in `backend\medimon\src\main\resources\application.properties`
- **OpenJDK 17**

## ▶️ Getting Started

### 1. Setup Project

- Check out the repository and import it into your IDE.
- Set the encryption secret (_see next step_)
- Run the initial build:
```
mvn clean install -Dsecret.word=$SECRET_WORD
```
Example:
```
mvn clean install "-Dsecret.word=843567893696976453275974432697R634976R738467TR678T34865R6834R8763T478378637664538745673865783678548735687R3"
```

### 2. Set Up Encryption Secret
This project uses a secret word to encrypt sensitive values (e.g., admin credentials).
The secret must be set before building.

- First-time setup: You can choose any secret
- ❗️ Subsequent runs: You must reuse the same secret, or decryption will fail
- Lost secret or use another secret? You’ll need to reset the database or application state

❗️ Replace $SECRET_WORD with your specific secret!

### 3. Start RabbitMQ

- Start RabbitMQ via `docker compose up` and wait until RabbitMQ is ready
- RabbitMQ Management UI will be available at: http://localhost:15672
    - Default credentials: username `guest`, password `guest`

### 4. Running JAR Application

#### 4.1 Locally

After building, you can run the application using the generated .jar file with the necessary configuration passed as parameters.

```
java -jar target/medimon-3.4.4.jar --server.port=8082 --spring.datasource.url=jdbc:postgresql://localhost:5432/medimon --spring.datasource.username=postgres --spring.datasource.password=postgres --spring.rabbitmq.host=localhost --spring.rabbitmq.port=5672 --spring.rabbitmq.username=guest --spring.rabbitmq.password=guest --admin.default.username=admin1 --admin.default.password=admin1

```
#### 4.2 With Pi Clients
When testing with Pi clients in a shared network, you may need to adjust the RabbitMQ configurations.
```
java -jar target/medimon-3.4.4.jar --server.port=8082 --spring.datasource.url=jdbc:postgresql://127.0.0.1:5433/medimon --spring.datasource.username=postgres --spring.datasource.password=postgres spring.rabbitmq.host=<PI_HOST_IP> --spring.rabbitmq.port=5672 --spring.rabbitmq.username=piuser --spring.rabbitmq.password=passwort --admin.default.username=admin1 --admin.default.password=admin1

```

⚠️ Note:
Replace <PI_HOST_IP> with the IP address of the Pi hosting RabbitMQ.
You can determine this by checking your network settings (e.g., via ipconfig, ifconfig).

## 🐳 Run Backend via Docker
You can run the backend directly using the Docker image that was built and pushed via the GitLab pipeline.

### 1. Pull the image
First, pull the backend image from the GitLab Container Registry. 
❗ Before pulling the image, you must log in to the GitLab Container Registry:

```
docker login registry.it.hs-heilbronn.de
```
Use your GitLab username and a Personal Access Token with `read_registry` permission instead of your password.

```
docker pull registry.it.hs-heilbronn.de/it/courses/mib/swlab2/swlab2-sose25/team-03/backend:latest
```

### 2. Run the container
Run the backend container with the required variables to configure ports, database, RabbitMQ, and admin credentials:
```
docker run -d -p 8082:8082 --name medimon-backend -e "JAVA_TOOL_OPTIONS=-Dserver.port=8082 -Dspring.datasource.url=jdbc:postgresql://host.docker.internal:5432/medimon -Dspring.datasource.username=postgres -Dspring.datasource.password=postgres -Dspring.rabbitmq.host=host.docker.internal -Dspring.rabbitmq.port=5672 -Dspring.rabbitmq.username=guest -Dspring.rabbitmq.password=guest -Dadmin.default.username=admin1 -Dadmin.default.password=admin1 -Dsecret.word=yourSecret" registry.it.hs-heilbronn.de/it/courses/mib/swlab2/swlab2-sose25/team-03/backend:latest
```
⚠️ Note:
- Adjust the secret as you want in `-Dsecret.word=yourSecret`
- If you want to run the container with the Pi client, you need to adjust the credentials as mentioned before (4.2).

You can check the logs with:
```
docker logs medimon-backend
```

## 💬 Message Format & Communication

Messages must be JSON formatted:

```
{
  "clientId": "client001",
  "value": 85,
  "unixTime": 1687501234567
}
```

Messages are published to the exchange vitals.topic.measurements with 4 different topic-queues such as:

- topic.temperature
- topic.spo
- topic.pulse
- topic.ecg

Data can be subscribed via WebSocket to endpoints like:

```
ws://localhost:8080/data/websocket/topic/temperature/{id}
```


## 🔃 Backend-Frontend interaction

The backend acts as a message broker between the Raspberry Pi clients and the frontend.

- Data Flow:
    - Raspberry Pi clients send JSON messages with vital measurements to RabbitMQ using routing keys (e.g.,
      topic.temperature)
    - Backend listens to RabbitMQ queues bound to these routing keys
    - Upon receiving messages, the backend processes and forwards them to the corresponding WebSocket topics
    - The frontend subscribes to these WebSocket endpoints to receive live updates for each client and measurement type[](url)
