package com.jalin.transform_atmc.model.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class AtmcTransactionDto {

    @JsonProperty("system_id")
    private Long systemId;

    @JsonProperty("processed_datetime")
    private Long processedDatetime;

    @JsonProperty("network")
    private String network;

    @JsonProperty("transaction_datetime")
    private Long transactionDatetime;

    @JsonProperty("transaction_result")
    private Integer transactionResult;

    @JsonProperty("acquirer_participant_id")
    private Integer acquirerParticipantId;

    @JsonProperty("issuer_participant_id")
    private Integer issuerParticipantId;

    @JsonProperty("device_id")
    private String deviceId;

    @JsonProperty("transaction_amount")
    private Long transactionAmount;

    @JsonProperty("transaction_currency")
    private Integer transactionCurrency;

    @JsonProperty("acquirer_rrn")
    private String acquirerRrn;

    @JsonProperty("issuer_stan")
    private IssuerStan issuerStan;

    @JsonProperty("pan")
    private Pan pan;

    @JsonProperty("uuid")
    private String uuid;

    @JsonProperty("transaction_data")
    private String transactionData;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Pan {
        @JsonProperty("string")
        private String value;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class IssuerStan {
        @JsonProperty("string")
        private String value;
    }
}

