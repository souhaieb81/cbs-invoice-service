package com.cbs.invoice.service.invoice.impl;

import com.cbs.invoice.dto.ClientCreateDTO;
import com.cbs.invoice.dto.ClientDTO;
import com.cbs.invoice.dto.ClientUpdateDTO;
import com.cbs.invoice.exception.DuplicateResourceException;
import com.cbs.invoice.exception.ErrorCode;
import com.cbs.invoice.exception.ResourceNotFoundException;
import com.cbs.invoice.mapper.ClientMapper;
import com.cbs.invoice.model.Client;
import com.cbs.invoice.repository.ClientRepository;
import com.cbs.invoice.service.invoice.ClientService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Implementation of ClientService.
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional(readOnly = true)
public class ClientServiceImpl implements ClientService {

    private final ClientRepository clientRepository;
    private final ClientMapper clientMapper;

    @Override
    public List<ClientDTO> findAll() {
        log.debug("Finding all clients");
        List<Client> clients = clientRepository.findAllByOrderByLabelAsc();
        return clientMapper.toDTOList(clients);
    }

    @Override
    public ClientDTO findById(String id) {
        log.debug("Finding client by id: {}", id);
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CUS_NOT_FOUND_BY_ID, id));
        return clientMapper.toDTO(client);
    }

    @Override
    public ClientDTO findByCode(String code) {
        log.debug("Finding client by code: {}", code);
        Client client = clientRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CUS_NOT_FOUND_BY_CODE, code));
        return clientMapper.toDTO(client);
    }

    @Override
    public List<ClientDTO> search(String searchTerm) {
        log.debug("Searching clients with term: {}", searchTerm);
        List<Client> clients = clientRepository.search(searchTerm);
        return clientMapper.toDTOList(clients);
    }

    @Override
    @Transactional
    public ClientDTO create(ClientCreateDTO dto) {
        log.debug("Creating client with code: {}", dto.getCode());

        // Check for duplicate code
        if (clientRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException(ErrorCode.CUS_CODE_ALREADY_EXISTS, dto.getCode());
        }

        Client client = clientMapper.toEntity(dto);
        Client savedClient = clientRepository.save(client);
        
        log.info("Created client with id: {}", savedClient.getId());
        return clientMapper.toDTO(savedClient);
    }

    @Override
    @Transactional
    public ClientDTO update(String id, ClientUpdateDTO dto) {
        log.debug("Updating client with id: {}", id);

        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.CUS_NOT_FOUND_BY_ID, id));

        clientMapper.updateEntityFromDTO(dto, client);
        Client savedClient = clientRepository.save(client);
        
        log.info("Updated client with id: {}", savedClient.getId());
        return clientMapper.toDTO(savedClient);
    }

    @Override
    @Transactional
    public void delete(String id) {
        log.debug("Deleting client with id: {}", id);

        if (!clientRepository.existsById(id)) {
            throw new ResourceNotFoundException(ErrorCode.CUS_NOT_FOUND_BY_ID, id);
        }

        clientRepository.deleteById(id);
        log.info("Deleted client with id: {}", id);
    }

    @Override
    public boolean existsById(String id) {
        return clientRepository.existsById(id);
    }

    @Override
    public boolean existsByCode(String code) {
        return clientRepository.existsByCode(code);
    }
}
