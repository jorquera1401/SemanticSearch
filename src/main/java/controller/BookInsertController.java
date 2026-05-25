package controller;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dto.BookDTO;
import java.io.InputStream;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/insert/books")
public class BookInsertController {
  private static final Logger log = LoggerFactory.getLogger(BookInsertController.class);
  final List<BookDTO> books;
  final VectorStore store;
  final ObjectMapper objectMapper;

  public BookInsertController(
      VectorStore vectorStore, List<BookDTO> books, ObjectMapper objectMapper) {
    this.store = vectorStore;
    this.books = books;
    this.objectMapper = objectMapper;
  }

  @PostMapping("/new")
  public void insert(@RequestBody BookDTO book) {
    List<BookDTO> newBooks = this.addNew(book);
    if (newBooks == null) {
      return;
    }
    List<Document> documents = newBooks.stream().map(b -> new Document(b.toJSON())).toList();
    this.store.add(documents);
    this.books.addAll(newBooks);
    log.info("✅ " + newBooks.size() + " libros insertados");
  }

  public List<BookDTO> addNew(BookDTO book) {
    if (this.books.contains(book)) {
      return null;
    }
    return List.of(book);
  }

  @PostMapping("/load")
  public ResponseEntity<String> loadFromFile() {
    try {
      InputStream is = new ClassPathResource("data.json").getInputStream();
      List<BookDTO> all = objectMapper.readValue(is, new TypeReference<>() {});

      List<BookDTO> newBooks = all.stream().filter(b -> !this.books.contains(b)).toList();
      if (newBooks.isEmpty()) {
        return ResponseEntity.ok("No hay libros nuevos para insertar.");
      }

      List<Document> documents = newBooks.stream().map(b -> new Document(b.toJSON())).toList();
      this.store.add(documents);
      this.books.addAll(newBooks);
      log.info("{} libros cargados desde data.json", newBooks.size());
      return ResponseEntity.ok(newBooks.size() + " libros insertados.");
    } catch (Exception e) {
      log.error("Error cargando data.json: {}", e.getMessage(), e);
      return ResponseEntity.internalServerError().body("Error: " + e.getMessage());
    }
  }
}
