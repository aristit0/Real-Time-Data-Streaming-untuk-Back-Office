package com.jalin.transform_atmc.service;

import com.jalin.transform_atmc.model.entity.MdCutOff;
import com.jalin.transform_atmc.model.entity.MdTier;
import com.jalin.transform_atmc.model.entity.MdTrxCategory;
import com.jalin.transform_atmc.model.entity.Stakeholder;
import com.jalin.transform_atmc.repository.MdCutOffRepository;
import com.jalin.transform_atmc.repository.MdTierRepository;
import com.jalin.transform_atmc.repository.MdTrxCategoryRepository;
import com.jalin.transform_atmc.repository.StakeholderRepository;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
public class MetaDataService {

    private final StakeholderRepository stakeholderRepository;
    private final MdTrxCategoryRepository mdTrxCategoryRepository;
    private final MdTierRepository mdTierRepository;
    private final MdCutOffRepository mdCutOffRepository;

    // Caches - Gunakan ConcurrentHashMap untuk thread safety
    @Getter
    private Map<String, Stakeholder> stakeholderByRenIdCache = new ConcurrentHashMap<>();
    @Getter
    private Map<String, Stakeholder> stakeholderByCodeCache = new ConcurrentHashMap<>();
    @Getter
    private List<MdTrxCategory> transactionCategoryRules = List.of();
    @Getter
    private Map<String, List<MdTier>> tierCache = new ConcurrentHashMap<>();
    @Getter
    private Map<String, MdCutOff> cutOffCache = new ConcurrentHashMap<>();

    public MetaDataService(StakeholderRepository stakeholderRepository, MdTrxCategoryRepository mdTrxCategoryRepository, MdTierRepository mdTierRepository, MdCutOffRepository mdCutOffRepository) {
        this.stakeholderRepository = stakeholderRepository;
        this.mdTrxCategoryRepository = mdTrxCategoryRepository;
        this.mdTierRepository = mdTierRepository;
        this.mdCutOffRepository = mdCutOffRepository;
    }

    @PostConstruct
    public void loadAllMetaData() {
        log.info("🔥 Initializing metadata cache...");
        loadStakeholders();
        loadTransactionCategoryRules();
        loadTiers();
        loadCutOffs();
        log.info("✅ Metadata cache initialization complete.");
        
        // Log cache contents untuk debugging
        logStakeholderCacheContents();
    }

    private void loadStakeholders() {
        try {
            List<Stakeholder> stakeholders = stakeholderRepository.findAll();
            
            // Buat cache berdasarkan REN_ID (untuk lookup dari kode 1704, 1805, dll)
            stakeholderByRenIdCache = stakeholders.stream()
                    .filter(s -> s.getRenId() != null && !s.getRenId().isBlank())
                    .collect(Collectors.toConcurrentMap(
                        Stakeholder::getRenId, 
                        Function.identity(), 
                        (oldValue, newValue) -> newValue
                    ));
            
            // Juga buat cache berdasarkan STAKEHOLDER_CODE untuk kompatibilitas
            stakeholderByCodeCache = stakeholders.stream()
                    .filter(s -> s.getStakeholderCode() != null && !s.getStakeholderCode().isBlank())
                    .collect(Collectors.toConcurrentMap(
                        Stakeholder::getStakeholderCode, 
                        Function.identity(), 
                        (oldValue, newValue) -> newValue
                    ));
            
            log.info("Loaded {} stakeholders into REN_ID cache.", stakeholderByRenIdCache.size());
            log.info("Loaded {} stakeholders into CODE cache.", stakeholderByCodeCache.size());
        } catch (Exception e) {
            log.error("Failed to load stakeholders into cache.", e);
        }
    }

    private void loadTransactionCategoryRules() {
        try {
            transactionCategoryRules = mdTrxCategoryRepository.findAll();
            log.info("Loaded {} transaction category rules into cache.", transactionCategoryRules.size());
            
            // Log rules untuk debugging
            transactionCategoryRules.forEach(rule -> 
                log.debug("Rule ID {}: {} -> {}", rule.getId(), rule.getRule(), rule.getValue())
            );
        } catch (Exception e) {
            log.error("Failed to load transaction category rules into cache.", e);
        }
    }

    private void loadTiers() {
        try {
            List<MdTier> tiers = mdTierRepository.findAllCurrentTier();
            tierCache = tiers.stream()
                    .collect(Collectors.groupingBy(
                        MdTier::getBank, 
                        ConcurrentHashMap::new, 
                        Collectors.toList()
                    ));
            log.info("Loaded {} tier rule groups into cache.", tierCache.size());
            
            // Log tier cache untuk debugging
            tierCache.forEach((bank, tierList) -> 
                log.debug("Bank {} has {} tiers", bank, tierList.size())
            );
        } catch (Exception e) {
            log.error("Failed to load tier rules into cache.", e);
        }
    }

