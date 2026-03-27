package com.cbs.invoice.service.invoice.impl;

import com.cbs.invoice.dto.ClientReportDTO;
import com.cbs.invoice.dto.InvoiceDTO;
import com.cbs.invoice.exception.ErrorCode;
import com.cbs.invoice.exception.ResourceNotFoundException;
import com.cbs.invoice.mapper.InvoiceMapper;
import com.cbs.invoice.model.Client;
import com.cbs.invoice.model.Invoice;
import com.cbs.invoice.model.PaymentStatus;
import com.cbs.invoice.repository.ClientRepository;
import com.cbs.invoice.repository.InvoiceRepository;
import com.cbs.invoice.repository.PaymentStatusRepository;
import com.cbs.invoice.service.invoice.ClientReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/**
 * Implementation of ClientReportService.
 * Generates invoice reports (Relevé) for clients.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ClientReportServiceImpl implements ClientReportService {

    private final ClientRepository clientRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentStatusRepository paymentStatusRepository;
    private final InvoiceMapper invoiceMapper;

    private static final String DEFAULT_LOCALE = "en";

    @Override
    public ClientReportDTO generateReport(String clientId) {
        return generateReport(clientId, DEFAULT_LOCALE);
    }

    @Override
    public ClientReportDTO generateReport(String clientId, String locale) {
        log.debug("Generating report for client: {}", clientId);

        // Get client
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CUS_NOT_FOUND_BY_ID, clientId));

        // Get all invoices for this client
        List<Invoice> invoices = invoiceRepository.findByClientIdOrderByDateDesc(clientId);
        List<InvoiceDTO> invoiceDTOs = invoiceMapper.toDTOList(invoices, locale);

        // Calculate totals
        BigDecimal totalAmountTtc = BigDecimal.ZERO;
        BigDecimal totalDeposit = BigDecimal.ZERO;
        BigDecimal totalWithholdingTax = BigDecimal.ZERO;
        BigDecimal totalBalance = BigDecimal.ZERO;

        int unpaidCount = 0;
        int paidPartiallyCount = 0;
        int paidCount = 0;

        for (Invoice invoice : invoices) {
            totalAmountTtc = totalAmountTtc.add(invoice.getAmountTtc() != null ? invoice.getAmountTtc() : BigDecimal.ZERO);
            totalDeposit = totalDeposit.add(invoice.getDeposit() != null ? invoice.getDeposit() : BigDecimal.ZERO);
            totalWithholdingTax = totalWithholdingTax.add(invoice.getWithholdingTax() != null ? invoice.getWithholdingTax() : BigDecimal.ZERO);
            totalBalance = totalBalance.add(invoice.getOutstandingBalance());

            // Count statuses
            String statusCode = invoice.getPaymentStatus() != null ? invoice.getPaymentStatus().getCode() : null;
            if (PaymentStatus.CODE_UNPAID.equals(statusCode)) {
                unpaidCount++;
            } else if (PaymentStatus.CODE_PAID_PARTIALLY.equals(statusCode)) {
                paidPartiallyCount++;
            } else if (PaymentStatus.CODE_PAID.equals(statusCode)) {
                paidCount++;
            }
        }

        // Determine overall status
        String overallStatus = determineOverallStatus(unpaidCount, paidPartiallyCount, paidCount, invoices.size());
        String overallStatusName = getLocalizedStatusName(overallStatus, locale);

        return ClientReportDTO.builder()
                .clientId(client.getId())
                .clientCode(client.getCode())
                .clientLabel(client.getLabel())
                .clientTaxNumber(client.getTaxNumber())
                .invoices(invoiceDTOs)
                .totalAmountTtc(totalAmountTtc)
                .totalDeposit(totalDeposit)
                .totalWithholdingTax(totalWithholdingTax)
                .totalBalance(totalBalance)
                .overallStatus(overallStatus)
                .overallStatusName(overallStatusName)
                .build();
    }

    /**
     * Determines the overall payment status for a client based on their invoices.
     * 
     * Business rules:
     * - PAID: All invoices are PAID
     * - UNPAID: At least 1 invoice is UNPAID  
     * - PAID_PARTIALLY: No UNPAID invoices AND at least 1 is PAID_PARTIALLY
     */
    private String determineOverallStatus(int unpaidCount, int paidPartiallyCount, int paidCount, int totalInvoices) {
        if (totalInvoices == 0) {
            return PaymentStatus.CODE_PAID; // No invoices means nothing to pay
        }
        
        if (unpaidCount > 0) {
            return PaymentStatus.CODE_UNPAID;
        }
        
        if (paidPartiallyCount > 0) {
            return PaymentStatus.CODE_PAID_PARTIALLY;
        }
        
        return PaymentStatus.CODE_PAID;
    }

    /**
     * Gets the localized name for a payment status code.
     */
    private String getLocalizedStatusName(String statusCode, String locale) {
        return paymentStatusRepository.findByCode(statusCode)
                .map(status -> status.getName(locale))
                .orElse(statusCode);
    }
}
