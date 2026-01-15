package com.jalin.transform_atmc.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "transaction_data")
@Data
@AllArgsConstructor
@NoArgsConstructor
@DynamicUpdate
public class TransactionData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "system_id")
    private Long systemId;

    @Column(name = "reference_system_id")
    private Long referenceSystemId;

    @Column(name = "original_system_id")
    private Long originalSystemId;

    @Column(name = "processed_datetime", nullable = false)
    private Date processedDatetime;

    @Column(name = "network", length = 50)
    private String network;

    @Column(name = "message_class", nullable = false)
    private Integer messageClass;

    @Column(name = "message_type")
    private Integer messageType;

    @Column(name = "network_status")
    private Integer networkStatus;

    @Column(name = "transaction_datetime", nullable = false)
    private Date transactionDatetime;

    @Column(name = "transaction_result")
    private Integer transactionResult;

    @Column(name = "acquirer_participant_id")
    private Integer acquirerParticipantId;

    @Column(name = "acquirer_settlement_date")
    private Date acquirerSettlementDate;

    @Column(name = "issuer_participant_id")
    private Integer issuerParticipantId;

    @Column(name = "issuer_settlement_date")
    private Date issuerSettlementDate;

    @Column(name = "device_id", length = 20)
    private String deviceId;

    @Column(name = "ica", length = 11)
    private String ica;

    @Column(name = "transaction_amount")
    private Long transactionAmount;

    @Column(name = "transaction_currency")
    private Integer transactionCurrency;

    @Column(name = "acquirer_stan", length = 15)
    private String acquirerStan;

    @Column(name = "issuer_stan", length = 15)
    private String issuerStan;

    @Column(name = "acquirer_rrn", length = 15)
    private String acquirerRrn;

    @Column(name = "issuer_rrn", length = 15)
    private String issuerRrn;

    @Column(name = "pan", length = 256)
    private String pan;

    @Column(name = "uuid", length = 45)
    private String uuid;

    @Column(name = "creator", length = 20)
    private String creator;

    @Lob
    @Column(name = "transaction_data")
    private String transactionData;

    @Column(name = "flag")
    private Integer flag;

    @Column(name = "flag_ref")
    private Long flagRef;

    @Column(name = "bo_create_dt", nullable = false)
    private Date boCreateDt;

    @Column(name = "flag_enc")
    private Integer flagEnc;
}
