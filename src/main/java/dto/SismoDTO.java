package dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SismoDTO(
    @JsonProperty("Fecha") String fecha,
    @JsonProperty("Profundidad") String profundidad,
    @JsonProperty("Magnitud") String magnitud,
    @JsonProperty("RefGeografica") String refGeografica,
    @JsonProperty("FechaUpdate") String fechaUpdate) {}
