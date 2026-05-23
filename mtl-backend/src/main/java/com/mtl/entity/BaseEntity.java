package com.mtl.entity;


import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@MappedSuperclass
public class BaseEntity {

    @Column(name = "MTL_CreatedOn")
    private LocalDateTime createdOn;

    @Column(name = "MTL_UpdatedOn")
    private LocalDateTime updatedOn;

    @Column(name = "MTL_DeletedOn")
    private LocalDateTime deletedOn;

    @Column(name = "MTL_CreatedDate")
    private LocalDate createdDate;

    @Column(name = "MTL_UpdatedDate")
    private LocalDate updatedDate;

    @Column(name = "MTL_DeletedDate")
    private LocalDate deletedDate;
}