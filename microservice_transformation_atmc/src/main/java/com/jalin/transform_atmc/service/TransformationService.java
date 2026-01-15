package com.jalin.transform_atmc.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jalin.transform_atmc.model.dto.FullDecodedDataDto;
import com.jalin.transform_atmc.model.dto.SimplifiedTransactionDataDto;
import com.jalin.transform_atmc.model.entity.MdTrxCategory;
import com.jalin.transform_atmc.model.entity.Stakeholder;
import com.jalin.transform_atmc.producer.AtmcConProducer;
import com.jalin.transform_atmc.util.GzipDecoder;
import com.jalin.transform_atmc.util.Parser;
import id.datalabs.transactions.TransactionRecord;
import id.datalabs.transactions.TrxDataCons;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.Map;

@Service
@Slf4j
public class TransformationService {

    private final ObjectMapper objectMapper;
    private final AtmcConProducer producer;
    private final MetaDataService metaDataService;
    private final TierService tierService;
    private final Parser ruleParser;
    private final ZoneId appZoneId = ZoneId.of("Asia/Jakarta");
    private final DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyMMdd").withZone(appZoneId);
    private final DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HHmmss").withZone(appZoneId);

    // Constants for field lengths based on DDL
    private static final int LENGTH_TRX_DATE = 6;
    private static final int LENGTH_TRX_TIME = 6;
    private static final int LENGTH_TERMINAL_CODE = 16;
    private static final int LENGTH_CARD_NUMBER = 225;
    private static final int LENGTH_MTI = 4;
    private static final int LENGTH_PROC_CODE = 6;
    private static final int LENGTH_AMOUNT = 15;
    private static final int LENGTH_RESP_CODE = 10;
    private static final int LENGTH_ACQUIRER = 6;
    private static final int LENGTH_ISSUER = 6;
    private static final int LENGTH_REF_NUMBER = 12;
    private static final int LENGTH_BIT11 = 30;
    private static final int LENGTH_BIT32 = 30;
    private static final int LENGTH_BIT38 = 30;
    private static final int LENGTH_BIT43 = 40;
    private static final int LENGTH_BIT49 = 30;
    private static final int LENGTH_RCV_DATE = 6;
    private static final int LENGTH_RCV_TIME = 6;
    private static final int LENGTH_DESTINATION = 3;
    private static final int LENGTH_DESTINATION_ACCOUNT = 28;
    private static final int LENGTH_DESTINATION_OWNER = 30;
    private static final int LENGTH_ADDITIONAL_RESP_CODE = 2;
    private static final int LENGTH_POINT_OF_SERVICE = 3;
    private static final int LENGTH_BIT55 = 60;
    private static final int LENGTH_BILLER = 6;
    private static final int LENGTH_BIT102 = 50;
    private static final int LENGTH_MT_ORDER_ID = 50;
    private static final int LENGTH_DE28 = 15;
    private static final int LENGTH_MC = 15;
    private static final int LENGTH_MT = 5;
    private static final int LENGTH_DE127 = 30;
    private static final int LENGTH_DE100 = 30;
    private static final int LENGTH_DE32 = 30;
    private static final int LENGTH_RC_REVERSAL = 10;
    private static final int LENGTH_UUID = 50;
    private static final int LENGTH_TRX_CATEGORY = 1;
    private static final int LENGTH_TRX_REASON_CODE = 3;
    private static final int LENGTH_REVERSAL_REASON = 10;
    private static final int LENGTH_CARD_NUMBER_PLAIN = 255;

    public TransformationService(ObjectMapper objectMapper, AtmcConProducer producer, MetaDataService metaDataService, TierService tierService, Parser ruleParser) {
        this.objectMapper = objectMapper;
        this.producer = producer;
        this.metaDataService = metaDataService;
        this.tierService = tierService;
        this.ruleParser = ruleParser;
    }

    public void processTransaction(TransactionRecord rawData) {
        String uuid = rawData.getUuid().toString();
        log.info("Processing transaction with UUID: {}", uuid);

        try {
            // Log raw data dari Kafka
            logRawKafkaData(rawData);

            // Decompress and deserialize the transaction data
            String decodedString = GzipDecoder.decompressFromGzBase64(rawData.getTransactionData().toString());
            
            // Log hasil decompress
            logDecompressedData(decodedString);

            FullDecodedDataDto decodedData = objectMapper.readValue(decodedString, FullDecodedDataDto.class);

            // Log struktur DTO setelah parsing
            logParsedDtoStructure(decodedData);

            // Map and enhance the raw data
            TrxDataCons transformedData = mapAndEnhance(rawData, decodedData);

            // Send the transformed data to Kafka topic
            producer.send(transformedData);
            log.info("Successfully processed and produced message for UUID: {}", uuid);

        } catch (Exception e) {
            log.error("Failed to process transaction for UUID [{}]: {}", uuid, e.getMessage(), e);
        }
    }

    private void logRawKafkaData(TransactionRecord rawData) {
        log.info("=== RAW KAFKA DATA ===");
        log.info("UUID: {}", rawData.getUuid());
        log.info("TransactionData (encoded length): {}", 
                rawData.getTransactionData() != null ? rawData.getTransactionData().length() : "NULL");
        log.info("AcquirerParticipantId: {}", rawData.getAcquirerParticipantId());
        log.info("IssuerParticipantId: {}", rawData.getIssuerParticipantId());
        log.info("DeviceId: {}", rawData.getDeviceId());
        log.info("TransactionAmount: {}", rawData.getTransactionAmount());
        log.info("TransactionCurrency: {}", rawData.getTransactionCurrency());
        log.info("TransactionResult: {}", rawData.getTransactionResult());
        log.info("AcquirerRrn: {}", rawData.getAcquirerRrn());
        log.info("Network: {}", rawData.getNetwork());
        log.info("Creator: {}", rawData.getCreator());
        log.info("MessageType: {}", rawData.getMessageType());
        log.info("=== END RAW KAFKA DATA ===");
    }

