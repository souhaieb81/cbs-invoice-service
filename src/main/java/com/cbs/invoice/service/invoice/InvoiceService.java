package com.cbs.invoice.service.invoice;

import com.cbs.invoice.dto.InvoiceCreateDTO;
import com.cbs.invoice.dto.InvoiceDTO;
import com.cbs.invoice.dto.InvoiceUpdateDTO;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for managing Invoice operations.
 */
public interface InvoiceService {

    /**
     * Retrieves all invoices.
     * 
     * @return list of all invoices
     */
    List<InvoiceDTO> findAll();

    /**
     * Retrieves all invoices with specified locale.
     * 
     * @param locale the locale for localized names
     * @return list of all invoices
     */
    List<InvoiceDTO> findAll(String locale);

    /**
     * Retrieves an invoice by ID.
     * 
     * @param id the invoice ID
     * @return the invoice DTO
     */
    InvoiceDTO findById(String id);

    /**
     * Retrieves an invoice by ID with specified locale.
     * 
     * @param id the invoice ID
     * @param locale the locale for localized names
     * @return the invoice DTO
     */
    InvoiceDTO findById(String id, String locale);

    /**
     * Retrieves an invoice by number.
     * 
     * @param number the invoice number (e.g., "2026-001")
     * @return the invoice DTO
     */
    InvoiceDTO findByNumber(String number);

    /**
     * Retrieves an invoice by number with specified locale.
     * 
     * @param number the invoice number (e.g., "2026-001")
     * @param locale the locale for localized names
     * @return the invoice DTO
     */
    InvoiceDTO findByNumber(String number, String locale);

    /**
     * Retrieves all invoices for a client.
     * 
     * @param clientId the client ID
     * @return list of invoices for the client
     */
    List<InvoiceDTO> findByClientId(String clientId);

    /**
     * Retrieves all invoices for a client with specified locale.
     * 
     * @param clientId the client ID
     * @param locale the locale for localized names
     * @return list of invoices for the client
     */
    List<InvoiceDTO> findByClientId(String clientId, String locale);

    /**
     * Retrieves invoices for a client within a date range.
     * 
     * @param clientId the client ID
     * @param startDate the start date
     * @param endDate the end date
     * @return list of invoices in the date range
     */
    List<InvoiceDTO> findByClientIdAndDateRange(String clientId, LocalDate startDate, LocalDate endDate);

    /**
     * Retrieves invoices for a client within a date range with specified locale.
     * 
     * @param clientId the client ID
     * @param startDate the start date
     * @param endDate the end date
     * @param locale the locale for localized names
     * @return list of invoices in the date range
     */
    List<InvoiceDTO> findByClientIdAndDateRange(String clientId, LocalDate startDate, LocalDate endDate, String locale);

    /**
     * Retrieves unpaid invoices for a client.
     * 
     * @param clientId the client ID
     * @return list of unpaid invoices
     */
    List<InvoiceDTO> findUnpaidByClientId(String clientId);

    /**
     * Retrieves unpaid invoices for a client with specified locale.
     * 
     * @param clientId the client ID
     * @param locale the locale for localized names
     * @return list of unpaid invoices
     */
    List<InvoiceDTO> findUnpaidByClientId(String clientId, String locale);

    /**
     * Calculates total outstanding balance for a client.
     * 
     * @param clientId the client ID
     * @return the total outstanding balance
     */
    BigDecimal calculateTotalOutstanding(String clientId);

    /**
     * Searches invoices by number.
     * 
     * @param searchTerm the term to search for
     * @return list of matching invoices
     */
    List<InvoiceDTO> search(String searchTerm);

    /**
     * Searches invoices by number with specified locale.
     * 
     * @param searchTerm the term to search for
     * @param locale the locale for localized names
     * @return list of matching invoices
     */
    List<InvoiceDTO> search(String searchTerm, String locale);

    /**
     * Creates a new invoice.
     * 
     * @param dto the invoice data
     * @return the created invoice DTO
     */
    InvoiceDTO create(InvoiceCreateDTO dto);

    /**
     * Creates a new invoice with specified locale.
     * 
     * @param dto the invoice data
     * @param locale the locale for localized names
     * @return the created invoice DTO
     */
    InvoiceDTO create(InvoiceCreateDTO dto, String locale);

    /**
     * Updates an existing invoice.
     * 
     * @param id the invoice ID
     * @param dto the updated data
     * @return the updated invoice DTO
     */
    InvoiceDTO update(String id, InvoiceUpdateDTO dto);

    /**
     * Updates an existing invoice with specified locale.
     * 
     * @param id the invoice ID
     * @param dto the updated data
     * @param locale the locale for localized names
     * @return the updated invoice DTO
     */
    InvoiceDTO update(String id, InvoiceUpdateDTO dto, String locale);

    /**
     * Deletes an invoice by ID.
     * 
     * @param id the invoice ID
     */
    void delete(String id);

    /**
     * Counts invoices for a client.
     * 
     * @param clientId the client ID
     * @return the number of invoices
     */
    long countByClientId(String clientId);

    /**
     * Retrieves all invoices by payment status code.
     * 
     * @param statusCode the payment status code
     * @return list of invoices with the given status
     */
    List<InvoiceDTO> findByPaymentStatusCode(String statusCode);

    /**
     * Retrieves all invoices by payment status code with specified locale.
     * 
     * @param statusCode the payment status code
     * @param locale the locale for localized names
     * @return list of invoices with the given status
     */
    List<InvoiceDTO> findByPaymentStatusCode(String statusCode, String locale);

    /**
     * Retrieves all unpaid invoices.
     * 
     * @return list of unpaid invoices
     */
    List<InvoiceDTO> findUnpaidInvoices();

    /**
     * Retrieves all unpaid invoices with specified locale.
     * 
     * @param locale the locale for localized names
     * @return list of unpaid invoices
     */
    List<InvoiceDTO> findUnpaidInvoices(String locale);

    /**
     * Marks an invoice as paid.
     * 
     * @param id the invoice ID
     * @param paymentMethodId the payment method ID (optional)
     * @return the updated invoice DTO
     */
    InvoiceDTO markAsPaid(String id, String paymentMethodId);

    /**
     * Marks an invoice as paid with specified locale.
     * 
     * @param id the invoice ID
     * @param paymentMethodId the payment method ID (optional)
     * @param locale the locale for localized names
     * @return the updated invoice DTO
     */
    InvoiceDTO markAsPaid(String id, String paymentMethodId, String locale);

    /**
     * Marks an invoice as unpaid.
     * 
     * @param id the invoice ID
     * @return the updated invoice DTO
     */
    InvoiceDTO markAsUnpaid(String id);

    /**
     * Marks an invoice as unpaid with specified locale.
     * 
     * @param id the invoice ID
     * @param locale the locale for localized names
     * @return the updated invoice DTO
     */
    InvoiceDTO markAsUnpaid(String id, String locale);
}
