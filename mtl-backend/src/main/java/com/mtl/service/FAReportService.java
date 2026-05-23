package com.mtl.service;

import java.util.List;

import com.mtl.dto.FAReportRequestDTO;
import com.mtl.dto.FAReportResponseDTO;
import com.mtl.entity.MTL_FAFinancial;
import com.mtl.entity.MTL_FAHeader;
import com.mtl.entity.MTL_FARecord;

public interface FAReportService {

    FAReportResponseDTO saveDraft(FAReportRequestDTO request);

    FAReportResponseDTO finalize(FAReportRequestDTO request);

    MTL_FAHeader getFAHeaderById(Long id);

    List<MTL_FAHeader> getAllFAHeaders();

    List<MTL_FAHeader> getDraftFAHeaders();

    List<MTL_FAHeader> getFinalFAHeaders();

    List<MTL_FARecord> getFARsByFAHeaderId(Long faHeaderId);

    MTL_FAFinancial getFinancialByFAHeaderId(Long faHeaderId);

    List<MTL_FAFinancial> getAllFinancials();
}
