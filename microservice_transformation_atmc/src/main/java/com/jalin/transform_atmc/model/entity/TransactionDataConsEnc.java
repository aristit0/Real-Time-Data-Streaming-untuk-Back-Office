package com.jalin.transform_atmc.model.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.DynamicUpdate;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "TRX_DATA_CONS_ENC")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@DynamicUpdate
public class TransactionDataConsEnc {

    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name = "TRX_STS")
    private Integer trxSts;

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
    private Integer channelTypeId;

    @Column(name = "DESTINATION")
    private String destination;

    @Column(name = "DESTINATION_ACCOUNT")
    private String destinationAccount;

    @Column(name = "TRANSFER_INDICATOR")
    private Integer transferIndicator;

    @Column(name = "BIT102")
    private String bit102;

    @Lob
    @Column(name = "TRANSACTION_DATA")
    private String transactionData;

    @Column(name = "MC")
    private String mc;

    @Column(name = "MT")
    private String mt;

    @Column(name = "DE100")
    private String de100;

    @Column(name = "DE32")
    private String de32;

    @Column(name = "REVERSAL")
    private Integer reversal;

    @Column(name = "RC_REVERSAL")
    private String rcReversal;

    @Column(name = "TRX_CATEGORY")
    private String trxCategory;

    @Column(name = "FAILURE_TYPE")
    private String failureType;

    @Column(name = "INDEX_INVOICE")
    private Long indexInvoice;

    @Column(name = "BANK_INVOICE")
    private String bankInvoice;

    @Column(name = "RC_INVOICE")
    private String rcInvoice;
}