    private void logDecompressedData(String decodedString) {
        log.info("=== DECOMPRESSED DATA ===");
        log.info("Decompressed length: {}", decodedString.length());
        if (decodedString.length() > 1000) {
            log.info("First 500 chars: {}", decodedString.substring(0, 500));
            log.info("Last 500 chars: {}", decodedString.substring(decodedString.length() - 500));
        } else {
            log.info("Full content: {}", decodedString);
        }
        log.info("=== END DECOMPRESSED DATA ===");
    }

    private void logParsedDtoStructure(FullDecodedDataDto decodedData) {
        log.info("=== PARSED DTO STRUCTURE ===");
        log.info("TieredData: {}", decodedData.getTieredData() != null ? "NOT NULL" : "NULL");
        
        if (decodedData.getTieredData() != null) {
            log.info("Fields map: {}", decodedData.getTieredData().getFields() != null ? "NOT NULL" : "NULL");
            if (decodedData.getTieredData().getFields() != null) {
                log.info("Total fields: {}", decodedData.getTieredData().getFields().size());
                log.info("Available field names: {}", decodedData.getAvailableFieldNames());
                
                // Log important fields
                String[] importantFields = {
                    "PAN", "MASK_PAN", "MSGTYPE", "PROCCODE", "RC", "STAN", 
                    "AIIC", "AIR", "MERCHANT_LOCATION", "POSENTRY", "DE48", 
                    "MC", "MT", "DT", "PROD", "TID", "AMOUNT"
                };
                
                log.info("=== IMPORTANT FIELD VALUES ===");
                for (String field : importantFields) {
                    String value = decodedData.getFieldValue(field);
                    FullDecodedDataDto.FieldDetail fieldDetail = decodedData.getFieldDetail(field);
                    if (fieldDetail != null) {
                        log.info("{}: value='{}', name='{}', tiers='{}'", 
                                field, value, fieldDetail.getName(), fieldDetail.getTiers());
                    } else {
                        log.info("{}: NOT FOUND", field);
                    }
                }
                log.info("=== END IMPORTANT FIELD VALUES ===");
            }
        }
        
        log.info("EndpointData: {}", decodedData.getEndpointData() != null ? "NOT NULL" : "NULL");
        log.info("=== END PARSED DTO STRUCTURE ===");
    }

