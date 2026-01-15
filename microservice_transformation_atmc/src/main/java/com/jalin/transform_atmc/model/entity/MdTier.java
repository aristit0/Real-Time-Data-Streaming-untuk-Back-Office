package com.jalin.transform_atmc.model.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "MD_TIER")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MdTier {
    @Id
    @Column(name = "ID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "BANK")
    private String bank;

    @Column(name = "TIER_LEVEL")
    private Integer tierLevel;

    @Column(name = "MIN")
    private Long min;

    @Column(name = "MAX")
    private Long max;

    @Column(name = "EFFECTIVE_DATE")
    private Date effectiveDate;

}
