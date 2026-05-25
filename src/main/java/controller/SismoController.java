package controller;

import dto.SismoDTO;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.client.RestClient;
import repositories.SismoRepository;

@RestController
@RequestMapping("/sismos")
public class SismoController {

  private static final String SISMOS_URL = "https://api.gael.cloud/general/public/sismos";
  private static final Logger log = LoggerFactory.getLogger(SismoController.class);
  private final RestClient restClient;
  private final SismoRepository sismoRepository;

  public SismoController(RestClient.Builder restClientBuilder, SismoRepository sismoRepository) {
    this.sismoRepository = sismoRepository;
    this.restClient = restClientBuilder.build();
  }

  @GetMapping
  public List<SismoDTO> getSismos() {
    List<SismoDTO> sismos =
        restClient.get().uri(SISMOS_URL).retrieve().body(new ParameterizedTypeReference<>() {});

    if (sismos == null || sismos.isEmpty()) return List.of();

    List<String> fechas = sismos.stream().map(SismoDTO::fecha).toList();
    Set<String> existing = sismoRepository.findExistingFechas(fechas);

      sismos.stream()
        .filter(s -> !existing.contains(s.fecha()))
        .forEach(sismoRepository::insertSismo);

    log.info("Elementos insertados {}", sismos.toArray().length);
    return sismos;
  }

  @GetMapping("/search")
  public List<SismoDTO> search(@RequestParam String query) {
    return sismoRepository.similaritySearch(query, 3);
  }
}
