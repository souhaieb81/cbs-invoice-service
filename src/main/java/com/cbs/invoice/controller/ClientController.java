package com.cbs.invoice.controller;

import com.cbs.invoice.dto.ApiResponse;
import com.cbs.invoice.dto.ClientCreateDTO;
import com.cbs.invoice.dto.ClientDTO;
import com.cbs.invoice.dto.ClientReportDTO;
import com.cbs.invoice.dto.ClientUpdateDTO;
import com.cbs.invoice.service.invoice.ClientReportService;
import com.cbs.invoice.service.invoice.ClientService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for Client management operations.
 */
@RestController
@RequestMapping("/api/clients")
public class ClientController {

    private final ClientService clientService;
    private final ClientReportService clientReportService;

    public ClientController(ClientService clientService, ClientReportService clientReportService) {
        this.clientService = clientService;
        this.clientReportService = clientReportService;
    }

    /**
     * Get all clients.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<ClientDTO>>> getAllClients() {
        return ResponseEntity.ok(ApiResponse.success(clientService.findAll()));
    }

    /**
     * Get a client by ID.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<ClientDTO>> getClientById(@PathVariable String id) {
        return ResponseEntity.ok(ApiResponse.success(clientService.findById(id)));
    }

    /**
     * Get a client by code.
     */
    @GetMapping("/code/{code}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<ClientDTO>> getClientByCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.success(clientService.findByCode(code)));
    }

    /**
     * Search clients by name or code.
     */
    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<List<ClientDTO>>> searchClients(@RequestParam String q) {
        return ResponseEntity.ok(ApiResponse.success(clientService.search(q)));
    }

    /**
     * Create a new client.
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<ClientDTO>> createClient(@Valid @RequestBody ClientCreateDTO dto) {
        ClientDTO created = clientService.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(created, "Client created successfully"));
    }

    /**
     * Update an existing client.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public ResponseEntity<ApiResponse<ClientDTO>> updateClient(
            @PathVariable String id,
            @Valid @RequestBody ClientUpdateDTO dto) {
        ClientDTO updated = clientService.update(id, dto);
        return ResponseEntity.ok(ApiResponse.success(updated, "Client updated successfully"));
    }

    /**
     * Delete a client.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteClient(@PathVariable String id) {
        clientService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("Client deleted successfully"));
    }

    /**
     * Get invoice report (Relevé) for a client.
     * Returns all invoices with summary totals and overall payment status.
     */
    @GetMapping("/{id}/report")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER', 'VIEWER')")
    public ResponseEntity<ApiResponse<ClientReportDTO>> getClientReport(
            @PathVariable String id,
            @RequestHeader(value = "Accept-Language", defaultValue = "en") String locale) {
        return ResponseEntity.ok(ApiResponse.success(clientReportService.generateReport(id, locale)));
    }
}
