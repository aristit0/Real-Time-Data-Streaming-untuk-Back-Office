package com.jalin.transform_atmc.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;


@Entity
@Table(name = "terminal_issuer")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Terminal {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @Column(name = "TID", nullable = false, length = 255)
    private String tid;

    @Column(name = "STAKEHOLDER_ID", nullable = false)
    private Integer stakeholderId;

    @Column(name = "STAKEHOLDER_ALIAS", length = 10)
    private String stakeholderAlias = "";

    @Column(name = "TYPE", length = 2)
    private String type = "I";

//    @Column(name = "atm_id", length = 100)
//    private String atmId;
}
