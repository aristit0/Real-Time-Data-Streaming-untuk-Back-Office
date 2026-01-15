package com.jalin.transform_atmc.model.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;


@Entity
@Table(name = "conversion")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Conversion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Long id;

    @Column(name = "type_id", nullable = false)
    private Integer typeId;

    @Column(name = "plugin_id", nullable = false)
    private Integer pluginId;

    @Column(name = "container_plugin_id", nullable = false)
    private Integer containerPluginId;

    @Column(name = "mapfrom", length = 45, nullable = false)
    private String mapFrom;

    @Column(name = "mapto", length = 45, nullable = false)
    private String mapTo;
}
