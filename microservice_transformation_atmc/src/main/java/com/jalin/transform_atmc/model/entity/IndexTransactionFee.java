package com.jalin.transform_atmc.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "INDEX_TRANSACTION_FEE")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class IndexTransactionFee {
    @Id
    @Column(name = "ID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "IDX_LAST_NUMBER")
    private Long idLastNumber;

    @Column(name = "TIER_LEVEL",length = 3)
    private Integer tierLevel;

    @Column(name = "START_DATE")
    private Date startDate;

    @Column(name = "END_DATE")
    private Date endDate;

    @Column(name = "BANK_CODE", length = 10)
    private String bankCode;

    @Column (name = "DATE")
    private Date date;

}