    private TrxDataCons mapAndEnhance(TransactionRecord rawData, FullDecodedDataDto decodedData) throws JsonProcessingException {
        Instant trxInstant = Instant.ofEpochMilli(rawData.getTransactionDatetime());
        Instant rcvInstant = Instant.ofEpochMilli(rawData.getProcessedDatetime());

        // Extract and enrich stakeholder data dengan logic yang diperbaiki
        String acquirerCode = String.valueOf(rawData.getAcquirerParticipantId());
        String issuerCode = String.valueOf(rawData.getIssuerParticipantId());
        String acquirerName = getStakeholderNameFromCache(acquirerCode, "Acquirer");
        String issuerName = getStakeholderNameFromCache(issuerCode, "Issuer");

        // AMOUNT dengan tier fallback logic
        String amount = extractAmountWithTierFallback(decodedData);
        
        // Log untuk debugging AMOUNT
        logAmountDetails(decodedData, amount);

        // Extract card number information dengan logic yang diperbaiki
        CardNumberInfo cardNumberInfo = extractCardNumberInfo(decodedData);
        
        // PERBAIKAN: Extract additional fields untuk rule engine
        String pcApproach = determinePcApproach(decodedData, rawData);
        String pcApproachEnc = determinePcApproachEnc(decodedData);

        // Prepare simplified transaction data first
        SimplifiedTransactionDataDto simplifiedDto = new SimplifiedTransactionDataDto(
                truncateString(Optional.ofNullable(rawData.getNetwork()).map(CharSequence::toString).orElse(null), 50), // Assume reasonable length
                truncateString(Optional.ofNullable(rawData.getCreator()).map(CharSequence::toString).orElse(null), 50), // Assume reasonable length
                rawData.getMessageType(),
                truncateString(Optional.ofNullable(rawData.getUuid()).map(CharSequence::toString).orElse(null), LENGTH_UUID),
                rawData.getTransactionResult(),
                decodedData.getFieldValue("DT"),
                truncateString(cardNumberInfo.maskedCardNumber, LENGTH_CARD_NUMBER_PLAIN), // Gunakan masked card number
                truncateString(Optional.ofNullable(rawData.getAcquirerRrn()).map(CharSequence::toString).orElse(null), LENGTH_REF_NUMBER),
                rawData.getMessageClass(),
                rawData.getNetworkStatus()
        );
        String simplifiedJson = objectMapper.writeValueAsString(simplifiedDto);

        // Determine additional fields from raw data
        Integer channelTypeId = determineChannelType(decodedData);
        Integer transferIndicator = determineTransferIndicator(decodedData);
        Integer reversalIndicator = determineReversalIndicator(decodedData);
        String pointOfService = truncateString(extractPointOfService(decodedData), LENGTH_POINT_OF_SERVICE);
        String additionalRespCode = truncateString(determineAdditionalRespCode(decodedData), LENGTH_ADDITIONAL_RESP_CODE);
        String biller = truncateString(determineBiller(decodedData), LENGTH_BILLER);

        // Extract specific fields dengan logic yang benar
        String mti = truncateString(extractMti(decodedData), LENGTH_MTI);
        String procCode = truncateString(extractProcCode(decodedData), LENGTH_PROC_CODE);
        String respCode = truncateString(extractRespCode(decodedData), LENGTH_RESP_CODE);
        String bit11 = truncateString(extractBit11(decodedData), LENGTH_BIT11);
        String bit32 = truncateString(extractBit32(decodedData), LENGTH_BIT32);
        String bit38 = truncateString(extractBit38(decodedData), LENGTH_BIT38);
        String bit43 = truncateString(extractBit43(decodedData), LENGTH_BIT43);
        String de48 = extractDe48(decodedData); // MEDIUMTEXT, no truncation needed
        String mc = truncateString(extractMc(decodedData), LENGTH_MC);
        String mt = truncateString(extractMt(decodedData), LENGTH_MT);

        // Build the TrxDataCons record dengan field-field yang sudah di-extract dan di-truncate
        TrxDataCons.Builder builder = TrxDataCons.newBuilder()
                .setTRXSTS(rawData.getTransactionResult())
                .setTRXDATE(truncateString(dateFormatter.format(trxInstant), LENGTH_TRX_DATE))
                .setTRXTIME(truncateString(timeFormatter.format(trxInstant), LENGTH_TRX_TIME))
                .setTERMINALCODE(truncateString(rawData.getDeviceId().toString(), LENGTH_TERMINAL_CODE))
                .setCARDNUMBER(truncateString(cardNumberInfo.encryptedCardNumber, LENGTH_CARD_NUMBER))
                .setMTI(mti != null ? mti : "")
                .setPROCCODE(procCode != null ? procCode : "")
                .setAMOUNT(truncateString(amount, LENGTH_AMOUNT))
                .setRESPCODE(respCode != null ? respCode : "")
                .setACQUIRER(truncateString(acquirerName, LENGTH_ACQUIRER))
                .setISSUER(truncateString(issuerName, LENGTH_ISSUER))
                .setREFNUMBER(truncateString(rawData.getAcquirerRrn().toString(), LENGTH_REF_NUMBER))
                .setBIT11(bit11 != null ? bit11 : "")
                .setBIT32(bit32 != null ? bit32 : "")
                .setBIT38(bit38 != null ? bit38 : "")
                .setBIT43(bit43 != null ? bit43 : "")
                .setBIT49(truncateString(String.valueOf(rawData.getTransactionCurrency()), LENGTH_BIT49))
                .setRCVDATE(truncateString(dateFormatter.format(rcvInstant), LENGTH_RCV_DATE))
                .setRCVTIME(truncateString(timeFormatter.format(rcvInstant), LENGTH_RCV_TIME))
                .setBUSINESSDATE(LocalDate.ofInstant(Instant.ofEpochSecond(rawData.getAcquirerSettlementDate() * 86400L), ZoneId.of("UTC")))
                .setCHANNELTYPEID(channelTypeId != null ? channelTypeId : 1)
                .setDESTINATION(truncateString(getDestination(decodedData), LENGTH_DESTINATION))
                .setDESTINATIONACCOUNT(truncateString(getDestinationAccount(decodedData), LENGTH_DESTINATION_ACCOUNT))
                .setDESTINATIONOWNER(truncateString(getDestinationOwner(decodedData), LENGTH_DESTINATION_OWNER))
                .setTRANSFERINDICATOR(transferIndicator != null ? transferIndicator : 0)
                .setADDITIONALRESPCODE(additionalRespCode)
                .setPOINTOFSERVICE(pointOfService)
                .setBIT55(truncateString(extractBit55FromFields(decodedData), LENGTH_BIT55))
                .setBILLER(biller)
                .setBIT102(truncateString(getBit102(decodedData), LENGTH_BIT102))
                .setTRANSACTIONDATA(simplifiedJson) // MEDIUMTEXT, no truncation needed
                .setMTORDERID(truncateString(getMtOrderId(decodedData), LENGTH_MT_ORDER_ID))
                .setDE48(de48) // MEDIUMTEXT, no truncation needed
                .setDE28(truncateString(extractDe28FromFields(decodedData), LENGTH_DE28))
                .setMC(mc)
                .setMT(mt)
                .setDE127(truncateString(extractDe127FromFields(decodedData), LENGTH_DE127))
                .setDE100(truncateString(extractDe100FromFields(decodedData), LENGTH_DE100))
                .setDE32(truncateString(extractDe32FromFields(decodedData), LENGTH_DE32))
                .setREVERSAL(reversalIndicator != null ? reversalIndicator : 0)
                .setRCREVERSAL(truncateString(getRcReversal(decodedData), LENGTH_RC_REVERSAL))
                .setUUID(truncateString(rawData.getUuid().toString(), LENGTH_UUID))
                .setTRXCATEGORY("N")
                .setTRXREASONCODE(truncateString(getTrxReasonCode(decodedData), LENGTH_TRX_REASON_CODE))
                .setREVERSALREASON(truncateString(getReversalReason(decodedData), LENGTH_REVERSAL_REASON))
                .setCARDNUMBERPLAIN(truncateString(cardNumberInfo.plainCardNumber, LENGTH_CARD_NUMBER_PLAIN))
                .setINDEXINVOICE(0L)
                .setBANKINVOICE("")
                .setTIERLEVELINVOICE(0)
                .setRCINVOICE(truncateString(getRcInvoice(decodedData), LENGTH_RESP_CODE)) // Using RESP_CODE length as reference
                .setPCAPPROACH(truncateString(pcApproach, 10)) // Assuming reasonable length
                .setPCAPPROACHENC(truncateString(pcApproachEnc, 10)); // Assuming reasonable length

        // Set the transaction category based on rules
        String transactionCategory = determineTransactionCategory(builder.build(), pcApproach, pcApproachEnc);
        builder.setTRXCATEGORY(truncateString(transactionCategory, LENGTH_TRX_CATEGORY));

        // Handle tiering logic dengan fallback
        handleTieringLogic(rawData, issuerName, builder);

        return builder.build();
    }

