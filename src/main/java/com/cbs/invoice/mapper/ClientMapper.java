package com.cbs.invoice.mapper;

import com.cbs.invoice.dto.ClientCreateDTO;
import com.cbs.invoice.dto.ClientDTO;
import com.cbs.invoice.dto.ClientUpdateDTO;
import com.cbs.invoice.model.Client;
import com.cbs.invoice.model.Invoice;
import com.cbs.invoice.model.PaymentStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Manual mapper for Client entity and DTOs.
 */
@Component
public class ClientMapper {

    /**
     * Converts a Client entity to ClientDTO.
     * 
     * @param client the entity to convert
     * @return the converted DTO
     */
    public ClientDTO toDTO(Client client) {
        if (client == null) {
            return null;
        }

        List<Invoice> invoices = client.getInvoices();
        int invoiceCount = invoices != null ? invoices.size() : 0;

        return ClientDTO.builder()
                .id(client.getId())
                .code(client.getCode())
                .label(client.getLabel())
                .taxNumber(client.getTaxNumber())
                .invoiceCount(invoiceCount)
                .paymentStatus(determineOverallStatus(invoices, invoiceCount))
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .build();
    }

    /**
     * Determines the overall payment status for a client based on their invoices.
     */
    private String determineOverallStatus(List<Invoice> invoices, int totalInvoices) {
        if (invoices == null || totalInvoices == 0) {
            return PaymentStatus.CODE_PAID;
        }

        long unpaidCount = invoices.stream()
                .filter(i -> i.getPaymentStatus() != null 
                        && PaymentStatus.CODE_UNPAID.equals(i.getPaymentStatus().getCode()))
                .count();
        if (unpaidCount > 0) {
            return PaymentStatus.CODE_UNPAID;
        }

        long partialCount = invoices.stream()
                .filter(i -> i.getPaymentStatus() != null 
                        && PaymentStatus.CODE_PAID_PARTIALLY.equals(i.getPaymentStatus().getCode()))
                .count();
        if (partialCount > 0) {
            return PaymentStatus.CODE_PAID_PARTIALLY;
        }

        return PaymentStatus.CODE_PAID;
    }

    /**
     * Converts a list of Client entities to a list of ClientDTOs.
     * 
     * @param clients the entities to convert
     * @return the converted DTOs
     */
    public List<ClientDTO> toDTOList(List<Client> clients) {
        if (clients == null) {
            return List.of();
        }

        return clients.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Converts a ClientCreateDTO to a new Client entity.
     * 
     * @param dto the DTO to convert
     * @return the new entity
     */
    public Client toEntity(ClientCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        return Client.builder()
                .code(dto.getCode())
                .label(dto.getLabel())
                .taxNumber(dto.getTaxNumber())
                .build();
    }

    /**
     * Updates an existing Client entity from a ClientUpdateDTO.
     * 
     * @param dto the DTO with updated values
     * @param client the entity to update
     */
    public void updateEntityFromDTO(ClientUpdateDTO dto, Client client) {
        if (dto == null || client == null) {
            return;
        }

        client.setLabel(dto.getLabel());
        client.setTaxNumber(dto.getTaxNumber());
    }
}
