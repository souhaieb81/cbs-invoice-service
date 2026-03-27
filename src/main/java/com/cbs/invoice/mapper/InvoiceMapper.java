package com.cbs.invoice.mapper;

import com.cbs.invoice.dto.InvoiceCreateDTO;
import com.cbs.invoice.dto.InvoiceDTO;
import com.cbs.invoice.dto.InvoiceUpdateDTO;
import com.cbs.invoice.model.Client;
import com.cbs.invoice.model.Invoice;
import com.cbs.invoice.model.PaymentMethod;
import com.cbs.invoice.model.PaymentStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Manual mapper for Invoice entity and DTOs.
 */
@Component
public class InvoiceMapper {

    /**
     * Converts an Invoice entity to InvoiceDTO.
     * 
     * @param invoice the entity to convert
     * @param locale the locale for localized names ("en" or "fr")
     * @return the converted DTO
     */
    public InvoiceDTO toDTO(Invoice invoice, String locale) {
        if (invoice == null) {
            return null;
        }

        InvoiceDTO.InvoiceDTOBuilder builder = InvoiceDTO.builder()
                .id(invoice.getId())
                .number(invoice.getNumber())
                .date(invoice.getDate())
                .amountTtc(invoice.getAmountTtc())
                .deposit(invoice.getDeposit())
                .withholdingTax(invoice.getWithholdingTax())
                .outstandingBalance(invoice.getOutstandingBalance())
                .createdAt(invoice.getCreatedAt())
                .updatedAt(invoice.getUpdatedAt());

        // Map Payment Status
        PaymentStatus paymentStatus = invoice.getPaymentStatus();
        if (paymentStatus != null) {
            builder.paymentStatusId(paymentStatus.getId())
                   .paymentStatusCode(paymentStatus.getCode())
                   .paymentStatusName(paymentStatus.getName(locale));
        }

        // Map Payment Method
        PaymentMethod paymentMethod = invoice.getPaymentMethod();
        if (paymentMethod != null) {
            builder.paymentMethodId(paymentMethod.getId())
                   .paymentMethodCode(paymentMethod.getCode())
                   .paymentMethodName(paymentMethod.getName(locale));
        }

        // Map payment details for CHECK/BILLS
        builder.dueDate(invoice.getDueDate())
               .paymentReference(invoice.getPaymentReference());

        // Map Client
        Client client = invoice.getClient();
        if (client != null) {
            builder.clientId(client.getId())
                   .clientCode(client.getCode())
                   .clientLabel(client.getLabel());
        }

        return builder.build();
    }

    /**
     * Converts an Invoice entity to InvoiceDTO with default locale (English).
     * 
     * @param invoice the entity to convert
     * @return the converted DTO
     */
    public InvoiceDTO toDTO(Invoice invoice) {
        return toDTO(invoice, "en");
    }

    /**
     * Converts a list of Invoice entities to a list of InvoiceDTOs.
     * 
     * @param invoices the entities to convert
     * @param locale the locale for localized names
     * @return the converted DTOs
     */
    public List<InvoiceDTO> toDTOList(List<Invoice> invoices, String locale) {
        if (invoices == null) {
            return List.of();
        }

        return invoices.stream()
                .map(invoice -> toDTO(invoice, locale))
                .collect(Collectors.toList());
    }

    /**
     * Converts a list of Invoice entities to a list of InvoiceDTOs with default locale.
     * 
     * @param invoices the entities to convert
     * @return the converted DTOs
     */
    public List<InvoiceDTO> toDTOList(List<Invoice> invoices) {
        return toDTOList(invoices, "en");
    }

    /**
     * Converts an InvoiceCreateDTO to a new Invoice entity.
    * Note: PaymentStatus, PaymentMethod, Client, and number must be set separately.
     * 
     * @param dto the DTO to convert
     * @return the new entity (without relationships and number)
     */
    public Invoice toEntity(InvoiceCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        return Invoice.builder()
                .date(dto.getDate())
                .amountTtc(dto.getAmountTtc())
                .deposit(dto.getDeposit())
                .withholdingTax(dto.getWithholdingTax())
                .dueDate(dto.getDueDate())
                .paymentReference(dto.getPaymentReference())
                .build();
    }

    /**
     * Updates an existing Invoice entity from an InvoiceUpdateDTO.
     * Note: PaymentStatus, PaymentMethod, and number cannot be changed via update.
     * 
     * @param dto the DTO with updated values
     * @param invoice the entity to update
     */
    public void updateEntityFromDTO(InvoiceUpdateDTO dto, Invoice invoice) {
        if (dto == null || invoice == null) {
            return;
        }

        invoice.setDate(dto.getDate());
        invoice.setAmountTtc(dto.getAmountTtc());
        invoice.setDeposit(dto.getDeposit());
        invoice.setWithholdingTax(dto.getWithholdingTax());
        invoice.setDueDate(dto.getDueDate());
        invoice.setPaymentReference(dto.getPaymentReference());
    }
}
