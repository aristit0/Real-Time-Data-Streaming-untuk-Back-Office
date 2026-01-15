package com.jalin.transform_atmc.model.entity;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.util.Date;

@Entity
@Table(name = "MD_FEATURE")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class MdFeature {
    @Id
    @Column(name = "ID")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "NAME", length = 100)
    private String name;
    @Column(name = "BANK", length = 20)
    private String bank;
    @Column(name = "RULE")
    private String rule;
    @Column(name = "EFFECTIVE_DATE")
    private Date effectiveDate;

}
