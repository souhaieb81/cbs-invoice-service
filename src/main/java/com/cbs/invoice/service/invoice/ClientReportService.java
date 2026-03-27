package com.cbs.invoice.service.invoice;

import com.cbs.invoice.dto.ClientReportDTO;

/**
 * Service interface for generating client invoice reports (Relevé).
 */
public interface ClientReportService {

    /**
     * Generates a complete invoice report for a client.
     * Includes all invoices, totals, and overall payment status.
     * 
     * @param clientId the client ID
     * @return the complete client report
     */
    ClientReportDTO generateReport(String clientId);

    /**
     * Generates a complete invoice report for a client with specified locale.
     * 
     * @param clientId the client ID
     * @param locale the locale for localized names ("en" or "fr")
     * @return the complete client report
     */
    ClientReportDTO generateReport(String clientId, String locale);
}
