package com.cbs.invoice.controller;

import com.cbs.invoice.dto.ApiResponse;
import com.cbs.invoice.dto.RoleDTO;
import com.cbs.invoice.dto.UserCreateDTO;
import com.cbs.invoice.dto.UserDTO;
import com.cbs.invoice.dto.UserUpdateDTO;
import com.cbs.invoice.exception.BusinessException;
import com.cbs.invoice.exception.ErrorCode;
import com.cbs.invoice.exception.ResourceNotFoundException;
import com.cbs.invoice.mapper.RoleMapper;
import com.cbs.invoice.mapper.UserMapper;
import com.cbs.invoice.model.Role;
import com.cbs.invoice.model.User;
import com.cbs.invoice.repository.RoleRepository;
import com.cbs.invoice.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * REST controller for Admin panel operations.
 * Provides user management and system monitoring endpoints.
 * Restricted to administrators only.
 */
@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private static final String ADMIN_USERNAME = "admin";
    
    private final UserService userService;
    private final UserMapper userMapper;
    private final RoleRepository roleRepository;
    private final RoleMapper roleMapper;
    private final PasswordEncoder passwordEncoder;

    public AdminController(UserService userService, 
                          UserMapper userMapper,
                          RoleRepository roleRepository,
                          RoleMapper roleMapper,
                          PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.userMapper = userMapper;
        this.roleRepository = roleRepository;
        this.roleMapper = roleMapper;
        this.passwordEncoder = passwordEncoder;
    }

    // ==================== USER MANAGEMENT ====================

    /**
     * Get all users.
     */
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<List<UserDTO>>> getAllUsers() {
        List<UserDTO> users = userService.findAll().stream()
                .map(userMapper::toDTO)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(users));
    }

    /**
     * Get a user by ID.
     */
    @GetMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserDTO>> getUserById(@PathVariable String id) {
        User user = userService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        return ResponseEntity.ok(ApiResponse.success(userMapper.toDTO(user)));
    }

    /**
     * Create a new user.
     */
    @PostMapping("/users")
    public ResponseEntity<ApiResponse<UserDTO>> createUser(@Valid @RequestBody UserCreateDTO dto) {
        User user = userMapper.toEntity(dto);
        User created = userService.createUser(user);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(userMapper.toDTO(created), "User created successfully"));
    }

    /**
     * Update an existing user.
     */
    @PostMapping("/users/{id}")
    public ResponseEntity<ApiResponse<UserDTO>> updateUser(
            @PathVariable String id,
            @Valid @RequestBody UserUpdateDTO dto) {
        User existing = userService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        
        userMapper.updateEntity(existing, dto);
        User updated = userService.updateUser(existing);
        return ResponseEntity.ok(ApiResponse.success(userMapper.toDTO(updated), "User updated successfully"));
    }

    /**
     * Delete a user.
     * Cannot delete the admin account.
     */
    @DeleteMapping("/users/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable String id) {
        User user = userService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        
        // Prevent deletion of the admin account
        if (ADMIN_USERNAME.equals(user.getUsername())) {
            throw new BusinessException(ErrorCode.ADM_CANNOT_DELETE_ADMIN);
        }
        
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
    }

    /**
     * Toggle user enabled status.
     */
    @PutMapping("/users/{id}/toggle-enabled")
    public ResponseEntity<ApiResponse<UserDTO>> toggleUserEnabled(@PathVariable String id) {
        User user = userService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        
        user.setEnabled(!user.isEnabled());
        User updated = userService.updateUser(user);
        
        String message = updated.isEnabled() ? "User enabled successfully" : "User disabled successfully";
        return ResponseEntity.ok(ApiResponse.success(userMapper.toDTO(updated), message));
    }

    /**
     * Unlock a user account.
     */
    @PutMapping("/users/{id}/unlock")
    public ResponseEntity<ApiResponse<UserDTO>> unlockUser(@PathVariable String id) {
        User user = userService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        
        userService.unlockAccount(user.getUsername());
        
        // Reload user to get updated state
        User updated = userService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        
        return ResponseEntity.ok(ApiResponse.success(userMapper.toDTO(updated), "Account unlocked successfully"));
    }

    /**
     * Reset user password.
     */
    @PutMapping("/users/{id}/reset-password")
    public ResponseEntity<ApiResponse<Void>> resetPassword(
            @PathVariable String id,
            @RequestBody Map<String, String> request) {
        User user = userService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", id));
        
        String newPassword = request.get("newPassword");
        if (newPassword == null || newPassword.length() < 8) {
            throw new BusinessException(ErrorCode.ADM_INVALID_PASSWORD);
        }
        
        user.setPassword(passwordEncoder.encode(newPassword));
        userService.updateUser(user);
        
        return ResponseEntity.ok(ApiResponse.success("Password reset successfully"));
    }

    // ==================== ROLE MANAGEMENT ====================

    /**
     * Get all roles.
     */
    @GetMapping("/roles")
    public ResponseEntity<ApiResponse<List<RoleDTO>>> getAllRoles() {
        List<RoleDTO> roles = roleRepository.findAll().stream()
                .filter(Role::isActive)
                .map(roleMapper::toDTO)
                .toList();
        return ResponseEntity.ok(ApiResponse.success(roles));
    }

    /**
     * Get a role by code.
     */
    @GetMapping("/roles/{code}")
    public ResponseEntity<ApiResponse<RoleDTO>> getRoleByCode(@PathVariable String code) {
        Role role = roleRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "code", code));
        return ResponseEntity.ok(ApiResponse.success(roleMapper.toDTO(role)));
    }
}
