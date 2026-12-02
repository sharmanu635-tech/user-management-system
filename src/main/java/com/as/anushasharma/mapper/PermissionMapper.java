package com.as.anushasharma.mapper;

import com.as.anushasharma.entity.Permission;
import com.as.anushasharma.payload.PermissionResponseDTO;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PermissionMapper {

    PermissionResponseDTO toResponse(Permission permission);

    List<PermissionResponseDTO> toResponseList(List<Permission> permissions);
}