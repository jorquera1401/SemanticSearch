---
name: insert-books
description: Seeds the pgvector store with book data by POSTing to the REST API. Use this to populate the vector store from data.json or with custom books before running searches.
disable-model-invocation: true
---

Seed the vector store with book data.

1. Check if the app is running on port 8081 by running: `curl -s http://localhost:8081/books/saludo?nombre=test&apellido=test`
   - If it fails, remind the user to start the app with `./mvnw spring-boot:run` first.

2. Read `src/main/resources/data.json` to get the list of books.

3. For each book in the list, POST it to the insert endpoint:
   ```bash
   curl -s -X POST http://localhost:8081/insert/books/new \
     -H "Content-Type: application/json" \
     -d '{"title":"<title>","author":"<author>","description":"<description>"}'
   ```

4. Report how many books were successfully inserted. The endpoint returns 200 with no body on success and skips duplicates silently.

If $ARGUMENTS is provided, treat it as a custom book description and ask the user for the title and author before inserting.
