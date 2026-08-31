# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Stack

Java 17 + Spring Boot 3.2.0 + Spring AI 1.0.0-M3 (milestone). Maven Wrapper is the build tool.

## Running the app

```bash
mvn spring-boot:run
```

Requires Docker running — Spring Boot auto-starts PostgreSQL (port 5434) and Kafka (port 9092) via `spring-boot-docker-compose`. The `.env` file must exist with `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`, and `OPENAI_API_KEY` (embeddings and chat run on the OpenAI API, so an internet connection and a valid key are required).

Server listens on **port 8081**.

## Non-standard config gotchas

- `application.yml` has a **hardcoded absolute path** for `spring.docker.compose.file`. If the project is cloned to a different path, update that field.
- Controllers live in the root `controller` package (`src/main/java/controller/`), **not** under `org.mjj`. The main class uses `@ComponentScan(basePackages = {"org.mjj", "controller"})`. New controllers must go in the `controller` package.
- Spring AI milestone builds require the Spring Milestones repository — already configured in `pom.xml`.

## Models

Provided by the OpenAI API (Spring AI OpenAI starter), configured in `application.yml`:

- Chat: `gpt-4o-mini`
- Embeddings: `text-embedding-3-small`, 1536 dimensions, HNSW index

## Kafka

A single-node Kafka broker runs in KRaft mode (no ZooKeeper) via the `kafka` service in `docker-compose.yml` (`apache/kafka:3.7.1`, port 9092), auto-started by `spring-boot-docker-compose`. Connection config lives under `spring.kafka` in `application.yml` (bootstrap-servers `localhost:9092`, consumer group `demo-group`, String serializers). The `demo-topic` topic is declared as a `NewTopic` bean in `org.mjj.KafkaConfig`. `KafkaDemoController` is a minimal producer/consumer demo — see the `/kafka/demo` endpoint.

## Seeding data

The vector store is **not populated on startup**. To seed it, POST books one at a time to `POST /insert/books/new` with a `BookDTO` JSON body (`title`, `author`, `description`). Sample data is in `src/main/resources/data.json`.

## REST endpoints

| Method | Path | Purpose |
|--------|------|---------|
| `POST` | `/insert/books/new` | Insert a single book into the vector store |
| `POST` | `/books/search` | Raw similarity search → top-3 JSON strings |
| `GET` | `/books/search/format?query=` | Similarity search → list of `BookDTO` |
| `POST` | `/books/search-advanced` | RAG search: vector results fed as system context to `gpt-4o-mini` |
| `GET` | `/books/saludo?nombre=&apellido=` | Demo/test endpoint |
| `POST` | `/kafka/demo?message=` | Kafka demo: publishes to `demo-topic`; a `@KafkaListener` consumes and logs it |

## Build

```bash
mvn compile          # compile only
mvn clean package    # full build + jar
mvn spotless:apply   # auto-format all Java files (Google Java Style)
mvn spotless:check   # check formatting without modifying files
```

A `PostToolUse` hook auto-runs Spotless on any `.java` file Claude edits. A `Stop` hook runs `mvn compile -q` at the end of each Claude turn to surface compilation errors early.