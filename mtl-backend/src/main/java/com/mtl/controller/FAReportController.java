package com.mtl.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mtl.dto.FAReportRequestDTO;
import com.mtl.dto.FAReportResponseDTO;
import com.mtl.entity.MTL_FAFinancial;
import com.mtl.entity.MTL_FAHeader;
import com.mtl.entity.MTL_FARecord;
import com.mtl.service.FAReportService;

@RestController
@RequestMapping("/api/v1/fa-report")
@CrossOrigin(origins = "*")
public class FAReportController {

    @Autowired
    private FAReportService faReportService;
    
    @PostMapping("/finalizeReport")
    public ResponseEntity<FAReportResponseDTO> saveFAReport(
            @RequestBody FAReportRequestDTO request) {

        FAReportResponseDTO response;

        // =========================================
        // FINALIZE
        // =========================================

        if ("FINAL".equalsIgnoreCase(request.getStatus())) {

            response = faReportService.finalize(request);

            return new ResponseEntity<>(
                    response,
                    HttpStatus.CREATED
            );
        }

        // =========================================
        // DRAFT
        // =========================================

        response = faReportService.saveDraft(request);

        return new ResponseEntity<>(
                response,
                HttpStatus.OK
        );
    }
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    

    // ============================================================
    // POST - SAVE DRAFT
    // Called from any screen when user clicks "Save Draft" button.
    // Accepts partial data — MTL_FAHeader always required,
    // farList and faFinancial are optional.
    // Each element in farList = one row in the grid = one MTL_FARecord in DB.
    // URL: POST http://localhost:8099/api/fa-report/save-draft
    // ============================================================
//    @PostMapping("/save-draft")
//    public ResponseEntity<FAReportResponseDTO> saveDraft(
//            @RequestBody FAReportRequestDTO request) {
//        FAReportResponseDTO response = faReportService.saveDraft(request);
//        return new ResponseEntity<>(response, HttpStatus.OK);
//    }
//
//    // ============================================================
//    // POST - FINALIZE
//    // Called when user clicks "Finalize" button on screen 3.
//    // All three parts (MTL_FAHeader + farList + faFinancial) required.
//    // Single transaction — all saved together or nothing.
//    // URL: POST http://localhost:8099/api/fa-report/finalize
//    // ============================================================
//    @PostMapping("/finalize")
//    public ResponseEntity<FAReportResponseDTO> finalize(
//            @RequestBody FAReportRequestDTO request) {
//        FAReportResponseDTO response = faReportService.finalize(request);
//        return new ResponseEntity<>(response, HttpStatus.CREATED);
//    }
    
  

    // ============================================================
    // GET - All MTL_FAHeaders
    // URL: GET http://localhost:8099/api/fa-report/faheaders
    // ============================================================
    @GetMapping("/faheaders")
    public ResponseEntity<List<MTL_FAHeader>> getAllFAHeaders() {
        return new ResponseEntity<>(faReportService.getAllFAHeaders(), HttpStatus.OK);
    }

    // ============================================================
    // GET - MTL_FAHeader by ID
    // URL: GET http://localhost:8099/api/fa-report/faheaders/{id}
    // ============================================================
    @GetMapping("/faheaders/{id}")
    public ResponseEntity<MTL_FAHeader> getFAHeaderById(@PathVariable Long id) {
        return new ResponseEntity<>(faReportService.getFAHeaderById(id), HttpStatus.OK);
    }

    // ============================================================
    // GET - All Draft MTL_FAHeaders
    // URL: GET http://localhost:8099/api/fa-report/faheaders/drafts
    // ============================================================
    @GetMapping("/faheaders/drafts")
    public ResponseEntity<List<MTL_FAHeader>> getDraftFAHeaders() {
        return new ResponseEntity<>(faReportService.getDraftFAHeaders(), HttpStatus.OK);
    }

    // ============================================================
    // GET - All Finalized MTL_FAHeaders
    // URL: GET http://localhost:8099/api/fa-report/faheaders/finals
    // ============================================================
    @GetMapping("/faheaders/finals")
    public ResponseEntity<List<MTL_FAHeader>> getFinalFAHeaders() {
        return new ResponseEntity<>(faReportService.getFinalFAHeaders(), HttpStatus.OK);
    }

    // ============================================================
    // GET - All MTL_FARecords (grid rows) for a MTL_FAHeader
    // URL: GET http://localhost:8099/api/fa-report/faheaders/{faHeaderId}/far-records
    // ============================================================
    @GetMapping("/faheaders/{faHeaderId}/far-records")
    public ResponseEntity<List<MTL_FARecord>> getFARsByFAHeaderId(
            @PathVariable Long faHeaderId) {
        return new ResponseEntity<>(
                faReportService.getFARsByFAHeaderId(faHeaderId), HttpStatus.OK);
    }

    // ============================================================
    // GET - MTL_FAFinancial for a MTL_FAHeader
    // URL: GET http://localhost:8099/api/fa-report/faheaders/{faHeaderId}/financial
    // ============================================================
    @GetMapping("/faheaders/{faHeaderId}/financial")
    public ResponseEntity<MTL_FAFinancial> getFinancialByFAHeaderId(
            @PathVariable Long faHeaderId) {
        return new ResponseEntity<>(
                faReportService.getFinancialByFAHeaderId(faHeaderId), HttpStatus.OK);
    }

    // ============================================================
    // GET - All MTL_FAFinancials
    // URL: GET http://localhost:8099/api/fa-report/financials
    // ============================================================
    @GetMapping("/financials")
    public ResponseEntity<List<MTL_FAFinancial>> getAllFinancials() {
        return new ResponseEntity<>(faReportService.getAllFinancials(), HttpStatus.OK);
    }
}
