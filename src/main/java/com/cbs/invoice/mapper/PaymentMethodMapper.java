package com.cbs.invoice.mapper;

import com.cbs.invoice.dto.PaymentMethodDTO;
import com.cbs.invoice.model.PaymentMethod;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Manual mapper for PaymentMethod entity and DTOs.
 */
@Component
public class PaymentMethodMapper {

    /**
     * Converts a PaymentMethod entity to PaymentMethodDTO.
     * 
     * @param paymentMethod the entity to convert
     * @return the converted DTO
     */
    public PaymentMethodDTO toDTO(PaymentMethod paymentMethod) {
        if (paymentMethod == null) {
            return null;
        }

        return PaymentMethodDTO.builder()
                .id(paymentMethod.getId())
                .code(paymentMethod.getCode())
                .nameEn(paymentMethod.getNameEn())
                .nameFr(paymentMethod.getNameFr())
                .descriptionEn(paymentMethod.getDescriptionEn())
                .descriptionFr(paymentMethod.getDescriptionFr())
                .displayOrder(paymentMethod.getDisplayOrder())
                .active(paymentMethod.getActive())
                .build();
    }

    /**
     * Converts a list of PaymentMethod entities to a list of PaymentMethodDTOs.
     * 
     * @param paymentMethods the entities to convert
     * @return the converted DTOs
     */
    public List<PaymentMethodDTO> toDTOList(List<PaymentMethod> paymentMethods) {
        if (paymentMethods == null) {
            return List.of();
        }

        return paymentMethods.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}