    // Helper method untuk truncate string sesuai length yang diinginkan
    private String truncateString(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        if (value.length() <= maxLength) {
            return value;
        }
        log.warn("Truncating field from {} to {} characters: {}", value.length(), maxLength, value);
        return value.substring(0, maxLength);
    }

    // PERBAIKAN: Method stakeholder lookup yang lebih robust
    private String getStakeholderNameFromCache(String participantId, String type) {
        if (participantId == null || participantId.isBlank()) {
            log.warn("Enrichment lookup for {} skipped: Participant ID is null or blank.", type);
            return "";
        }
        
        // PERBAIKAN: Jangan normalize participant ID, gunakan langsung
        // Karena di database REN_ID sudah dalam format 1704, 1805, dll
        String lookupId = participantId;
        
        log.info("Enrichment lookup for {} Participant ID: '{}'", type, lookupId);

        // Coba cari stakeholder dengan berbagai cara
        String stakeholderName = findStakeholderByMultipleMethods(lookupId);
        
        if (stakeholderName != null && !stakeholderName.isEmpty()) {
            log.info("-> {} enrichment result for Participant ID '{}': {}", type, lookupId, stakeholderName);
            return stakeholderName;
        }

        log.warn("-> {} enrichment result for Participant ID '{}': NOT_FOUND", type, lookupId);
        log.info("Available stakeholder lookup methods exhausted for ID: {}", lookupId);
        
        return "";
    }

    // PERBAIKAN: Method helper untuk mencari stakeholder dengan berbagai cara
    private String findStakeholderByMultipleMethods(String lookupId) {
        // 1. Coba exact match di REN_ID cache
        Stakeholder stakeholder = metaDataService.getStakeholderByRenId(lookupId);
        if (stakeholder != null) {
            return getStakeholderDisplayName(stakeholder);
        }
        
        // 2. Coba exact match di code cache  
        stakeholder = metaDataService.getStakeholderByCode(lookupId);
        if (stakeholder != null) {
            return getStakeholderDisplayName(stakeholder);
        }
        
        // 3. Coba dengan menambahkan leading zero jika ID pendek (3 digit)
        if (lookupId.length() == 3) {
            String paddedId = "0" + lookupId; // 704 -> 0704
            stakeholder = metaDataService.getStakeholderByRenId(paddedId);
            if (stakeholder != null) {
                return getStakeholderDisplayName(stakeholder);
            }
        }
        
        // 4. Coba dengan menambahkan prefix '1' jika ID 3 digit (704 -> 1704)
        if (lookupId.length() == 3) {
            String prefixedId = "1" + lookupId; // 704 -> 1704
            stakeholder = metaDataService.getStakeholderByRenId(prefixedId);
            if (stakeholder != null) {
                return getStakeholderDisplayName(stakeholder);
            }
        }
        
        // 5. Cari di semua stakeholder untuk partial match
        for (Map.Entry<String, Stakeholder> entry : metaDataService.getStakeholderByRenIdCache().entrySet()) {
            if (entry.getKey().endsWith(lookupId) || entry.getKey().contains(lookupId)) {
                return getStakeholderDisplayName(entry.getValue());
            }
        }
        
        return "";
    }

    // Method helper untuk mendapatkan nama stakeholder yang akan ditampilkan
    private String getStakeholderDisplayName(Stakeholder stakeholder) {
        if (stakeholder.getStakeholderAlias() != null && !stakeholder.getStakeholderAlias().isBlank()) {
            return stakeholder.getStakeholderAlias();
        }
        if (stakeholder.getStakeholderName() != null && !stakeholder.getStakeholderName().isBlank()) {
            return stakeholder.getStakeholderName();
        }
        return "";
    }

    // Method untuk handle tiering logic dengan fallback
    private void handleTieringLogic(TransactionRecord rawData, String issuerName, TrxDataCons.Builder builder) {
        if (issuerName != null && !issuerName.isEmpty()) {
            try {
                int tierLevel = tierService.getTierLevel(issuerName, rawData.getTransactionAmount());
                long indexInvoice = tierService.getIndexInvoice(issuerName, tierLevel);

                builder.setTIERLEVELINVOICE(tierLevel);
                builder.setINDEXINVOICE(indexInvoice);
                builder.setBANKINVOICE(truncateString(issuerName, LENGTH_ISSUER));
                log.info("Tiering result for UUID {}: Bank='{}', Tier={}, Index={}", 
                        rawData.getUuid(), issuerName, tierLevel, indexInvoice);
            } catch (Exception e) {
                log.warn("Tiering failed for UUID {}: {}", rawData.getUuid(), e.getMessage());
                // Set default values
                setDefaultTieringValues(builder);
            }
        } else {
            log.warn("Tiering skipped for UUID {}: Issuer not found", rawData.getUuid());
            // Set default values
            setDefaultTieringValues(builder);
        }
    }

