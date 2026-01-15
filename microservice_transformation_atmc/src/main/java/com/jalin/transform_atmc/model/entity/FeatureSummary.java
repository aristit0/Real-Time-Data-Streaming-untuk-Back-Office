package com.jalin.transform_atmc.model.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "FEATURE_SUMMARY")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class FeatureSummary {

    @Id
    @Column(name = "ID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "BANK_CODE", length = 10)
    private String bankCode;

    @Column(name = "NORMAL_FAILURE")
    private Long normalFailure;

    @Column(name = "SYSTEM_FAILURE")
    private Long systemFailure;

    @Column(name = "CUSTOMER_FAILURE")
    private Long customerFailure;

    @Column(name =  "BANK_FAILURE")
    private Long bankFailure;

    @Column(name = "UNREGISTER_FAILURE")
    private Long unregisterFailure;

    @Column(name = "DATE")
    private Date date;

    @Column(name = "START_DATE")
    private Date startDate;

    @Column(name = "END_DATE")
    private Date endDate;
}
