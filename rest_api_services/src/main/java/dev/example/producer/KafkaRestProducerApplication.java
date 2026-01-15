package dev.example.producer;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.context.annotation.ComponentScan; // ✅ TAMBAH IMPORT INI

@SpringBootApplication
@EnableScheduling
@EnableConfigurationProperties  // ✅ ENABLE CONFIGURATION PROPERTIES
@ComponentScan(basePackages = {
    "dev.example",          // app kamu
    "com.example"           // lokasi RocksQueue (jika ada)
})
public class KafkaRestProducerApplication {
  public static void main(String[] args) {
    SpringApplication.run(KafkaRestProducerApplication.class, args);
  }
}