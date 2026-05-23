package com.mtl.dto;

import java.util.List;

import com.mtl.entity.MTL_FAFinancial;
import com.mtl.entity.MTL_FAHeader;
import com.mtl.entity.MTL_FARecord;

import lombok.Data;

@Data
public class WageReportRequest {

    private MTL_FAHeader header;

    private MTL_FAFinancial financial;

    private List<MTL_FARecord> records;

    private List<FundDto> funds;

    private List<JobClassMappingDto> jobClassMappings;
}
