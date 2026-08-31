package controller;

import org.mjj.KafkaConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/kafka")
public class KafkaDemoController {

  private static final Logger log = LoggerFactory.getLogger(KafkaDemoController.class);

  private final KafkaTemplate<String, String> kafkaTemplate;

  public KafkaDemoController(KafkaTemplate<String, String> kafkaTemplate) {
    this.kafkaTemplate = kafkaTemplate;
  }

  @PostMapping("/demo")
  public String send(@RequestParam String message) {
    kafkaTemplate.send(KafkaConfig.DEMO_TOPIC, message);
    log.info("Mensaje publicado en {}: {}", KafkaConfig.DEMO_TOPIC, message);
    return "Publicado: " + message;
  }

  @KafkaListener(topics = KafkaConfig.DEMO_TOPIC, groupId = "demo-group")
  public void consume(String message) {
    log.info("Mensaje recibido de {}: {}", KafkaConfig.DEMO_TOPIC, message);
  }
}
