package com.jalin.transform_atmc.model.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import javax.persistence.Table;
import java.util.Date;

@Entity
@Table(name = "MD_CUT_OFF")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MdCutOff {
    @Id
    @Column(name = "ID")
    private Long id;

    @Column(name ="BANK")
    private String bank;

    @Column(name = "CUTOFF_DATE")
    private Integer cutOffDate;

    @Column(name = "EFFECTIVE_DATE")
    private Date effectiveDate;
}
