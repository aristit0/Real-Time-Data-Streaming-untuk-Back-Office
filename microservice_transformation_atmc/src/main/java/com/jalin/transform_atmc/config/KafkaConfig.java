package com.jalin.transform_atmc.config;

import id.datalabs.transactions.TrxDataCons;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.kafka.KafkaProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.core.ProducerFactory;
import java.util.Map;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class KafkaConfig {

    private final KafkaProperties springKafkaProperties;

    @Bean
    public ProducerFactory<String, TrxDataCons> avroProducerFactory() {
        Map<String, Object> props = springKafkaProperties.buildProducerProperties();
        log.info("✅ Configuring Kafka AVRO Producer Factory...");
        log.info(" -> Producer Value Serializer: {}", props.get("value.serializer"));
        log.info(" -> Schema Registry URL: {}", props.get("schema.registry.url"));
        return new DefaultKafkaProducerFactory<>(props);
    }

    @Bean
    public KafkaTemplate<String, TrxDataCons> trxDataConsKafkaTemplate() {
        return new KafkaTemplate<>(avroProducerFactory());
    }
}

