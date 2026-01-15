package com.jalin.transform_atmc.producer;

import id.datalabs.transactions.TrxDataCons;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;
import org.springframework.util.concurrent.ListenableFuture;
import org.springframework.util.concurrent.ListenableFutureCallback;

@Service
@Slf4j // <-- ANOTASI SUDAH ADA, MEMASTIKAN KONSISTENSI
public class AtmcConProducer {

    @Value("${app.outputTopic}")
    private String topicName;

    private final KafkaTemplate<String, TrxDataCons> kafkaTemplate;

    // Menggunakan constructor injection yang akan di-handle oleh Spring
    public AtmcConProducer(KafkaTemplate<String, TrxDataCons> trxDataConsKafkaTemplate) {
        this.kafkaTemplate = trxDataConsKafkaTemplate;
    }

    public void send(TrxDataCons record) {
        if (record == null) {
            log.warn("Attempted to send a null record, skipping.");
            return;
        }

        try {
            String key = record.getUUID() != null ? record.getUUID().toString() : java.util.UUID.randomUUID().toString();
            ListenableFuture<SendResult<String, TrxDataCons>> future = kafkaTemplate.send(topicName, key, record);

            future.addCallback(new ListenableFutureCallback<>() {
                @Override
                public void onSuccess(SendResult<String, TrxDataCons> result) {
                    log.info("Sent message=[{}] with offset=[{}]", record.getUUID(), result.getRecordMetadata().offset());
                }

                @Override
                public void onFailure(Throwable ex) {
                    log.error("Unable to send message=[{}] due to : {}", record.getUUID(), ex.getMessage());
                }
            });
        } catch (Exception e) {
            log.error("Exception while sending message for UUID [{}]: {}", record.getUUID(), e.getMessage(), e);
        }
    }
}