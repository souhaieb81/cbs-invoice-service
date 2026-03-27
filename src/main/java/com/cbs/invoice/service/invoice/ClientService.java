package com.cbs.invoice.service.invoice;

import com.cbs.invoice.dto.ClientCreateDTO;
import com.cbs.invoice.dto.ClientDTO;
import com.cbs.invoice.dto.ClientUpdateDTO;

import java.util.List;

/**
 * Service interface for managing Client operations.
 */
public interface ClientService {

    /**
     * Retrieves all clients ordered by name.
     * 
     * @return list of all clients
     */
    List<ClientDTO> findAll();

    /**
     * Retrieves a client by ID.
     * 
     * @param id the client ID
     * @return the client DTO
     */
    ClientDTO findById(String id);

    /**
     * Retrieves a client by code.
     * 
     * @param code the client code
     * @return the client DTO
     */
    ClientDTO findByCode(String code);

    /**
     * Searches clients by name or code.
     * 
     * @param searchTerm the term to search for
     * @return list of matching clients
     */
    List<ClientDTO> search(String searchTerm);

    /**
     * Creates a new client.
     * 
     * @param dto the client data
     * @return the created client DTO
     */
    ClientDTO create(ClientCreateDTO dto);

    /**
     * Updates an existing client.
     * 
     * @param id the client ID
     * @param dto the updated data
     * @return the updated client DTO
     */
    ClientDTO update(String id, ClientUpdateDTO dto);

    /**
     * Deletes a client by ID.
     * 
     * @param id the client ID
     */
    void delete(String id);

    /**
     * Checks if a client exists by ID.
     * 
     * @param id the client ID
     * @return true if client exists
     */
    boolean existsById(String id);

    /**
     * Checks if a client exists by code.
     * 
     * @param code the client code
     * @return true if client exists
     */
    boolean existsByCode(String code);
}
