package com.mtl.service;

import com.mtl.dto.RERequestDto;
import com.mtl.dto.REResponseDto;

public interface CalculationService {
	REResponseDto getCalculatedDetails(RERequestDto requestDto);
}
