package com.cbs.invoice.mapper;

import com.cbs.invoice.dto.PaymentStatusDTO;
import com.cbs.invoice.model.PaymentStatus;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Manual mapper for PaymentStatus entity and DTOs.
 */
@Component
public class PaymentStatusMapper {

    /**
     * Converts a PaymentStatus entity to PaymentStatusDTO.
     * 
     * @param paymentStatus the entity to convert
     * @return the converted DTO
     */
    public PaymentStatusDTO toDTO(PaymentStatus paymentStatus) {
        if (paymentStatus == null) {
            return null;
        }

        return PaymentStatusDTO.builder()
                .id(paymentStatus.getId())
                .code(paymentStatus.getCode())
                .nameEn(paymentStatus.getNameEn())
                .nameFr(paymentStatus.getNameFr())
                .descriptionEn(paymentStatus.getDescriptionEn())
                .descriptionFr(paymentStatus.getDescriptionFr())
                .displayOrder(paymentStatus.getDisplayOrder())
                .active(paymentStatus.getActive())
                .build();
    }

    /**
     * Converts a list of PaymentStatus entities to a list of PaymentStatusDTOs.
     * 
     * @param paymentStatuses the entities to convert
     * @return the converted DTOs
     */
    public List<PaymentStatusDTO> toDTOList(List<PaymentStatus> paymentStatuses) {
        if (paymentStatuses == null) {
            return List.of();
        }

        return paymentStatuses.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}