    // Method untuk set default tiering values
    private void setDefaultTieringValues(TrxDataCons.Builder builder) {
        builder.setTIERLEVELINVOICE(0);
        builder.setINDEXINVOICE(0L);
        builder.setBANKINVOICE("");
    }

    // Inner class untuk menangani informasi card number
    private static class CardNumberInfo {
        String encryptedCardNumber;
        String plainCardNumber;
        String maskedCardNumber;

        CardNumberInfo(String encrypted, String plain, String masked) {
            this.encryptedCardNumber = encrypted;
            this.plainCardNumber = plain;
            this.maskedCardNumber = masked;
        }
    }

    // Method untuk extract card number information dengan logic yang komprehensif
    private CardNumberInfo extractCardNumberInfo(FullDecodedDataDto decodedData) {
        String pan = decodedData.getFieldValue("PAN");
        String maskPan = decodedData.getFieldValue("MASK_PAN");
        
        log.info("=== CARD NUMBER EXTRACTION ===");
        log.info("PAN found: {}", pan != null && !pan.isEmpty());
        log.info("MASK_PAN found: {}", maskPan != null && !maskPan.isEmpty());
        
        // Default values
        String encryptedCardNumber = "";
        String plainCardNumber = "";
        String maskedCardNumber = "";

        // Logic untuk menentukan card numbers
        if (pan != null && !pan.isEmpty()) {
            // PAN tersedia - gunakan untuk encrypted card number
            encryptedCardNumber = pan;
            log.info("Using PAN for encrypted card number: {}", maskPanForLog(pan));
            
            // Untuk CARDNUMBERPLAIN, gunakan MASK_PAN karena PAN sudah terenkripsi
            // CARDNUMBERPLAIN seharusnya berisi nomor kartu yang bisa dibaca (plain/masked)
            if (maskPan != null && !maskPan.isEmpty()) {
                plainCardNumber = maskPan;
                log.info("Using MASK_PAN for plain card number: {}", maskPan);
            } else {
                // Jika MASK_PAN tidak tersedia, generate masked version dari PAN
                plainCardNumber = maskPanForDisplay(pan);
                log.info("Generated masked PAN for plain card number: {}", plainCardNumber);
            }
        } else if (maskPan != null && !maskPan.isEmpty()) {
            // Jika PAN tidak tersedia, gunakan MASK_PAN untuk encrypted
            encryptedCardNumber = maskPan;
            plainCardNumber = maskPan;
            log.info("Using MASK_PAN for both encrypted and plain card number: {}", maskPan);
        }
        
        // Masked card number selalu dari MASK_PAN untuk simplified DTO
        maskedCardNumber = maskPan != null ? maskPan : "";
        
        log.info("Final card number assignment:");
        log.info("- Encrypted (CARDNUMBER): {}", maskPanForLog(encryptedCardNumber));
        log.info("- Plain (CARDNUMBERPLAIN): {}", plainCardNumber);
        log.info("- Masked (simplified DTO): {}", maskedCardNumber);
        log.info("=== END CARD NUMBER EXTRACTION ===");
        
        return new CardNumberInfo(
            truncateString(encryptedCardNumber, LENGTH_CARD_NUMBER),
            truncateString(plainCardNumber, LENGTH_CARD_NUMBER_PLAIN),
            truncateString(maskedCardNumber, LENGTH_CARD_NUMBER_PLAIN)
        );
    }

    // Helper method untuk masking PAN dalam log (security)
    private String maskPanForLog(String pan) {
        if (pan == null || pan.length() < 8) return "***";
        // Jika PAN sudah terenkripsi (dimulai dengan @), tampilkan sebagian
        if (pan.startsWith("@")) {
            return pan.substring(0, 6) + "******" + pan.substring(pan.length() - 4);
        }
        return pan.substring(0, 6) + "******" + pan.substring(pan.length() - 4);
    }

    // Helper method untuk masking PAN untuk display
    private String maskPanForDisplay(String pan) {
        if (pan == null || pan.length() < 8) return "***";
        // Jika PAN sudah terenkripsi (dimulai dengan @), return empty string
        if (pan.startsWith("@")) {
            return ""; // PAN terenkripsi tidak bisa di-display
        }
        // Untuk PAN plain, lakukan masking
        return pan.substring(0, 6) + "XXXXXX" + pan.substring(pan.length() - 4);
    }

