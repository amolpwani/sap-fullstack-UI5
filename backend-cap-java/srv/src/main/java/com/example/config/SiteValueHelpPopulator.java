package com.example.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;
import java.util.Map;

/**
 * Populates SiteValueHelp table from mock service on startup
 */
@Configuration
public class SiteValueHelpPopulator {

  private static final Logger logger = LoggerFactory.getLogger(SiteValueHelpPopulator.class);

  @Bean
  public ApplicationRunner populateSiteValueHelp(DataSource dataSource) {
    return args -> {
      logger.info("Populating SiteValueHelp from mock service...");
      
      String baseUrl = System.getenv().getOrDefault("SITE_MOCK_BASE_URL", "http://localhost:4010");
      WebClient webClient = WebClient.builder().baseUrl(baseUrl).build();
      
      int maxRetries = 3;
      int retryDelay = 2000; // 2 seconds
      
      for (int attempt = 1; attempt <= maxRetries; attempt++) {
        try {
          logger.info("Attempt {} to fetch from mock service...", attempt);
          
          // Fetch as direct array (json-server returns array for /resource endpoint)
          @SuppressWarnings("unchecked")
          List<Map<String, Object>> sites = (List<Map<String, Object>>) (List<?>) webClient.get()
              .uri("/sites")
              .retrieve()
              .bodyToFlux(Map.class)
              .collectList()
              .block();
          
          if (sites != null && !sites.isEmpty()) {
            logger.info("Fetched {} sites from mock service", sites.size());
            
            try (Connection conn = dataSource.getConnection()) {
              // Clear existing data
              conn.prepareStatement("DELETE FROM SQMSERVICE_SITEVALUEHELP").execute();
              
              // Insert mock data
              PreparedStatement ps = conn.prepareStatement(
                  "INSERT INTO SQMSERVICE_SITEVALUEHELP (CODE, NAME) VALUES (?, ?)");
              
              for (Map<String, Object> site : sites) {
                ps.setString(1, (String) site.get("Code"));
                ps.setString(2, (String) site.get("Name"));
                ps.addBatch();
              }
              
              int[] results = ps.executeBatch();
              logger.info("✓ Successfully populated {} rows into SiteValueHelp table", results.length);
              return; // Success, exit
            }
          }
        } catch (Exception e) {
          logger.warn("Attempt {} failed: {}", attempt, e.getMessage());
          if (attempt < maxRetries) {
            logger.info("Retrying in {} ms...", retryDelay);
            Thread.sleep(retryDelay);
          } else {
            logger.error("Failed to populate SiteValueHelp after {} attempts", maxRetries, e);
          }
        }
      }
    };
  }
}
