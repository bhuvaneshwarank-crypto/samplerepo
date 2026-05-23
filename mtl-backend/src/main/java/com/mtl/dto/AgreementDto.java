package com.mtl.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class AgreementDto {

        private Long agreementId;
        private Long tenantId;
        private String agreementName;
        private String agreementCode;
        private String agreementHolder;
        private LocalDateTime effectiveStartDate;
        private LocalDateTime effectiveEndDate;
        private WorkPeriodDto workPeriod;
        private List<JobClassDto> jobClasses;
        private List<FundDto> funds;
}
