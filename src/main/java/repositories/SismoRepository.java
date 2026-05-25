package repositories;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import dto.SismoDTO;
import jakarta.annotation.PostConstruct;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SismoRepository {

  private final JdbcTemplate jdbc;
  private final EmbeddingModel embeddingModel;
  private final ObjectMapper objectMapper;

  public SismoRepository(
      JdbcTemplate jdbc, EmbeddingModel embeddingModel, ObjectMapper objectMapper) {
    this.jdbc = jdbc;
    this.embeddingModel = embeddingModel;
    this.objectMapper = objectMapper;
  }

  @PostConstruct
  public void initSchema() {
    jdbc.execute("CREATE EXTENSION IF NOT EXISTS vector");
    jdbc.execute(
        """
        CREATE TABLE IF NOT EXISTS sismo_store (
            id       UUID PRIMARY KEY DEFAULT gen_random_uuid(),
            content  TEXT NOT NULL,
            metadata JSONB,
            embedding vector(1536)
        )
        """);
    jdbc.execute(
        """
        CREATE INDEX IF NOT EXISTS sismo_store_embedding_idx
        ON sismo_store USING hnsw (embedding vector_cosine_ops)
        """);
  }

  public Set<String> findExistingFechas(List<String> fechas) {
    if (fechas.isEmpty()) return Set.of();
    String placeholders = String.join(",", Collections.nCopies(fechas.size(), "?"));
    String sql =
        "SELECT metadata->>'fecha' FROM sismo_store WHERE metadata->>'fecha' IN ("
            + placeholders
            + ")";
    return new HashSet<>(jdbc.queryForList(sql, fechas.toArray(), String.class));
  }

  public void insertSismo(SismoDTO sismo) {
    try {
      String content = objectMapper.writeValueAsString(sismo);
      String metadata = objectMapper.writeValueAsString(Map.of("fecha", sismo.fecha()));
      float[] embedding = embeddingModel.embed(content);
      jdbc.update(
          "INSERT INTO sismo_store (content, metadata, embedding) VALUES (?, ?::jsonb, ?::vector)",
          content,
          metadata,
          toVectorString(embedding));
    } catch (JsonProcessingException e) {
      throw new RuntimeException("Failed to serialize sismo", e);
    }
  }

  public List<SismoDTO> similaritySearch(String query, int topK) {
    float[] queryEmbedding = embeddingModel.embed(query);
    return jdbc.query(
        "SELECT content FROM sismo_store ORDER BY embedding <=> ?::vector LIMIT ?",
        (rs, rowNum) -> {
          try {
            return objectMapper.readValue(rs.getString("content"), SismoDTO.class);
          } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to deserialize sismo", e);
          }
        },
        toVectorString(queryEmbedding),
        topK);
  }

  private String toVectorString(float[] embedding) {
    StringBuilder sb = new StringBuilder("[");
    for (int i = 0; i < embedding.length; i++) {
      if (i > 0) sb.append(",");
      sb.append(embedding[i]);
    }
    return sb.append("]").toString();
  }
}