    // PERBAIKAN: Method untuk determine PC Approach untuk MVEL rules
    private String determinePcApproach(FullDecodedDataDto decodedData, TransactionRecord rawData) {
        try {
            // Coba ambil dari berbagai field yang mungkin
            String[] possibleFields = {"PC_APPROACH", "PCAPPROACH", "APPROACH", "PC_APP"};
            
            for (String field : possibleFields) {
                String pcApproach = decodedData.getFieldValue(field);
                if (pcApproach != null && !pcApproach.isEmpty()) {
                    log.info("Found PC_APPROACH in field '{}': {}", field, pcApproach);
                    return pcApproach;
                }
            }
            
            // PERBAIKAN: Fallback logic berdasarkan data yang ada
            String de48 = decodedData.getFieldValue("DE48");
            if (de48 != null && de48.contains("009")) {
                log.info("Using fallback PC_APPROACH '009' from DE48");
                return "009";
            }
            
            // PERBAIKAN: Cek dari PROCCODE atau field lainnya
            String procCode = decodedData.getFieldValue("PROCCODE");
            if (procCode != null && procCode.startsWith("23")) {
                log.info("Using fallback PC_APPROACH '009' for PROCCODE: {}", procCode);
                return "009";
            }
            
            log.info("No PC_APPROACH found, using empty string");
            return ""; // Empty string jika tidak ditemukan
        } catch (Exception e) {
            log.warn("Failed to determine PC_APPROACH: {}", e.getMessage());
            return "";
        }
    }

    // PERBAIKAN: Method untuk determine PC Approach Encrypted
    private String determinePcApproachEnc(FullDecodedDataDto decodedData) {
        try {
            String[] possibleFields = {"PC_APPROACH_ENC", "PCAPPROACHENC", "APPROACH_ENC", "ENCRYPTION_IND"};
            
            for (String field : possibleFields) {
                String pcApproachEnc = decodedData.getFieldValue(field);
                if (pcApproachEnc != null && !pcApproachEnc.isEmpty()) {
                    log.info("Found PC_APPROACH_ENC in field '{}': {}", field, pcApproachEnc);
                    return pcApproachEnc;
                }
            }
            
            // PERBAIKAN: Default logic berdasarkan PAN encryption
            String pan = decodedData.getFieldValue("PAN");
            if (pan != null && pan.startsWith("@")) {
                log.info("Using PC_APPROACH_ENC '1' for encrypted PAN");
                return "1"; // Terenkripsi
            }
            
            log.info("No PC_APPROACH_ENC found, using default '0'");
            return "0"; // Default tidak terenkripsi
        } catch (Exception e) {
            log.warn("Failed to determine PC_APPROACH_ENC: {}", e.getMessage());
            return "0";
        }
    }

    // Method untuk extract AMOUNT dengan tier fallback logic
    private String extractAmountWithTierFallback(FullDecodedDataDto decodedData) {
        // Gunakan method dari DTO yang sudah di-enhance
        String amount = decodedData.getFieldValueWithTierFallback("AMOUNT");
        
        if (amount == null) {
            log.warn("No valid AMOUNT found, using default: 0");
            return "0";
        }
        
        log.info("Final AMOUNT selected: {}", amount);
        return amount;
    }

    // Method untuk logging detail AMOUNT
    private void logAmountDetails(FullDecodedDataDto decodedData, String finalAmount) {
        log.info("=== AMOUNT DETAILS ===");
        FullDecodedDataDto.FieldDetail amountField = decodedData.getFieldDetail("AMOUNT");
        
        if (amountField != null) {
            log.info("Main Value: {}", amountField.getValue());
            log.info("Tiers: {}", amountField.getTiers());
            
            if (amountField.getTiers() != null) {
                log.info("OT Tier: {}", amountField.getTiers().get("OT"));
                log.info("IN Tier: {}", amountField.getTiers().get("IN"));
            }
            
            log.info("Final Selected Amount: {}", finalAmount);
        } else {
            log.info("AMOUNT field not found");
        }
        log.info("=== END AMOUNT DETAILS ===");
    }

    // Method untuk extract MTI dari MSGTYPE
    private String extractMti(FullDecodedDataDto decodedData) {
        String msgType = decodedData.getFieldValue("MSGTYPE");
        if (msgType != null && !msgType.isEmpty()) {
            log.info("Extracted MTI from MSGTYPE: {}", msgType);
            return msgType;
        }
        log.warn("MTI not found in MSGTYPE");
        return "";
    }

    // Method untuk extract PROC_CODE dari PROCCODE
    private String extractProcCode(FullDecodedDataDto decodedData) {
        String procCode = decodedData.getFieldValue("PROCCODE");
        if (procCode != null && !procCode.isEmpty()) {
            log.info("Extracted PROC_CODE from PROCCODE: {}", procCode);
            return procCode;
        }
        log.warn("PROC_CODE not found in PROCCODE");
        return "";
    }

    // Method untuk extract RESP_CODE dari RC
    private String extractRespCode(FullDecodedDataDto decodedData) {
        String rc = decodedData.getFieldValue("RC");
        if (rc != null && !rc.isEmpty()) {
            log.info("Extracted RESP_CODE from RC: {}", rc);
            return rc;
        }
        log.warn("RESP_CODE not found in RC");
        return "";
    }

    // Method untuk extract BIT11 dari STAN
    private String extractBit11(FullDecodedDataDto decodedData) {
        String stan = decodedData.getFieldValue("STAN");
        if (stan != null && !stan.isEmpty()) {
            log.info("Extracted BIT11 from STAN: {}", stan);
            return stan;
        }
        log.warn("BIT11 not found in STAN");
        return "";
    }

    // Method untuk extract BIT32 dari AIIC
    private String extractBit32(FullDecodedDataDto decodedData) {
        String aiic = decodedData.getFieldValue("AIIC");
        if (aiic != null && !aiic.isEmpty()) {
            log.info("Extracted BIT32 from AIIC: {}", aiic);
            return aiic;
        }
        log.warn("BIT32 not found in AIIC");
        return "";
    }

