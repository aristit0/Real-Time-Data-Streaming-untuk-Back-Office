package com.jalin.transform_atmc.model.dto;

import lombok.Data;

@Data
public class TransactionRecordDto {
    private Long systemId;
    private Long referenceSystemId;
    private Long originalSystemId;
    private Long processedDatetime;
    private String network;
    private Integer messageClass;
    private Integer messageType;
    private Integer networkStatus;
    private Long transactionDatetime;
    private Integer transactionResult;
    private Integer acquirerParticipantId;
    private Integer acquirerSettlementDate;
    private Integer issuerParticipantId;
    private Integer issuerSettlementDate;
    private String deviceId;
    private String ica;
    private Long transactionAmount;
    private Integer transactionCurrency;
    private String acquirerStan;
    private String issuerStan;
    private String acquirerRrn;
    private String issuerRrn;
    private String pan;
    private String uuid;
    private String creator;
    private String transactionData;
    private Integer flag;
    private Long flagRef;
    private Long boCreateDt;
    private Integer flagEnc;
}