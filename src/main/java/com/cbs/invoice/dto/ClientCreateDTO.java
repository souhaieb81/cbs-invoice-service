package com.cbs.invoice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for creating a new Client.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ClientCreateDTO {

    @NotBlank(message = "Client code is required")
    @Size(max = 20, message = "Client code must not exceed 20 characters")
    private String code;

    @NotBlank(message = "Label is required")
    @Size(max = 200, message = "Label must not exceed 200 characters")
    private String label;

    @Size(max = 50, message = "Tax number must not exceed 50 characters")
    private String taxNumber;
}
