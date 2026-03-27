package com.cbs.invoice.controller;

import com.cbs.invoice.dto.ApiResponse;
import com.cbs.invoice.dto.InvoiceCreateDTO;
import com.cbs.invoice.dto.InvoiceDTO;
import com.cbs.invoice.dto.InvoiceUpdateDTO;
import com.cbs.invoice.service.invoice.InvoiceService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST controller for Invoice management operations.
 */
@RestController
@RequestMapping("/api/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    /**
     * Get all invoices.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<InvoiceDTO>>> getAllInvoices(
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        return ResponseEntity.ok(ApiResponse.success(invoiceService.findAll(locale)));
    }

    /**
     * Get an invoice by ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<InvoiceDTO>> getInvoiceById(
            @PathVariable String id,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        return ResponseEntity.ok(ApiResponse.success(invoiceService.findById(id, locale)));
    }

    /**
     * Get an invoice by number.
     */
    @GetMapping("/number/{number}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<InvoiceDTO>> getInvoiceByNumber(
            @PathVariable String number,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        return ResponseEntity.ok(ApiResponse.success(invoiceService.findByNumber(number, locale)));
    }

    /**
     * Get all invoices for a client.
     */
    @GetMapping("/client/{clientId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<InvoiceDTO>>> getInvoicesByClient(
            @PathVariable String clientId,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        return ResponseEntity.ok(ApiResponse.success(invoiceService.findByClientId(clientId, locale)));
    }

    /**
     * Get invoices for a client within a date range.
     */
    @GetMapping("/client/{clientId}/range")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<InvoiceDTO>>> getInvoicesByClientAndDateRange(
            @PathVariable String clientId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        return ResponseEntity.ok(ApiResponse.success(
                invoiceService.findByClientIdAndDateRange(clientId, startDate, endDate, locale)));
    }

    /**
     * Get invoices by payment status.
     */
    @GetMapping("/status/{statusCode}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<InvoiceDTO>>> getInvoicesByPaymentStatus(
            @PathVariable String statusCode,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        return ResponseEntity.ok(ApiResponse.success(invoiceService.findByPaymentStatusCode(statusCode, locale)));
    }

    /**
     * Get unpaid invoices.
     */
    @GetMapping("/unpaid")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<InvoiceDTO>>> getUnpaidInvoices(
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        return ResponseEntity.ok(ApiResponse.success(invoiceService.findUnpaidInvoices(locale)));
    }

    /**
     * Get unpaid invoices for a client.
     */
    @GetMapping("/client/{clientId}/unpaid")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<InvoiceDTO>>> getUnpaidInvoicesByClient(
            @PathVariable String clientId,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        return ResponseEntity.ok(ApiResponse.success(invoiceService.findUnpaidByClientId(clientId, locale)));
    }

    /**
     * Create a new invoice.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<InvoiceDTO>> createInvoice(
            @Valid @RequestBody InvoiceCreateDTO dto,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        InvoiceDTO created = invoiceService.create(dto, locale);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Invoice created successfully"));
    }

    /**
     * Update an existing invoice.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<InvoiceDTO>> updateInvoice(
            @PathVariable String id,
            @Valid @RequestBody InvoiceUpdateDTO dto,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        InvoiceDTO updated = invoiceService.update(id, dto, locale);
        return ResponseEntity.ok(ApiResponse.success(updated, "Invoice updated successfully"));
    }

    /**
     * Mark an invoice as paid.
     */
    @PatchMapping("/{id}/pay")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<InvoiceDTO>> markAsPaid(
            @PathVariable String id,
            @RequestParam(required = false) String paymentMethodId,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        InvoiceDTO updated = invoiceService.markAsPaid(id, paymentMethodId, locale);
        return ResponseEntity.ok(ApiResponse.success(updated, "Invoice marked as paid"));
    }

    /**
     * Mark an invoice as unpaid.
     */
    @PatchMapping("/{id}/unpay")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<InvoiceDTO>> markAsUnpaid(
            @PathVariable String id,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        InvoiceDTO updated = invoiceService.markAsUnpaid(id, locale);
        return ResponseEntity.ok(ApiResponse.success(updated, "Invoice marked as unpaid"));
    }

    /**
     * Delete an invoice.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteInvoice(@PathVariable String id) {
        invoiceService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Invoice deleted successfully"));
    }
}
