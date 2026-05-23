package com.mtl.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "mtl_reporting_frequency")
public class MTL_ReportingFrequency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "reporting_frequency_id")
    private Long id;

    @Column(name = "frequency_code")
    private String frequencyCode;

    @Column(name = "frequency_name")
    private String frequencyName;

    @Column(name = "description")
    private String description;

}
