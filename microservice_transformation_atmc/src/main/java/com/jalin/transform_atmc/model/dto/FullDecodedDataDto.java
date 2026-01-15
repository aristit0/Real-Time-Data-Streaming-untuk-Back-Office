package com.jalin.transform_atmc.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Collections;

@Data
@NoArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
@Slf4j
public class FullDecodedDataDto {

    @JsonProperty("tieredData")
    private TieredData tieredData;

    @JsonProperty("endpointData")
    private EndpointData endpointData;

    // Helper method to safely access nested fields
    public String getFieldValue(String fieldName) {
        return Optional.ofNullable(tieredData)
                .map(TieredData::getFields)
                .map(fields -> fields.get(fieldName))
                .map(FieldDetail::getValue)
                .orElse(null);
    }

    // Helper method to get all available field names
    public Set<String> getAvailableFieldNames() {
        return Optional.ofNullable(tieredData)
                .map(TieredData::getFields)
                .map(Map::keySet)
                .orElse(Collections.emptySet());
    }

    // Helper method to check if field exists
    public boolean hasField(String fieldName) {
        return Optional.ofNullable(tieredData)
                .map(TieredData::getFields)
                .map(fields -> fields.containsKey(fieldName))
                .orElse(false);
    }

    // Helper method to get field detail
    public FieldDetail getFieldDetail(String fieldName) {
        return Optional.ofNullable(tieredData)
                .map(TieredData::getFields)
                .map(fields -> fields.get(fieldName))
                .orElse(null);
    }

    // Enhanced method to get field value with tier fallback
    public String getFieldValueWithTierFallback(String fieldName) {
        FieldDetail fieldDetail = getFieldDetail(fieldName);
        
        if (fieldDetail == null) {
            log.debug("Field {} not found", fieldName);
            return null;
        }
        
        String value = fieldDetail.getValue();
        Map<String, String> tiers = fieldDetail.getTiers();
        
        log.debug("Field {} - Value: {}, Tiers: {}", fieldName, value, tiers);
        
        if (tiers != null && !tiers.isEmpty()) {
            // Priority 1: OT tier
            String otValue = tiers.get("OT");
            if (isValidValue(otValue)) {
                log.debug("Using {} from OT tier: {}", fieldName, otValue);
                return otValue;
            }
            
            // Priority 2: IN tier
            String inValue = tiers.get("IN");
            if (isValidValue(inValue)) {
                log.debug("Using {} from IN tier: {}", fieldName, inValue);
                return inValue;
            }
        }
        
        // Priority 3: Main value
        if (isValidValue(value)) {
            log.debug("Using {} from main value: {}", fieldName, value);
            return value;
        }
        
        log.debug("No valid value found for field {}", fieldName);
        return null;
    }

    // Helper method to validate value
    private boolean isValidValue(String value) {
        return value != null && !value.trim().isEmpty() && !value.equals("0");
    }

    // Method to get specific tier value
    public String getFieldValueFromTier(String fieldName, String tierKey) {
        return Optional.ofNullable(tieredData)
                .map(TieredData::getFields)
                .map(fields -> fields.get(fieldName))
                .map(FieldDetail::getTiers)
                .map(tiers -> tiers.get(tierKey))
                .orElse(null);
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class TieredData {
        
        @JsonProperty("fields")
        private Map<String, FieldDetail> fields;
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class FieldDetail {
        
        @JsonProperty("name")
        private String name;

        @JsonProperty("value")
        private String value;

        @JsonProperty("tiers")
        private Map<String, String> tiers;
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EndpointData {
        
        @JsonProperty("ACQ_NETWORK_IN")
        private EndpointDetail acqNetworkIn;

        @JsonProperty("ACQ_NETWORK_OUT")
        private EndpointDetail acqNetworkOut;

        @JsonProperty("ISS_NETWORK_IN")
        private EndpointDetail issNetworkIn;

        @JsonProperty("ISS_NETWORK_OUT")
        private EndpointDetail issNetworkOut;
    }

    @Data
    @NoArgsConstructor
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class EndpointDetail {
        
        @JsonProperty("name")
        private String name;

        @JsonProperty("MSG_DIRECTION")
        private String msgDirection;

        @JsonProperty("REQ_RESP")
        private String reqResp;

        @JsonProperty("NETWORK_TYPE")
        private String networkType;

        @JsonProperty("DE-000")
        private String de000;

        @JsonProperty("DE-003")
        private String de003;

        @JsonProperty("DE-004")
        private String de004;

        @JsonProperty("DE-007")
        private String de007;

        @JsonProperty("DE-011")
        private String de011;

        @JsonProperty("DE-012")
        private String de012;

        @JsonProperty("DE-013")
        private String de013;

        @JsonProperty("DE-015")
        private String de015;

        @JsonProperty("DE-018")
        private String de018;

        @JsonProperty("DE-022")
        private String de022;

        @JsonProperty("DE-025")
        private String de025;

        @JsonProperty("DE-032")
        private String de032;

        @JsonProperty("DE-037")
        private String de037;

        @JsonProperty("DE-038")
        private String de038;

        @JsonProperty("DE-039")
        private String de039;

        @JsonProperty("DE-041")
        private String de041;

        @JsonProperty("DE-042")
        private String de042;

        @JsonProperty("DE-043")
        private String de043;

        @JsonProperty("DE-049")
        private String de049;

        @JsonProperty("DE-120")
        private String de120;

        @JsonProperty("DE-124")
        private String de124;

        @JsonProperty("RESPONSECODE")
        private String responseCode;

        @JsonProperty("LANGUAGE")
        private String language;

        @JsonProperty("RECEIPTINFO")
        private String receiptInfo;

        @JsonProperty("AMOUNT")
        private String amount;

        @JsonProperty("AUTHIDRESPONSE")
        private String authIdResponse;

        @JsonProperty("RESPONSEMESSAGE")
        private String responseMessage;

        @JsonProperty("ACCOUNTNO")
        private String accountNo;

        @JsonProperty("ADDITIONALDATA126")
        private String additionalData126;

        @JsonProperty("CURRENCYCODE")
        private String currencyCode;

        @JsonProperty("CHANNELCODE")
        private String channelCode;

        @JsonProperty("ACQUIRERID")
        private String acquirerId;

        @JsonProperty("CAPTUREDATE")
        private String captureDate;

        @JsonProperty("COMPANYCODE")
        private String companyCode;

        @JsonProperty("LOCALTIME")
        private String localTime;

        @JsonProperty("TERMINALINFO")
        private String terminalInfo;

        @JsonProperty("BILLKEY1")
        private String billKey1;

        @JsonProperty("BILLKEY2")
        private String billKey2;

        @JsonProperty("BILLKEY3")
        private String billKey3;

        @JsonProperty("LOCALDATE")
        private String localDate;

        @JsonProperty("TERMINALID")
        private String terminalId;
    }

    // Additional helper methods for endpoint data
    public EndpointDetail getAcqNetworkIn() {
        return Optional.ofNullable(endpointData)
                .map(EndpointData::getAcqNetworkIn)
                .orElse(null);
    }

    public EndpointDetail getAcqNetworkOut() {
        return Optional.ofNullable(endpointData)
                .map(EndpointData::getAcqNetworkOut)
                .orElse(null);
    }

    public EndpointDetail getIssNetworkIn() {
        return Optional.ofNullable(endpointData)
                .map(EndpointData::getIssNetworkIn)
                .orElse(null);
    }

    public EndpointDetail getIssNetworkOut() {
        return Optional.ofNullable(endpointData)
                .map(EndpointData::getIssNetworkOut)
                .orElse(null);
    }
}