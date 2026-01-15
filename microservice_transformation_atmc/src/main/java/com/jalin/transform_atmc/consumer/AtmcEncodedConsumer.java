package com.jalin.transform_atmc.consumer;

import com.jalin.transform_atmc.service.TransformationService;
import id.datalabs.transactions.TransactionRecord;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@Slf4j
@RequiredArgsConstructor
public class AtmcEncodedConsumer {

    private final TransformationService transformationService;

    /**
     * Method ini mendengarkan topic Kafka yang berisi data transaksi ATMC.
     * Berkat konfigurasi Avro, pesan yang masuk secara otomatis dideserialisasi
     * menjadi objek `TransactionRecord` yang siap pakai.
     *
     * @param record Objek transaksi yang sudah dideserialisasi dari format Avro.
     */
    @KafkaListener(
            topics = "${app.inputTopic}",
            groupId = "${app.consumerGroup}"
    )
    public void consume(TransactionRecord record) {
        if (record == null) {
            log.warn("Received a null record from topic '{}', skipping.", "${app.inputTopic}");
            return;
        }
        
        log.info("Received Avro message from topic '{}' with UUID: {}", "${app.inputTopic}", record.getUuid());
        try {
            // Langsung meneruskan objek Avro yang sudah jadi ke service untuk diproses lebih lanjut.
            // Tidak perlu lagi deserialisasi JSON manual di sini.
            transformationService.processTransaction(record);
        } catch (Exception e) {
            // Menangkap error umum yang mungkin terjadi selama pemrosesan di service.
            log.error("Error processing transaction with UUID [{}]: {}", record.getUuid(), e.getMessage(), e);
        }
    }
}

