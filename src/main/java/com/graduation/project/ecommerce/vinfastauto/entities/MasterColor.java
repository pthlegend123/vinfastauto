package com.graduation.project.ecommerce.vinfastauto.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "master_colors")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MasterColor {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "color_code", unique = true, nullable = false, length = 20)
    private String colorCode;

    @Column(name = "color_name", nullable = false, length = 150)
    private String colorName;

    @Column(name = "color_hex", nullable = false, length = 10)
    private String colorHex;

    @Column(name = "color_hex_2", length = 10)
    private String colorHex2;
}
