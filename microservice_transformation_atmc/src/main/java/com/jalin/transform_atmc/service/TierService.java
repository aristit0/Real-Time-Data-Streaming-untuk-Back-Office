package com.jalin.transform_atmc.service;

import com.jalin.transform_atmc.model.entity.MdTier;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class TierService {

    private final MetaDataService metaDataService;

    public TierService(MetaDataService metaDataService) {
        this.metaDataService = metaDataService;
    }

    public Integer getTierLevel(String bankCode, long amount) {
        log.debug("Getting tier level for bank: {}, amount: {}", bankCode, amount);
        List<MdTier> tiers = metaDataService.getTierCache().get(bankCode);

        if (tiers == null || tiers.isEmpty()) {
            log.warn("No tier rules found for bank code: {}", bankCode);
            return 0; // Default tier jika tidak ada rule
        }

        // Cari tier yang sesuai dengan amount dan ambil tier level tertinggi
        return tiers.stream()
                .filter(tier -> amount >= tier.getMin() && amount <= tier.getMax())
                .max(Comparator.comparing(MdTier::getTierLevel))
                .map(MdTier::getTierLevel)
                .orElse(0); // Default jika tidak ada tier yang cocok
    }
    
    // Anda bisa menambahkan logika untuk getIndexInvoice di sini jika diperlukan,
    // berdasarkan file referensi Generator.java dan IndexTransactionFeeRepository.
    // Untuk saat ini, kita akan fokus pada tiering terlebih dahulu.
    public Long getIndexInvoice(String bankCode, int tierLevel) {
        // Logika ini bisa menjadi sangat kompleks, melibatkan tanggal cutoff, dll.
        // Untuk saat ini, kita berikan nilai placeholder.
        log.debug("Getting index invoice for bank: {}, tier: {}", bankCode, tierLevel);
        if (tierLevel > 0) {
            return 1L; // Placeholder untuk "charge"
        }
        return 0L; // Placeholder untuk "not charge"
    }
}
