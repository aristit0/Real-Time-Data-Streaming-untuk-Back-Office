package com.jalin.transform_atmc.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "MD_TRX_CATEGORY")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MdTrxCategory {
    @Id
    @Column(name = "ID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "VALUE", length = 10)
    private String value;

    @Column(name = "REPAY_TYPE", length = 5)
    private Integer repayType;

    @Column(name = "MS_ECP_TYPE", length = 5)
    private Integer msEcpType;

    @Column(name = "DESCRIPTION")
    private String description;

    @Column(name = "RULE")
    private String rule;

}