    private void loadCutOffs() {
        try {
            List<MdCutOff> cutOffs = mdCutOffRepository.findAllCurrentActive();
            cutOffCache = cutOffs.stream()
                    .collect(Collectors.toConcurrentMap(
                        MdCutOff::getBank, 
                        Function.identity()
                    ));
            log.info("Loaded {} cut-off rules into cache.", cutOffCache.size());
            
            // Log cut-off cache untuk debugging - HAPUS LINE YANG ERROR
            cutOffCache.forEach((bank, cutOff) -> 
                log.debug("Bank {} cut-off rule loaded", bank) // HAPUS getCutOffTime()
            );
        } catch (Exception e) {
            log.error("Failed to load cut-off rules into cache.", e);
        }
    }

    /**
     * Method utama untuk lookup stakeholder berdasarkan REN_ID
     * (digunakan untuk kode 1704, 1805, dll dari raw data)
     */
    public Stakeholder getStakeholderByRenId(String renId) {
        if (renId == null || renId.isBlank()) {
            return null;
        }
        return stakeholderByRenIdCache.get(renId);
    }

    /**
     * Method untuk lookup stakeholder berdasarkan STAKEHOLDER_CODE
     * (untuk kompatibilitas dengan kode lain jika diperlukan)
     */
    public Stakeholder getStakeholderByCode(String stakeholderCode) {
        if (stakeholderCode == null || stakeholderCode.isBlank()) {
            return null;
        }
        return stakeholderByCodeCache.get(stakeholderCode);
    }

    /**
     * Method untuk mendapatkan nama stakeholder berdasarkan REN_ID
     * Return alias jika ada, atau name jika alias tidak ada
     */
    public String getStakeholderNameByRenId(String renId) {
        Stakeholder stakeholder = getStakeholderByRenId(renId);
        if (stakeholder != null) {
            return stakeholder.getStakeholderAlias() != null ? 
                   stakeholder.getStakeholderAlias() : 
                   stakeholder.getStakeholderName();
        }
        return null;
    }

    /**
     * Utility method untuk logging cache contents
     */
    private void logStakeholderCacheContents() {
        log.info("=== STAKEHOLDER CACHE CONTENTS (REN_ID) ===");
        stakeholderByRenIdCache.forEach((renId, stakeholder) -> 
            log.info("REN_ID: {} -> Alias: '{}', Name: '{}', Code: '{}'", 
                renId, 
                stakeholder.getStakeholderAlias(),
                stakeholder.getStakeholderName(),
                stakeholder.getStakeholderCode())
        );
        log.info("=== END STAKEHOLDER CACHE ===");
    }

    /**
     * Method untuk manual refresh cache jika diperlukan
     */
    public void refreshCache() {
        log.info("Manual cache refresh triggered...");
        loadAllMetaData();
    }

    public String getStakeholderNameByParticipantId(String participantId) {
        if (participantId == null || participantId.isBlank()) {
            log.warn("Participant ID lookup failed: ID is null or empty");
            return "NOT_FOUND";
        }
        
        // Normalize participant ID - ambil 3 digit terakhir
        String normalizedId = participantId.length() > 3 ? 
                            participantId.substring(participantId.length() - 3) : 
                            participantId;
        
        log.info("Looking up stakeholder for participant ID: '{}' (normalized: '{}')", 
                participantId, normalizedId);
        
        // Coba cari di cache berdasarkan normalized ID
        Stakeholder stakeholder = stakeholderByRenIdCache.get(normalizedId);
        if (stakeholder == null) {
            // Coba cari di code cache juga
            stakeholder = stakeholderByCodeCache.get(normalizedId);
        }
        
        if (stakeholder != null) {
            String name = stakeholder.getStakeholderAlias() != null ? 
                        stakeholder.getStakeholderAlias() : 
                        stakeholder.getStakeholderName();
            log.info("Found stakeholder: {} for participant ID: {}", name, normalizedId);
            return name;
        }
        
        log.warn("Stakeholder not found for participant ID: '{}'", normalizedId);
        log.info("Available REN_IDs in cache: {}", stakeholderByRenIdCache.keySet());
        log.info("Available Codes in cache: {}", stakeholderByCodeCache.keySet());
        
        return "NOT_FOUND";
    }
}