    // Method untuk extract BIT38 dari AIR
    private String extractBit38(FullDecodedDataDto decodedData) {
        String air = decodedData.getFieldValue("AIR");
        if (air != null && !air.isEmpty()) {
            log.info("Extracted BIT38 from AIR: {}", air);
            return air;
        }
        log.warn("BIT38 not found in AIR");
        return "";
    }

    // Method untuk extract BIT43 dari MERCHANT_LOCATION
    private String extractBit43(FullDecodedDataDto decodedData) {
        String merchantLocation = decodedData.getFieldValue("MERCHANT_LOCATION");
        if (merchantLocation != null && !merchantLocation.isEmpty()) {
            log.info("Extracted BIT43 from MERCHANT_LOCATION: {}", merchantLocation);
            return merchantLocation;
        }
        log.warn("BIT43 not found in MERCHANT_LOCATION");
        return "";
    }

    // Method untuk extract POINT_OF_SERVICE dari POSENTRY
    private String extractPointOfService(FullDecodedDataDto decodedData) {
        String posEntry = decodedData.getFieldValue("POSENTRY");
        if (posEntry != null && !posEntry.isEmpty()) {
            log.info("Extracted POINT_OF_SERVICE from POSENTRY: {}", posEntry);
            return posEntry;
        }
        log.warn("POINT_OF_SERVICE not found in POSENTRY");
        return "";
    }

    // Method untuk extract DE48
    private String extractDe48(FullDecodedDataDto decodedData) {
        String de48 = decodedData.getFieldValue("DE48");
        if (de48 != null && !de48.isEmpty()) {
            log.info("Extracted DE48: {}", de48);
            return de48;
        }
        log.warn("DE48 not found");
        return "";
    }

    // Method untuk extract MC
    private String extractMc(FullDecodedDataDto decodedData) {
        String mc = decodedData.getFieldValue("MC");
        if (mc != null && !mc.isEmpty()) {
            log.info("Extracted MC: {}", mc);
            return mc;
        }
        log.warn("MC not found");
        return "";
    }

    // Method untuk extract MT
    private String extractMt(FullDecodedDataDto decodedData) {
        String mt = decodedData.getFieldValue("MT");
        if (mt != null && !mt.isEmpty()) {
            log.info("Extracted MT: {}", mt);
            return mt;
        }
        log.warn("MT not found");
        return "";
    }

    // Enhanced helper methods dengan logika yang lebih baik
    private Integer determineChannelType(FullDecodedDataDto decodedData) {
        try {
            // Coba ambil dari berbagai field yang mungkin
            String channelType = decodedData.getFieldValue("CHANNEL_TYPE");
            if (channelType != null) {
                return Integer.parseInt(channelType);
            }
            
            // Fallback: determine dari PROD atau field lainnya
            String product = decodedData.getFieldValue("PROD");
            if ("ATM".equalsIgnoreCase(product)) {
                return 1;
            } else if ("POS".equalsIgnoreCase(product)) {
                return 2;
            } else if ("ECOM".equalsIgnoreCase(product)) {
                return 3;
            }
            
            return 1; // Default ATM channel
        } catch (Exception e) {
            log.warn("Failed to determine CHANNEL_TYPE, using default value 1");
            return 1;
        }
    }

    private Integer determineTransferIndicator(FullDecodedDataDto decodedData) {
        try {
            String procCode = decodedData.getFieldValue("PROCCODE");
            // Jika proccode mengandung transfer (misal: 010000 untuk transfer)
            if (procCode != null && procCode.startsWith("01")) {
                return 1;
            }
            return 0; // Default non-transfer
        } catch (Exception e) {
            return 0;
        }
    }

    private Integer determineReversalIndicator(FullDecodedDataDto decodedData) {
        try {
            String mti = decodedData.getFieldValue("MSGTYPE");
            // MTI 0400/0420 biasanya untuk reversal
            if (mti != null && (mti.equals("0400") || mti.equals("0420"))) {
                return 1;
            }
            return 0;
        } catch (Exception e) {
            return 0;
        }
    }

    private String determineAdditionalRespCode(FullDecodedDataDto decodedData) {
        // Cari additional response code dari berbagai field
        String additionalRc = decodedData.getFieldValue("ADDITIONAL_RC");
        if (additionalRc != null) return additionalRc;
        
        String finalRc = decodedData.getFieldValue("FINAL_RC");
        if (finalRc != null && !finalRc.equals(decodedData.getFieldValue("RC"))) {
            return finalRc;
        }
        
        return "";
    }

    private String determineBiller(FullDecodedDataDto decodedData) {
        String billerId = decodedData.getFieldValue("BILLER_IDENTIFICATION_CODE");
        if (billerId != null) return billerId;
        
        String companyCode = decodedData.getFieldValue("COMPANYCODE");
        if (companyCode != null) return companyCode;
        
        return "";
    }

    // Methods untuk extract dari endpoint data
    private String extractBit55FromFields(FullDecodedDataDto decodedData) {
        // Coba ambil dari field yang mungkin mengandung BIT55 data
        String de48 = decodedData.getFieldValue("DE48");
        if (de48 != null && !de48.isEmpty()) {
            return de48.substring(0, Math.min(de48.length(), LENGTH_BIT55)); // limit length
        }
        return "";
    }

    private String extractDe28FromFields(FullDecodedDataDto decodedData) {
        // DE28 biasanya transaction fee amount
        String surcharge = decodedData.getFieldValue("SURCHARGE");
        if (surcharge != null && !surcharge.equals("000000")) {
            return surcharge;
        }
        return "";
    }

