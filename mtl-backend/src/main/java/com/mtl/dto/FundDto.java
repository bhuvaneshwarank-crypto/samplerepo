package com.mtl.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class FundDto {

    private Long fundId;
    private String fundType;
    private String fundCode;
    private String fundName;
    private Double fundRate;
    private boolean annuity;
}
