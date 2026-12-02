package com.as.anushasharma.mapper;

import com.as.anushasharma.entity.Permission;
import com.as.anushasharma.entity.Role;
import com.as.anushasharma.payload.PermissionResponseDTO;
import com.as.anushasharma.payload.RoleResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.Comparator;
import java.util.List;
import java.util.Set;

@Mapper(componentModel = "spring")
public interface RoleMapper {

    @Mapping(target = "permissions", source = "permissions", qualifiedByName = "sortedPermissions")
    RoleResponseDTO toResponse(Role role);

    List<RoleResponseDTO> toResponseList(List<Role> roles);

    PermissionResponseDTO toPermissionResponse(Permission permission);

    @Named("sortedPermissions")
    default List<PermissionResponseDTO> sortedPermissions(Set<Permission> permissions) {
        if (permissions == null) {
            return List.of();
        }
        return permissions.stream()
                .sorted(Comparator.comparing(Permission::getCode))
                .map(this::toPermissionResponse)
                .toList();
    }
}