package com.cbs.invoice.mapper;

import com.cbs.invoice.dto.UserCreateDTO;
import com.cbs.invoice.dto.UserDTO;
import com.cbs.invoice.dto.UserUpdateDTO;
import com.cbs.invoice.model.Role;
import com.cbs.invoice.model.User;
import com.cbs.invoice.repository.RoleRepository;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapper for converting between User entity and DTOs.
 */
@Component
public class UserMapper {

    private final RoleRepository roleRepository;

    public UserMapper(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    /**
     * Converts User entity to UserDTO.
     */
    public UserDTO toDTO(User user) {
        if (user == null) {
            return null;
        }

        Set<String> roleCodes = user.getRoles().stream()
                .map(Role::getCode)
                .collect(Collectors.toSet());

        return new UserDTO(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getFullName(),
                user.isEnabled(),
                user.isAccountNonExpired(),
                user.isAccountNonLocked(),
                user.isCredentialsNonExpired(),
                user.getLastLoginAt(),
                user.getFailedLoginAttempts(),
                roleCodes,
                user.getCreatedAt(),
                user.getCreatedBy()
        );
    }

    /**
     * Converts UserCreateDTO to User entity.
     */
    public User toEntity(UserCreateDTO dto) {
        if (dto == null) {
            return null;
        }

        User user = User.builder()
                .username(dto.username())
                .password(dto.password()) // Will be encoded by service
                .email(dto.email())
                .firstName(dto.firstName())
                .lastName(dto.lastName())
                .enabled(true)
                .accountNonExpired(true)
                .accountNonLocked(true)
                .credentialsNonExpired(true)
                .failedLoginAttempts(0)
                .roles(new HashSet<>())
                .build();

        // Add roles
        if (dto.roleCodes() != null && !dto.roleCodes().isEmpty()) {
            Set<Role> roles = dto.roleCodes().stream()
                    .map(roleRepository::findByCode)
                    .filter(java.util.Optional::isPresent)
                    .map(java.util.Optional::get)
                    .collect(Collectors.toSet());
            user.setRoles(roles);
        }

        return user;
    }

    /**
     * Updates User entity from UserUpdateDTO.
     */
    public void updateEntity(User user, UserUpdateDTO dto) {
        if (dto == null) {
            return;
        }

        if (dto.username() != null) {
            user.setUsername(dto.username());
        }
        if (dto.email() != null) {
            user.setEmail(dto.email());
        }
        if (dto.firstName() != null) {
            user.setFirstName(dto.firstName());
        }
        if (dto.lastName() != null) {
            user.setLastName(dto.lastName());
        }
        if (dto.enabled() != null) {
            user.setEnabled(dto.enabled());
        }

        // Update roles if provided
        if (dto.roleCodes() != null) {
            Set<Role> roles = dto.roleCodes().stream()
                    .map(roleRepository::findByCode)
                    .filter(java.util.Optional::isPresent)
                    .map(java.util.Optional::get)
                    .collect(Collectors.toSet());
            user.setRoles(roles);
        }
    }
}
