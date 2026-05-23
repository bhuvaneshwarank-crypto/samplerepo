package com.mtl.service;

import com.mtl.dto.InvoiceDto;
import java.io.IOException;

public interface ExcelReportService {
    byte[] exportPaymentCouponExcel(InvoiceDto invoiceDto) throws IOException;
    byte[] exportMemberContributionExcel(InvoiceDto invoiceDto) throws IOException;
}
