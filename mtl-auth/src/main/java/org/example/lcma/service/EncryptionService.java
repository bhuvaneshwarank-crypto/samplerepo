package org.example.lcma.service;

import org.example.lcma.model.AesGcmUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class EncryptionService {

	@Value("${aes.key}")
	private String key;

	public String encrypt(String value) throws Exception {
		return AesGcmUtil.encrypt(value, key);
	}

	public String decrypt(String value) throws Exception {
		return AesGcmUtil.decrypt(value, key);
	}
}
