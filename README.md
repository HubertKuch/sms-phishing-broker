# SMS Phishing Broker

[![Java](https://img.shields.io/badge/Java-17-blue)](https://www.java.com)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.5-brightgreen)](https://spring.io/projects/spring-boot)
[![Gradle](https://img.shields.io/badge/Gradle-8.5-blue)](https://gradle.org)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

An application that acts as a broker for SMS messages, detecting and blocking phishing attempts.

## Overview

SMS Phishing Broker is a Spring Boot application designed to intercept SMS messages, analyze them for phishing links, and decide whether to block or allow them based on the analysis. It leverages the Google Web Risk API for link classification. The application can be managed via SMS commands to enable or disable the phishing gate.

## Features

-   Receives SMS messages through a REST endpoint.
-   Extracts URLs from the message content.
-   Classifies extracted URLs using the Google Web Risk API.
--   Blocks messages containing malicious links.
-   Manages gate status (ENABLED/DISABLED) per phone number.
-   Control the gate via SMS commands (`START`, `STOP`).
-   Uses a PostgreSQL database to store the gate state.
-   Reactive stack using Spring WebFlux and R2DBC.

## Architecture

The application follows a layered architecture pattern, separating concerns and making the codebase modular and maintainable.

-   **Presentation Layer:** Handles incoming HTTP requests. This is implemented using Spring WebFlux functional endpoints (`SmsRoutes.java`) which route requests to the appropriate handler.

-   **Application Layer:** The `SmsHandler.java` acts as a bridge between the presentation layer and the service layer. It parses incoming requests, calls the appropriate services, and builds the HTTP response.

-   **Service Layer:** Contains the core business logic.
    -   `SmsGateService`: Manages the state of the phishing gate (enabled/disabled) for each phone number.
    -   `PhishingDetectionService`: Orchestrates the process of extracting links and classifying them using the `LinkClassifier`.
    -   `SmsCommandService`: Dispatches SMS commands to the correct handlers.
    -   `SmsDeliveryService`: (Conceptual) Would be responsible for sending the SMS if it's not a phishing attempt.

-   **Domain Layer:** Represents the core entities and value objects of the application, such as `SmsMessage`, `SmsGateState`, and `PhoneNumber`.

-   **Infrastructure Layer:** Consists of components that interact with external systems.
    -   `SmsGateStateRepository`: A Spring Data R2DBC repository for reactive database access to the `sms_gate_state` table.
    -   `GoogleLinkClassifier`: An implementation of the `LinkClassifier` interface that uses the Google Web Risk API to check for malicious links.
    -   **Configuration:** Spring configurations, R2DBC setup, and Flyway database migrations.

## Technologies Used

-   **Backend:** Java 17, Spring Boot 3
-   **Database:** PostgreSQL
-   **Build Tool:** Gradle
-   **Containerization:** Docker, Docker Compose
-   **Other:**
    -   Spring WebFlux (for reactive REST endpoints)
    -   Spring Data R2DBC (for reactive database access)
    -   Flyway (for database migrations)
    -   Google Web Risk API (for phishing detection)

## Getting Started

### Prerequisites

-   Java 17 or later
-   Docker and Docker Compose
-   A Google Cloud Platform account with the Web Risk API enabled.

### Configuration

1.  **Create a `.env` file:**
    Create a `.env` file in the root of the project with the following content:

    ```
    POSTGRES_USER=myuser
    POSTGRES_PASSWORD=mysecretpassword
    POSTGRES_DB=mydatabase
    GOOGLE_API_KEY=<YOUR_GOOGLE_API_KEY>
    ```

    Replace `<YOUR_GOOGLE_API_KEY>` with your actual Google API key.

2.  **Application Properties:**
    The application configuration is in `src/main/resources/application.yml`. You can modify the `google-apis` section to change the allowed threat types and the maximum acceptable risk level.

### Running the Application

You can run the application using Docker Compose or Gradle.

**Using Docker Compose:**

This is the recommended way to run the application as it also starts the required PostgreSQL database.

```bash
docker-compose up --build
```

The application will be available at `http://localhost:8080`.

**Using Gradle:**

If you have a PostgreSQL instance running separately, you can run the application with the following command:

```bash
./gradlew bootRun
```

## API Endpoints

The application exposes the following endpoints:

-   `POST /api/sms/receive`
    -   Receives an SMS message for processing.
    -   **Request Body:**
        ```json
        {
          "from": "+1234567890",
          "to": "+0987654321",
          "content": "Check out this link: http://example.com"
        }
        ```
    -   **Response:**
        -   `200 OK` if the message is allowed.
        -   `403 Forbidden` if the message is blocked.

-   `POST /api/sms/command`
    -   Handles SMS commands to control the gate.
    -   **Request Body:**
        ```json
        {
          "from": "+1234567890",
          "content": "START"
        }
        ```
    -   **Response:**
        -   `200 OK` if the command was successful.
        -   `400 Bad Request` if the command failed.

## SMS Commands

The following SMS commands are available:

-   `START`: Enables the phishing gate for the sender's phone number.
-   `STOP`: Disables the phishing gate for the sender's phone number.

Commands are sent to the `/api/sms/command` endpoint. The command should be the content of the message.

## Running Tests

To run the unit and integration tests, use the following Gradle command:

```bash
./gradlew test
```

API tests are defined in `tests/api-tests.http`. You can run these tests using an IDE with an HTTP client plugin (like IntelliJ IDEA or VS Code with the REST Client extension).

## Custom SMS Commands

The application uses the `@SmsCommand` annotation to automatically register new SMS command handlers. To create a new command, you need to create a class that implements the `SmsCommandHandler` interface and annotate it with `@SmsCommand`.

### Example: `STATUS` Command

Here is an example of how you could implement a `STATUS` command to check the current state of the phishing gate.

1.  **Create the command handler:**

    ```java
    package pl.hubertkuch.smsphishingbroker.commands.internal;

    import org.springframework.stereotype.Component;
    import pl.hubertkuch.smsphishingbroker.annotations.SmsCommand;
    import pl.hubertkuch.smsphishingbroker.commands.SmsCommandHandler;
    import pl.hubertkuch.smsphishingbroker.commands.SmsCommandResult;
    import pl.hubertkuch.smsphishingbroker.entities.vo.PhoneNumber;
    import pl.hubertkuch.smsphishingbroker.service.SmsGateService;
    import reactor.core.publisher.Mono;

    @Component
    @SmsCommand(identifier = "STATUS")
    public class StatusCommandHandler implements SmsCommandHandler {

        private final SmsGateService gateService;

        public StatusCommandHandler(SmsGateService gateService) {
            this.gateService = gateService;
        }

        @Override
        public Mono<SmsCommandResult> handle(PhoneNumber sender) {
            return gateService.getGateState(sender)
                .map(state -> SmsCommandResult.ok("Gate status: " + state.getState()))
                .onErrorResume(throwable -> Mono.just(SmsCommandResult.bad(throwable.getMessage())));
        }
    }
    ```

2.  **How it works:**
    -   The `@Component` annotation makes the class a Spring bean.
    -   The `@SmsCommand(identifier = "STATUS")` annotation registers this class as a handler for the `STATUS` command.
    -   The `SmsCommandService` will automatically discover this handler on startup.
    -   When an SMS with the content `STATUS` is received at the `/api/sms/command` endpoint, this handler will be invoked.

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
