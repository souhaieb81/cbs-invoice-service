package com.cbs.invoice.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents a single row from an Excel import file.
 * Contains client code/name and invoice details.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BulkInvoiceImportItemDTO {

    /** Client code from Excel (CODE column). */
    private String clientCode;

    /** Client label/name from Excel (LIBELLES column). */
    private String clientLabel;

    /** Invoice date from Excel (DATE column). */
    private LocalDate date;

    /** Amount TTC from Excel (TTC column). */
    private BigDecimal amountTtc;

    /** Invoice number from Excel (FACT column). May be null if not present. */
    private Long invoiceNumber;

    /** Row number in the Excel file (for error reporting). */
    private int rowNumber;
}
