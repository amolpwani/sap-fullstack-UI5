package com.example.handlers;

import com.sap.cds.services.handler.EventHandler;
import com.sap.cds.services.handler.annotations.ServiceName;
import com.sap.cds.services.handler.annotations.After;
import com.sap.cds.services.cds.CdsReadEventContext;
import com.sap.cds.services.cds.CqnService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;

/**
 * Virtual value help: reads SiteValueHelp from external mock service (json-server).
 * Configure mock base URL using env var SITE_MOCK_BASE_URL (default http://localhost:4010).
 */
@Component
@ServiceName(value = "SQMService")
@Order(10) // High priority to handle before persistence
public class ValueHelpHandler implements EventHandler {

  private static final Logger logger = LoggerFactory.getLogger(ValueHelpHandler.class);
  private final WebClient webClient;

  public ValueHelpHandler() {
    String baseUrl = System.getenv().getOrDefault("SITE_MOCK_BASE_URL", "http://localhost:4010");
    this.webClient = WebClient.builder()
        .baseUrl(baseUrl)
        .build();
  }

  @After(event = CqnService.EVENT_READ, entity = "SiteValueHelp")
  public void afterReadSiteValueHelp(CdsReadEventContext ctx) {
    logger.info("ValueHelpHandler: afterReadSiteValueHelp called for entity SiteValueHelp");
    try {
      @SuppressWarnings("unchecked")
      Map<String, Object> response = webClient.get()
          .uri("/sites")
          .retrieve()
          .bodyToMono(Map.class)
          .block();
      
      if (response != null && response.containsKey("value")) {
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> sites = (List<Map<String, Object>>) response.get("value");
        logger.info("ValueHelpHandler: Fetched {} sites from mock service", sites.size());
        ctx.setResult(sites); // Override empty database result with mock data
        logger.info("ValueHelpHandler: Set result with mock data");
      }
    } catch (Exception e) {
      logger.error("ValueHelpHandler: Failed to fetch site data", e);
      throw new RuntimeException("Failed to fetch site data from mock service: " + e.getMessage(), e);
    }
  }
}
