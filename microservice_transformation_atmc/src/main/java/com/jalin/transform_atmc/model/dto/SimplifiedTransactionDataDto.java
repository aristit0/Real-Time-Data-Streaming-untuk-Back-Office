package com.jalin.transform_atmc.model.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

// Anotasi ini hanya akan menyertakan field yang tidak null dalam output JSON
@JsonInclude(JsonInclude.Include.NON_NULL)
@Data
public class SimplifiedTransactionDataDto {

    // Field-field DTO...
    private String NETWORK;
    private String creator;
    private Integer message_type;
    private String uuid;
    private Integer transaction_result;
    private String DT;
    private String MASK_PAN;
    private String ACQ_RRN;
    private Integer message_class;
    private Integer network_status;

    // Constructor dibuat public secara eksplisit untuk bisa diakses dari package lain
    public SimplifiedTransactionDataDto(String network, String creator, Integer message_type, String uuid,
                                        Integer transaction_result, String dt, String maskPan, String acqRrn,
                                        Integer message_class, Integer network_status) {
        this.NETWORK = network;
        this.creator = creator;
        this.message_type = message_type;
        this.uuid = uuid;
        this.transaction_result = transaction_result;
        this.DT = dt;
        this.MASK_PAN = maskPan;
        this.ACQ_RRN = acqRrn;
        this.message_class = message_class;
        this.network_status = network_status;
    }
}

