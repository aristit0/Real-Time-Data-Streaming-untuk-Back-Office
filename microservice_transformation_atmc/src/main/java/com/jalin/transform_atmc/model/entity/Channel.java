package com.jalin.transform_atmc.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;

@Entity
@Table(name = "CHANNEL_TYPE")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Channel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false, updatable = false)
    private Integer id;

    @Column(name = "CHANNEL_CODE", length = 255, nullable = false)
    private String channelCode;

    @Column(name = "CHANNEL_ALIAS", length = 255)
    private String channelAlias;

    @Column(name = "DESCRIPTION", length = 255)
    private String description;

    @Column(name = "CATEGORY", length = 255)
    private String category;
}
