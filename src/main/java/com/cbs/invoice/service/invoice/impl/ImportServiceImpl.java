package com.cbs.invoice.service.invoice.impl;

import com.cbs.invoice.dto.BulkInvoiceImportItemDTO;
import com.cbs.invoice.dto.BulkInvoiceImportRequestDTO;
import com.cbs.invoice.dto.BulkInvoiceImportResultDTO;
import com.cbs.invoice.model.Client;
import com.cbs.invoice.model.Invoice;
import com.cbs.invoice.model.PaymentStatus;
import com.cbs.invoice.repository.ClientRepository;
import com.cbs.invoice.repository.InvoiceRepository;
import com.cbs.invoice.repository.PaymentStatusRepository;
import com.cbs.invoice.service.invoice.ImportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Implementation of {@link ImportService}.
 * Handles bulk import of invoices, automatically finding or creating clients.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ImportServiceImpl implements ImportService {

    private final ClientRepository clientRepository;
    private final InvoiceRepository invoiceRepository;
    private final PaymentStatusRepository paymentStatusRepository;

    @Override
    @Transactional
    public BulkInvoiceImportResultDTO importInvoices(BulkInvoiceImportRequestDTO request) {
        log.info("Starting bulk import of {} invoice rows", request.getItems().size());

        List<BulkInvoiceImportResultDTO.ImportError> errors = new ArrayList<>();
        int successCount = 0;
        int newClientsCreated = 0;

        // Cache for client lookups (code -> Client entity)
        Map<String, Client> clientCache = new HashMap<>();

        // Get UNPAID status (default for imported invoices)
        PaymentStatus unpaidStatus = paymentStatusRepository.findByCode(PaymentStatus.CODE_UNPAID)
                .orElseThrow(() -> new IllegalStateException("UNPAID payment status not found in database"));

        for (BulkInvoiceImportItemDTO item : request.getItems()) {
            try {
                // Validate required fields
                if (item.getClientCode() == null || item.getClientCode().isBlank()) {
                    errors.add(BulkInvoiceImportResultDTO.ImportError.builder()
                            .rowNumber(item.getRowNumber())
                            .clientCode("")
                            .message("Client code is empty")
                            .build());
                    continue;
                }
                if (item.getDate() == null) {
                    errors.add(BulkInvoiceImportResultDTO.ImportError.builder()
                            .rowNumber(item.getRowNumber())
                            .clientCode(item.getClientCode())
                            .message("Invoice date is empty")
                            .build());
                    continue;
                }
                if (item.getAmountTtc() == null || item.getAmountTtc().compareTo(BigDecimal.ZERO) < 0) {
                    errors.add(BulkInvoiceImportResultDTO.ImportError.builder()
                            .rowNumber(item.getRowNumber())
                            .clientCode(item.getClientCode())
                            .message("Amount TTC is invalid or negative")
                            .build());
                    continue;
                }

                // Find or create client
                String code = item.getClientCode().trim();
                Client client = clientCache.get(code);
                if (client == null) {
                    Optional<Client> existingClient = clientRepository.findByCode(code);
                    if (existingClient.isPresent()) {
                        client = existingClient.get();
                    } else {
                        // Create new client
                        client = Client.builder()
                                .code(code)
                                .label(item.getClientLabel() != null ? item.getClientLabel().trim() : code)
                                .build();
                        client = clientRepository.save(client);
                        newClientsCreated++;
                        log.info("Created new client '{}' (code: {})", client.getLabel(), code);
                    }
                    clientCache.put(code, client);
                }

                // Create the invoice number from FACT (invoice number) + year from date
                int year = item.getDate().getYear();
                String invoiceNumber;

                if (item.getInvoiceNumber() != null && item.getInvoiceNumber() > 0) {
                    // Use FACT value from Excel combined with year
                    invoiceNumber = Invoice.formatNumber(year, item.getInvoiceNumber());
                    // Check for duplicates
                    if (invoiceRepository.existsByNumber(invoiceNumber)) {
                        errors.add(BulkInvoiceImportResultDTO.ImportError.builder()
                                .rowNumber(item.getRowNumber())
                                .clientCode(item.getClientCode())
                                .message("Duplicate invoice number: " + invoiceNumber)
                                .build());
                        continue;
                    }
                } else {
                    errors.add(BulkInvoiceImportResultDTO.ImportError.builder()
                            .rowNumber(item.getRowNumber())
                            .clientCode(item.getClientCode())
                            .message("Invoice number (FACT) is required")
                            .build());
                    continue;
                }

                Invoice invoice = Invoice.builder()
                        .number(invoiceNumber)
                        .date(item.getDate())
                        .amountTtc(item.getAmountTtc())
                        .deposit(BigDecimal.ZERO)
                        .withholdingTax(BigDecimal.ZERO)
                        .paymentStatus(unpaidStatus)
                        .client(client)
                        .build();

                invoiceRepository.save(invoice);
                successCount++;

            } catch (Exception e) {
                log.error("Error importing row {}: {}", item.getRowNumber(), e.getMessage());
                errors.add(BulkInvoiceImportResultDTO.ImportError.builder()
                        .rowNumber(item.getRowNumber())
                        .clientCode(item.getClientCode())
                        .message(e.getMessage())
                        .build());
            }
        }

        log.info("Bulk import completed: {} success, {} failures, {} new clients",
                successCount, errors.size(), newClientsCreated);

        return BulkInvoiceImportResultDTO.builder()
                .totalRows(request.getItems().size())
                .successCount(successCount)
                .failureCount(errors.size())
                .newClientsCreated(newClientsCreated)
                .errors(errors)
                .build();
    }
}
