package com.jalin.transform_atmc.model.entity;

import lombok.Data; // <-- PASTIKAN IMPORT INI ADA
import javax.persistence.*;

@Data // <-- FIX: TAMBAHKAN ANOTASI INI untuk generate getter, setter, dll.
@Entity
@Table(name = "STAKEHOLDER")
public class Stakeholder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "STAKEHOLDER_CODE", length = 11, nullable = false)
    private String stakeholderCode;

    @Column(name = "STAKEHOLDER_ALIAS", length = 8, nullable = false)
    private String stakeholderAlias;

    @Column(name = "STAKEHOLDER_NAME", length = 50, nullable = false)
    private String stakeholderName;

    @Column(name = "PREFIX", length = 3)
    private String prefix;

    @Column(name = "STAKEHOLDER_GROUP_ID")
    private Integer stakeholderGroupId;

    @Column(name = "CALENDAR_TYPE_ID")
    private Integer calendarTypeId;

    @Column(name = "REN_ID", length = 11)
    private String renId;
}

