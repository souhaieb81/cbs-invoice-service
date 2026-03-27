package com.cbs.invoice.mapper;

import com.cbs.invoice.dto.RoleDTO;
import com.cbs.invoice.model.Role;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Manual mapper for Role entity and DTOs.
 */
@Component
public class RoleMapper {

    /**
     * Converts a Role entity to RoleDTO.
     *
     * @param role the entity to convert
     * @return the converted DTO
     */
    public RoleDTO toDTO(Role role) {
        if (role == null) {
            return null;
        }

        return new RoleDTO(
                role.getId(),
                role.getCode(),
                role.getNameEn(),
                role.getNameFr(),
                role.getDescriptionEn(),
                role.getDescriptionFr(),
                role.isActive()
        );
    }

    /**
     * Converts a list of Role entities to a list of RoleDTOs.
     *
     * @param roles the entities to convert
     * @return the converted DTOs
     */
    public List<RoleDTO> toDTOList(List<Role> roles) {
        if (roles == null) {
            return List.of();
        }

        return roles.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
}
