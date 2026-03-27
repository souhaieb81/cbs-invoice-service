package com.cbs.invoice.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Index;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity representing a client of CBS (Clothing and Embroidery Company).
 * A client can be a physical person or a moral entity (company).
 * A client can have multiple invoices associated with them.
 */
@Entity
@Table(name = "clients", indexes = {
    @Index(name = "idx_client_code", columnList = "code", unique = true),
    @Index(name = "idx_client_label", columnList = "label")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Client extends BaseEntity {

    /**
    * Unique business code for the client (e.g., "CLT001").
     */
    @Column(name = "code", length = 20, nullable = false, unique = true)
    private String code;

    /**
    * Client's label (full name for physical person or company name for moral entity).
     */
    @Column(name = "label", length = 200, nullable = false)
    private String label;

    /**
    * Client's tax number (numéro fiscal).
     */
    @Column(name = "tax_number", length = 50)
    private String taxNumber;

    /**
    * List of invoices associated with this client.
    * Mapped by the 'client' field in the Invoice entity.
     */
    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, fetch = FetchType.LAZY, orphanRemoval = true)
    @Builder.Default
    private List<Invoice> invoices = new ArrayList<>();

    /**
    * Helper method to add an invoice to this client.
     * Maintains bidirectional relationship.
     * 
     * @param invoice the invoice to add
     */
    public void addInvoice(Invoice invoice) {
        invoices.add(invoice);
        invoice.setClient(this);
    }

    /**
    * Helper method to remove an invoice from this client.
     * Maintains bidirectional relationship.
     * 
     * @param invoice the invoice to remove
     */
    public void removeInvoice(Invoice invoice) {
        invoices.remove(invoice);
        invoice.setClient(null);
    }

    /**
    * Returns the label of the client.
     * 
    * @return the client's label
     */
    public String getFullName() {
        return label;
    }
}
