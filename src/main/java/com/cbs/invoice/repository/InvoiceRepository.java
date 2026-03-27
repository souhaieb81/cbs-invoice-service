package com.cbs.invoice.repository;

import com.cbs.invoice.model.Invoice;
import com.cbs.invoice.model.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository for Invoice entity operations.
 */
@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, String> {

    /**
     * Find an invoice by its unique formatted number (e.g., "2026-001").
     * 
     * @param number the invoice number
     * @return an Optional containing the invoice if found
     */
    Optional<Invoice> findByNumber(String number);

    /**
     * Check if an invoice exists with the given number.
     * 
     * @param number the invoice number
     * @return true if invoice exists
     */
    boolean existsByNumber(String number);

    /**
     * Find the maximum invoice number for a given year.
     * Numbers are formatted as YYYY-NNN; this finds the max sequential part.
     * 
     * @param prefix the year prefix to search (e.g., "2026-")
     * @return an Optional containing the max number string for that year
     */
    @Query("SELECT MAX(i.number) FROM Invoice i WHERE i.number LIKE CONCAT(:prefix, '%')")
    Optional<String> findMaxNumberByYearPrefix(@Param("prefix") String prefix);

    /**
       * Find all invoices for a specific client.
     * 
       * @param clientId the client ID
       * @return list of invoices for the client
     */
    List<Invoice> findByClientId(String clientId);

    /**
       * Find all invoices for a specific client ordered by date descending.
     * 
       * @param clientId the client ID
     * @return list of invoices sorted by date (newest first)
     */
    List<Invoice> findByClientIdOrderByDateDesc(String clientId);

    /**
       * Find all invoices for a client with a specific payment status.
     * 
       * @param clientId the client ID
     * @param paymentStatus the payment status
     * @return list of matching invoices
     */
    List<Invoice> findByClientIdAndPaymentStatus(String clientId, PaymentStatus paymentStatus);

    /**
     * Find all invoices with a specific payment status.
     * 
     * @param paymentStatus the payment status
     * @return list of invoices with the given status
     */
    List<Invoice> findByPaymentStatus(PaymentStatus paymentStatus);

    /**
     * Find all invoices within a date range.
     * 
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return list of invoices in the date range
     */
    List<Invoice> findByDateBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Find all invoices for a client within a date range.
     * 
     * @param clientId the client ID
     * @param startDate the start date (inclusive)
     * @param endDate the end date (inclusive)
     * @return list of invoices matching the criteria
     */
    List<Invoice> findByClientIdAndDateBetweenOrderByDateAsc(
           String clientId, LocalDate startDate, LocalDate endDate);

    /**
       * Count invoices for a specific client.
     * 
       * @param clientId the client ID
     * @return the number of invoices
     */
    long countByClientId(String clientId);

    /**
     * Search invoices by number.
     * 
     * @param searchTerm the term to search for
     * @return list of matching invoices
     */
    @Query("SELECT i FROM Invoice i WHERE i.number LIKE CONCAT('%', :searchTerm, '%')")
    List<Invoice> search(@Param("searchTerm") String searchTerm);

    /**
     * Find all unpaid invoices for a client (for account statement).
     * 
     * @param clientId the client ID
     * @param unpaidStatusCode the code for unpaid status
     * @return list of unpaid invoices
     */
    @Query("SELECT i FROM Invoice i WHERE i.client.id = :clientId " +
           "AND i.paymentStatus.code = :unpaidStatusCode " +
           "ORDER BY i.date ASC")
    List<Invoice> findUnpaidByClientId(
            @Param("clientId") String clientId, 
            @Param("unpaidStatusCode") String unpaidStatusCode);

    /**
     * Calculate total outstanding balance for a client.
     * 
     * @param clientId the client ID
     * @param unpaidStatusCode the code for unpaid status
     * @return the total outstanding balance
     */
    @Query("SELECT COALESCE(SUM(i.amountTtc - COALESCE(i.deposit, 0)), 0) FROM Invoice i " +
           "WHERE i.client.id = :clientId AND i.paymentStatus.code = :unpaidStatusCode")
    java.math.BigDecimal calculateTotalOutstandingByClientId(
            @Param("clientId") String clientId,
            @Param("unpaidStatusCode") String unpaidStatusCode);
}
