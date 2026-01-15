package com.jalin.transform_atmc.model.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "TRX_DATA_CONS")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransactionDataCons {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "TRX_STS")
    private String trxSts;

    @Column(name = "TRX_DATE")
    private String trxDate;

    @Column(name = "TRX_TIME")
    private String trxTime;

    @Column(name = "TERMINAL_CODE")
    private String terminalCode;

    @Column(name = "CARD_NUMBER")
    private String cardNumber;

    @Column(name = "MTI")
    private String mti;

    @Column(name = "PROC_CODE")
    private String procCode;

    @Column(name = "AMOUNT")
    private String amount;

    @Column(name = "RESP_CODE")
    private String respCode;

    @Column(name = "ACQUIRER")
    private String acquirer;

    @Column(name = "ISSUER")
    private String issuer;

    @Column(name = "REF_NUMBER")
    private String refNumber;

    @Column(name = "BIT11")
    private String bit11;

    @Column(name = "BIT32")
    private String bit32;

    @Column(name = "BIT38")
    private String bit38;

    @Column(name = "BIT43")
    private String bit43;

    @Column(name = "BIT49")
    private String bit49;

    @Column(name = "RCV_DATE")
    private String rcvDate;

    @Column(name = "RCV_TIME")
    private String rcvTime;

    @Column(name = "BUSINESS_DATE")
    private Date businessDate;

    @Column(name = "CHANNEL_TYPE_ID")
    private String channelTypeId;

    @Column(name = "DESTINATION")
    private String destination;

    @Column(name = "DESTINATION_ACCOUNT")
    private String destinationAccount;

    @Column(name = "DESTINATION_OWNER")
    private String destinationOwner;

    @Column(name = "TRANSFER_INDICATOR")
    private String transferIndicator;

    @Column(name = "ADDITIONAL_RESP_CODE")
    private String additionalRespCode;

    @Column(name = "POINT_OF_SERVICE")
    private String pointOfService;

    @Column(name = "BIT55")
    private String bit55;

    @Column(name = "BILLER")
    private String biller;

    @Column(name = "BIT102")
    private String bit102;

    @Column(name = "TRANSACTION_DATA")
    private String transactionData;

    @Column(name = "MT_ORDER_ID")
    private String mtOrderId;

    @Column(name = "DE48")
    private String de48;

    @Column(name = "DE28")
    private String de28;

    @Column(name = "MC")
    private String mc;

    @Column(name = "MT")
    private String mt;

    @Column(name = "DE127")
    private String de127;

    @Column(name = "DE100")
    private String de100;

    @Column(name = "DE32")
    private String de32;

    @Column(name = "REVERSAL")
    private String reversal;

    @Column(name = "RC_REVERSAL")
    private String rcReversal;

    @Column(name = "UUID")
    private String uuid;

    @Column(name = "TRX_CATEGORY")
    private String trxCategory;

    @Column(name = "TRX_REASON_CODE")
    private String trxReasonCode;

    @Column(name = "REVERSAL_REASON")
    private String reversalReason;
}
