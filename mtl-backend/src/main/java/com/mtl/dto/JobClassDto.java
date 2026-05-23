package com.mtl.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class JobClassDto {

    private Long jobClassId;
    private String jobClassName;
    private String jobClassCode;
    private Double hourlyRate;

}
