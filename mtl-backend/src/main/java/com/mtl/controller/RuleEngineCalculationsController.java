package com.mtl.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mtl.dto.RERequestDto;
import com.mtl.service.CalculationService;


@RestController
@RequestMapping("/api/v1/calculate")
@CrossOrigin(origins = "*")
public class RuleEngineCalculationsController {

    @Autowired
    private CalculationService service;

    @PostMapping("/get")
    public ResponseEntity<?> getCalculatedDetails(@RequestBody RERequestDto requestDto){

        return ResponseEntity.ok(service.getCalculatedDetails(requestDto));
    }
}