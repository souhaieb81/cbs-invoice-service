package com.cbs.invoice.service.invoice.impl;

import com.cbs.invoice.dto.InvoiceCreateDTO;
import com.cbs.invoice.dto.InvoiceDTO;
import com.cbs.invoice.dto.InvoiceUpdateDTO;
import com.cbs.invoice.exception.ErrorCode;
import com.cbs.invoice.exception.ResourceNotFoundException;
import com.cbs.invoice.mapper.InvoiceMapper;
import com.cbs.invoice.model.Client;
import com.cbs.invoice.model.Invoice;
import com.cbs.invoice.model.PaymentMethod;
import com.cbs.invoice.model.PaymentStatus;
import com.cbs.invoice.repository.ClientRepository;
import com.cbs.invoice.repository.InvoiceRepository;
import com.cbs.invoice.repository.PaymentMethodRepository;
import com.cbs.invoice.repository.PaymentStatusRepository;
import com.cbs.invoice.service.invoice.InvoiceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Implementation of InvoiceService.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class InvoiceServiceImpl implements InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final ClientRepository clientRepository;
    private final PaymentStatusRepository paymentStatusRepository;
    private final PaymentMethodRepository paymentMethodRepository;
    private final InvoiceMapper invoiceMapper;

    private static final String DEFAULT_LOCALE = "en";

    @Override
    public List<InvoiceDTO> findAll() {
        return findAll(DEFAULT_LOCALE);
    }

    @Override
    public List<InvoiceDTO> findAll(String locale) {
        log.debug("Finding all invoices");
        List<Invoice> invoices = invoiceRepository.findAll();
        return invoiceMapper.toDTOList(invoices, locale);
    }

    @Override
    public InvoiceDTO findById(String id) {
        return findById(id, DEFAULT_LOCALE);
    }

    @Override
    public InvoiceDTO findById(String id, String locale) {
        log.debug("Finding invoice by id: {}", id);
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.INV_NOT_FOUND_BY_ID, id));
        return invoiceMapper.toDTO(invoice, locale);
    }

    @Override
    public InvoiceDTO findByNumber(String number) {
        return findByNumber(number, DEFAULT_LOCALE);
    }

    @Override
    public InvoiceDTO findByNumber(String number, String locale) {
        log.debug("Finding invoice by number: {}", number);
        Invoice invoice = invoiceRepository.findByNumber(number)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.INV_NOT_FOUND_BY_NUMBER, number));
        return invoiceMapper.toDTO(invoice, locale);
    }

    @Override
    public List<InvoiceDTO> findByClientId(String clientId) {
        return findByClientId(clientId, DEFAULT_LOCALE);
    }

    @Override
    public List<InvoiceDTO> findByClientId(String clientId, String locale) {
        log.debug("Finding invoices for client: {}", clientId);
        List<Invoice> invoices = invoiceRepository.findByClientIdOrderByDateDesc(clientId);
        return invoiceMapper.toDTOList(invoices, locale);
    }

    @Override
    public List<InvoiceDTO> findByClientIdAndDateRange(String clientId, LocalDate startDate, LocalDate endDate) {
        return findByClientIdAndDateRange(clientId, startDate, endDate, DEFAULT_LOCALE);
    }

    @Override
    public List<InvoiceDTO> findByClientIdAndDateRange(String clientId, LocalDate startDate, LocalDate endDate, String locale) {
        log.debug("Finding invoices for client {} between {} and {}", clientId, startDate, endDate);
        List<Invoice> invoices = invoiceRepository.findByClientIdAndDateBetweenOrderByDateAsc(clientId, startDate, endDate);
        return invoiceMapper.toDTOList(invoices, locale);
    }

    @Override
    public List<InvoiceDTO> findUnpaidByClientId(String clientId) {
        return findUnpaidByClientId(clientId, DEFAULT_LOCALE);
    }

    @Override
    public List<InvoiceDTO> findUnpaidByClientId(String clientId, String locale) {
        log.debug("Finding unpaid invoices for client: {}", clientId);
        List<Invoice> invoices = invoiceRepository.findUnpaidByClientId(clientId, PaymentStatus.CODE_UNPAID);
        return invoiceMapper.toDTOList(invoices, locale);
    }

    @Override
    public BigDecimal calculateTotalOutstanding(String clientId) {
        log.debug("Calculating total outstanding for client: {}", clientId);
        return invoiceRepository.calculateTotalOutstandingByClientId(clientId, PaymentStatus.CODE_UNPAID);
    }

    @Override
    public List<InvoiceDTO> search(String searchTerm) {
        return search(searchTerm, DEFAULT_LOCALE);
    }

    @Override
    public List<InvoiceDTO> search(String searchTerm, String locale) {
        log.debug("Searching invoices with term: {}", searchTerm);
        List<Invoice> invoices = invoiceRepository.search(searchTerm);
        return invoiceMapper.toDTOList(invoices, locale);
    }

    @Override
    @Transactional
    public InvoiceDTO create(InvoiceCreateDTO dto) {
        return create(dto, DEFAULT_LOCALE);
    }

    @Override
    @Transactional
    public InvoiceDTO create(InvoiceCreateDTO dto, String locale) {
        log.debug("Creating new invoice");

        // Determine the year from the invoice date
        int year = dto.getDate().getYear();
        String yearPrefix = year + "-";

        // Generate the next sequential number for this year
        long nextSeq = invoiceRepository.findMaxNumberByYearPrefix(yearPrefix)
                .map(maxNumber -> Invoice.extractSequential(maxNumber) + 1)
                .orElse(1L);
        String invoiceNumber = Invoice.formatNumber(year, nextSeq);
        log.debug("Generated invoice number: {}", invoiceNumber);

        // Get related entities
        Client client = clientRepository.findById(dto.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CUS_NOT_FOUND_BY_ID, dto.getClientId()));

        PaymentStatus paymentStatus = paymentStatusRepository.findByCode(dto.getPaymentStatusCode())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PST_NOT_FOUND_BY_CODE, dto.getPaymentStatusCode()));

        PaymentMethod paymentMethod = null;
        if (dto.getPaymentMethodCode() != null && !dto.getPaymentMethodCode().isBlank()) {
            paymentMethod = paymentMethodRepository.findByCode(dto.getPaymentMethodCode())
                    .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PMT_NOT_FOUND_BY_CODE, dto.getPaymentMethodCode()));
        }

        // Create invoice using mapper
        Invoice invoice = invoiceMapper.toEntity(dto);
        invoice.setNumber(invoiceNumber);
        invoice.setClient(client);
        invoice.setPaymentStatus(paymentStatus);
        invoice.setPaymentMethod(paymentMethod);

        Invoice savedInvoice = invoiceRepository.save(invoice);
        
        log.info("Created invoice with id: {} and number: {}", savedInvoice.getId(), savedInvoice.getNumber());
        return invoiceMapper.toDTO(savedInvoice, locale);
    }

    @Override
    @Transactional
    public InvoiceDTO update(String id, InvoiceUpdateDTO dto) {
        return update(id, dto, DEFAULT_LOCALE);
    }

    @Override
    @Transactional
    public InvoiceDTO update(String id, InvoiceUpdateDTO dto, String locale) {
        log.debug("Updating invoice with id: {}", id);

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.INV_NOT_FOUND_BY_ID, id));

        // Get related entities
        PaymentStatus paymentStatus = paymentStatusRepository.findByCode(dto.getPaymentStatusCode())
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PST_NOT_FOUND_BY_CODE, dto.getPaymentStatusCode()));

        PaymentMethod paymentMethod = null;
        if (dto.getPaymentMethodCode() != null && !dto.getPaymentMethodCode().isBlank()) {
            paymentMethod = paymentMethodRepository.findByCode(dto.getPaymentMethodCode())
                    .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PMT_NOT_FOUND_BY_CODE, dto.getPaymentMethodCode()));
        }

        // Update invoice using mapper
        invoiceMapper.updateEntityFromDTO(dto, invoice);
        invoice.setPaymentStatus(paymentStatus);
        invoice.setPaymentMethod(paymentMethod);

        Invoice savedInvoice = invoiceRepository.save(invoice);
        
        log.info("Updated invoice with id: {}", savedInvoice.getId());
        return invoiceMapper.toDTO(savedInvoice, locale);
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.debug("Deleting invoice with id: {}", id);

        if (!invoiceRepository.existsById(id)) {
            throw new ResourceNotFoundException(ErrorCode.INV_NOT_FOUND_BY_ID, id);
        }

        invoiceRepository.deleteById(id);
        log.info("Deleted invoice with id: {}", id);
    }

    @Override
    public long countByClientId(String clientId) {
        return invoiceRepository.countByClientId(clientId);
    }

    @Override
    public List<InvoiceDTO> findByPaymentStatusCode(String statusCode) {
        return findByPaymentStatusCode(statusCode, DEFAULT_LOCALE);
    }

    @Override
    public List<InvoiceDTO> findByPaymentStatusCode(String statusCode, String locale) {
        log.debug("Finding invoices by payment status code: {}", statusCode);
        PaymentStatus paymentStatus = paymentStatusRepository.findByCode(statusCode)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PST_NOT_FOUND_BY_CODE, statusCode));
        List<Invoice> invoices = invoiceRepository.findByPaymentStatus(paymentStatus);
        return invoiceMapper.toDTOList(invoices, locale);
    }

    @Override
    public List<InvoiceDTO> findUnpaidInvoices() {
        return findUnpaidInvoices(DEFAULT_LOCALE);
    }

    @Override
    public List<InvoiceDTO> findUnpaidInvoices(String locale) {
        log.debug("Finding all unpaid invoices");
        PaymentStatus unpaidStatus = paymentStatusRepository.findByCode(PaymentStatus.CODE_UNPAID)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PST_NOT_FOUND_BY_CODE, PaymentStatus.CODE_UNPAID));
        List<Invoice> invoices = invoiceRepository.findByPaymentStatus(unpaidStatus);
        return invoiceMapper.toDTOList(invoices, locale);
    }

    @Override
    @Transactional
    public InvoiceDTO markAsPaid(String id, String paymentMethodId) {
        return markAsPaid(id, paymentMethodId, DEFAULT_LOCALE);
    }

    @Override
    @Transactional
    public InvoiceDTO markAsPaid(String id, String paymentMethodId, String locale) {
        log.debug("Marking invoice {} as paid", id);

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.INV_NOT_FOUND_BY_ID, id));

        PaymentStatus paidStatus = paymentStatusRepository.findByCode(PaymentStatus.CODE_PAID)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PST_NOT_FOUND_BY_CODE, PaymentStatus.CODE_PAID));

        invoice.setPaymentStatus(paidStatus);

        if (paymentMethodId != null && !paymentMethodId.isBlank()) {
            PaymentMethod paymentMethod = paymentMethodRepository.findById(paymentMethodId)
                    .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PMT_NOT_FOUND_BY_ID, paymentMethodId));
            invoice.setPaymentMethod(paymentMethod);
        }

        Invoice savedInvoice = invoiceRepository.save(invoice);
        log.info("Invoice {} marked as paid", id);
        return invoiceMapper.toDTO(savedInvoice, locale);
    }

    @Override
    @Transactional
    public InvoiceDTO markAsUnpaid(String id) {
        return markAsUnpaid(id, DEFAULT_LOCALE);
    }

    @Override
    @Transactional
    public InvoiceDTO markAsUnpaid(String id, String locale) {
        log.debug("Marking invoice {} as unpaid", id);

        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.INV_NOT_FOUND_BY_ID, id));

        PaymentStatus unpaidStatus = paymentStatusRepository.findByCode(PaymentStatus.CODE_UNPAID)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.PST_NOT_FOUND_BY_CODE, PaymentStatus.CODE_UNPAID));

        invoice.setPaymentStatus(unpaidStatus);

        Invoice savedInvoice = invoiceRepository.save(invoice);
        log.info("Invoice {} marked as unpaid", id);
        return invoiceMapper.toDTO(savedInvoice, locale);
    }
}
