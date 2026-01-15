package dev.example.producer;

import org.apache.kafka.clients.admin.AdminClient;
import org.apache.kafka.clients.admin.AdminClientConfig;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class KafkaConfig {

  @Value("${spring.kafka.bootstrap-servers}")
  private String bootstrap;

  @Bean
  public ProducerFactory<String, String> producerFactory() {
      Map<String, Object> props = new HashMap<>();
      props.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
      props.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
      props.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);

      // --- CRITICAL: Ultra aggressive timeouts for instant failure detection ---
      props.put(ProducerConfig.MAX_BLOCK_MS_CONFIG, 2000);              // 2 detik MAX blocking
      props.put(ProducerConfig.REQUEST_TIMEOUT_MS_CONFIG, 3000);        // 3 detik
      props.put(ProducerConfig.DELIVERY_TIMEOUT_MS_CONFIG, 5000);       // 5 detik total
      
      // --- Connection timeouts ---
      props.put(ProducerConfig.CONNECTIONS_MAX_IDLE_MS_CONFIG, 10000);  // 10 detik
      props.put(ProducerConfig.SOCKET_CONNECTION_SETUP_TIMEOUT_MS_CONFIG, 3000); // 3 detik
      props.put(ProducerConfig.SOCKET_CONNECTION_SETUP_TIMEOUT_MAX_MS_CONFIG, 5000); // 5 detik
      
      // --- Quick retry configuration ---
      props.put(ProducerConfig.RETRIES_CONFIG, 0);                      // NO RETRY - langsung fail
      props.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, false);       // Disable idempotence untuk faster fail
      
      // --- Metadata refresh ---
      props.put(ProducerConfig.METADATA_MAX_AGE_CONFIG, 3000);          // Refresh metadata every 3s
      // HAPUS: METADATA_MAX_IDLE_MS_CONFIG - tidak tersedia di semua versi Kafka
      
      // --- Resilience ---
      props.put(ProducerConfig.ACKS_CONFIG, "1");                       // Faster than "all"
      props.put(ProducerConfig.MAX_IN_FLIGHT_REQUESTS_PER_CONNECTION, 1); // Strict ordering
      
      // --- Batching ---
      props.put(ProducerConfig.LINGER_MS_CONFIG, 0);                    // No batching - send immediately
      props.put(ProducerConfig.BATCH_SIZE_CONFIG, 0);                   // No batching
      props.put(ProducerConfig.BUFFER_MEMORY_CONFIG, 33554432);         // 32MB buffer

      return new DefaultKafkaProducerFactory<>(props);
  }

  @Bean
  public KafkaTemplate<String, String> kafkaTemplate() {
    return new KafkaTemplate<>(producerFactory());
  }

  @Bean
  public AdminClient adminClient() {
    Map<String, Object> props = new HashMap<>();
    props.put(AdminClientConfig.BOOTSTRAP_SERVERS_CONFIG, bootstrap);
    // Timeout pendek untuk admin client juga
    props.put(AdminClientConfig.REQUEST_TIMEOUT_MS_CONFIG, 3000); // 3 detik
    props.put(AdminClientConfig.DEFAULT_API_TIMEOUT_MS_CONFIG, 5000); // 5 detik
    return AdminClient.create(props);
  }
}