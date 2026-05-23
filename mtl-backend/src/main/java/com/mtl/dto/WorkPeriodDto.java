package com.mtl.dto;

import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class WorkPeriodDto {

        private LocalDate previousStartDate;
        private LocalDate previousEndDate;
        private LocalDate currentStartDate;
        private LocalDate currentEndDate;
        private Long reportingFrequencyId;
        private String frequencyCode;
        private String frequencyName;
        private boolean isPreviousWorkPeriodSubmitted;

}
