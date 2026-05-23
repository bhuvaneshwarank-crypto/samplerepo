package com.mtl.service;

import com.mtl.dto.AgreementDetailsResponse;

public interface AgreementService {

	AgreementDetailsResponse getAgreementDetails(Long employerId, Long customerId);

}
