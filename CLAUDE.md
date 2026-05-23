# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Stack

Java 17 + Spring Boot 3.2.0 + Spring AI 1.0.0-M3 (milestone). Maven Wrapper is the build tool.

## Running the app

```bash
mvn spring-boot:run
```

Requires Docker running — Spring Boot auto-starts PostgreSQL (port 5434) and Ollama (port 11435) via `spring-boot-docker-compose`. The `.env` file must exist with `POSTGRES_DB`, `POSTGRES_USER`, and `POSTGRES_PASSWORD`.

Server listens on **port 8081**.

## Non-standard config gotchas

- `application.yml` has a **hardcoded absolute path** for `spring.docker.compose.file`. If the project is cloned to a different path, update that field.
- Controllers live in the root `controller` package (`src/main/java/controller/`), **not** under `org.mjj`. The main class uses `@ComponentScan(basePackages = {"org.mjj", "controller"})`. New controllers must go in the `controller` package.
- Spring AI milestone builds require the Spring Milestones repository — already configured in `pom.xml`.

## Models

- Chat: `mistral` (pulled from Ollama on first run if missing)
- Embeddings: `nomic-embed-text`, 768 dimensions, HNSW index

## Seeding data

The vector store is **not populated on startup**. To seed it, POST books one at a time to `POST /insert/books/new` with a `BookDTO` JSON body (`title`, `author`, `description`). Sample data is in `src/main/resources/data.json`.

## REST endpoints

| Method | Path | Purpose |
|--------|------|---------|
| `POST` | `/insert/books/new` | Insert a single book into the vector store |
| `POST` | `/books/search` | Raw similarity search → top-3 JSON strings |
| `GET` | `/books/search/format?query=` | Similarity search → list of `BookDTO` |
| `POST` | `/books/search-advanced` | RAG search: vector results fed as system context to Mistral |
| `GET` | `/books/saludo?nombre=&apellido=` | Demo/test endpoint |

## Build

```bash
mvn compile          # compile only
mvn clean package    # full build + jar
mvn spotless:apply   # auto-format all Java files (Google Java Style)
mvn spotless:check   # check formatting without modifying files
```

A `PostToolUse` hook auto-runs Spotless on any `.java` file Claude edits. A `Stop` hook runs `mvn compile -q` at the end of each Claude turn to surface compilation errors early.