    private String extractDe127FromFields(FullDecodedDataDto decodedData) {
        // DE127 bisa dari additional data
        String additionalData = decodedData.getFieldValue("ADDITIONAL_DATA_126");
        if (additionalData != null && !additionalData.isEmpty()) {
            return additionalData.substring(0, Math.min(additionalData.length(), LENGTH_DE127)); // limit length
        }
        return "";
    }

    private String extractDe100FromFields(FullDecodedDataDto decodedData) {
        // DE100 - receiving institution identification
        String aiic = decodedData.getFieldValue("AIIC");
        if (aiic != null) return aiic;
        return "";
    }

    private String extractDe32FromFields(FullDecodedDataDto decodedData) {
        // DE32 - acquiring institution identification  
        String aiic = decodedData.getFieldValue("AIIC");
        if (aiic != null) return aiic;
        return "";
    }

    // Basic helper methods (tetap dipertahankan)
    private String getDestination(FullDecodedDataDto decodedData) {
        return Optional.ofNullable(decodedData.getFieldValue("DESTINATION")).orElse("");
    }

    private String getDestinationAccount(FullDecodedDataDto decodedData) {
        return Optional.ofNullable(decodedData.getFieldValue("DESTINATION_ACCOUNT")).orElse("");
    }

    private String getDestinationOwner(FullDecodedDataDto decodedData) {
        return Optional.ofNullable(decodedData.getFieldValue("DESTINATION_OWNER")).orElse("");
    }

    private String getBit102(FullDecodedDataDto decodedData) {
        return Optional.ofNullable(decodedData.getFieldValue("BIT102")).orElse("");
    }

    private String getMtOrderId(FullDecodedDataDto decodedData) {
        return Optional.ofNullable(decodedData.getFieldValue("MT_ORDER_ID")).orElse("");
    }

    private String getRcReversal(FullDecodedDataDto decodedData) {
        return Optional.ofNullable(decodedData.getFieldValue("RC_REVERSAL")).orElse("");
    }

    private String getTrxReasonCode(FullDecodedDataDto decodedData) {
        return Optional.ofNullable(decodedData.getFieldValue("TRX_REASON_CODE")).orElse("");
    }

    private String getReversalReason(FullDecodedDataDto decodedData) {
        return Optional.ofNullable(decodedData.getFieldValue("REVERSAL_REASON")).orElse("");
    }

    private String getRcInvoice(FullDecodedDataDto decodedData) {
        return Optional.ofNullable(decodedData.getFieldValue("RC_INVOICE")).orElse("");
    }

    // ALTERNATIF: Buat class helper untuk rule context
    private static class RuleContext {
        public TrxDataCons transaction;
        public String pcApproach;
        public String pcEnc;
        public String acquirer;
        public String issuer;
        public String failureType = "";
        
        public RuleContext(TrxDataCons transaction, String pcApproach, String pcApproachEnc) {
            this.transaction = transaction;
            this.pcApproach = pcApproach;
            this.pcEnc = pcApproachEnc;
            
            // PERBAIKAN: Convert CharSequence to String
            this.acquirer = transaction.getACQUIRER() != null ? 
                        transaction.getACQUIRER().toString() : "";
            this.issuer = transaction.getISSUER() != null ? 
                        transaction.getISSUER().toString() : "";
        }
        
        // PERBAIKAN: Tambahkan getter methods untuk compatibility dengan MVEL
        public String getPcApproach() { return pcApproach; }
        public String getPcEnc() { return pcEnc; }
        public String getAcquirer() { return acquirer; }
        public String getIssuer() { return issuer; }
        public String getFailureType() { return failureType; }
        public TrxDataCons getTransaction() { return transaction; }
        
        // PERBAIKAN: Tambahkan method untuk access field transaction dengan $ prefix
        public String get$pcApproach() { return pcApproach; }
        public String get$pcEnc() { return pcEnc; }
        public String get$acquirer() { return acquirer; }
        public String get$issuer() { return issuer; }
        public String get$failureType() { return failureType; }
    }

    // ALTERNATIF: Method determineTransactionCategory dengan custom context
    private String determineTransactionCategory(TrxDataCons tempRecord, String pcApproach, String pcApproachEnc) {
        log.info("Starting rule engine evaluation for UUID {}", tempRecord.getUUID());
        
        // Buat custom context object
        RuleContext ruleContext = new RuleContext(tempRecord, pcApproach, pcApproachEnc);
        
        for (MdTrxCategory rule : metaDataService.getTransactionCategoryRules()) {
            if (rule.getRule() == null || rule.getRule().isBlank()) continue;
            log.debug("Evaluating rule ID {}: [{}]", rule.getId(), rule.getRule());
            try {
                // Gunakan ruleContext sebagai parameter
                if (ruleParser.evaluateCondition(rule.getRule(), ruleContext)) {
                    log.info("Rule matched for UUID {}. Setting TRX_CATEGORY to '{}'", tempRecord.getUUID(), rule.getValue());
                    return rule.getValue();
                }
            } catch (Exception e) {
                log.error("Error evaluating rule ID {} for UUID {}: {}", rule.getId(), tempRecord.getUUID(), e.getMessage());
            }
        }
        log.warn("No transaction category rule matched for UUID {}", tempRecord.getUUID());
        return "N"; // Default value sesuai DDL
    }
}