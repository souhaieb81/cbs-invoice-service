package com.cbs.invoice.repository;

import com.cbs.invoice.model.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository for Client entity operations.
 */
@Repository
public interface ClientRepository extends JpaRepository<Client, String> {

    /**
       * Find a client by their unique business code.
     * 
       * @param code the client code
       * @return an Optional containing the client if found
     */
    Optional<Client> findByCode(String code);

    /**
       * Check if a client exists with the given code.
     * 
       * @param code the client code
       * @return true if client exists
     */
    boolean existsByCode(String code);

    /**
       * Find clients by label (case-insensitive, partial match).
     * 
     * @param label the label to search
       * @return list of matching clients
     */
    List<Client> findByLabelContainingIgnoreCase(String label);

    /**
       * Find clients by tax number (case-insensitive, partial match).
     * 
     * @param taxNumber the tax number to search
       * @return list of matching clients
     */
    List<Client> findByTaxNumberContainingIgnoreCase(String taxNumber);

    /**
       * Search clients by label (case-insensitive, partial match).
     * 
     * @param label the label to search
     * @return list of matching clients
     */
    @Query("SELECT c FROM Client c WHERE " +
           "LOWER(c.label) LIKE LOWER(CONCAT('%', :label, '%'))")
    List<Client> searchByLabel(@Param("label") String label);

    /**
       * Search clients by any field containing the search term.
     * 
     * @param searchTerm the term to search for
     * @return list of matching clients
     */
    @Query("SELECT c FROM Client c WHERE " +
           "LOWER(c.code) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.label) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
           "LOWER(c.taxNumber) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Client> search(@Param("searchTerm") String searchTerm);

    /**
       * Find all clients ordered by label.
     * 
        * @return list of clients sorted by label
     */
       List<Client> findAllByOrderByLabelAsc();
}
