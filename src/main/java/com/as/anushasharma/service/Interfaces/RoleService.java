package com.as.anushasharma.service.Interfaces;

import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.payload.RoleRequestDTO;
import com.as.anushasharma.payload.RoleResponseDTO;

import java.util.List;

public interface RoleService {

    RoleResponseDTO createRole(RoleRequestDTO requestDTO) throws UserManagementException;

    List<RoleResponseDTO> getAllRoles();

    RoleResponseDTO getRoleById(Integer roleId) throws UserManagementException;

    RoleResponseDTO updateRole(Integer roleId, RoleRequestDTO requestDTO) throws UserManagementException;

    void deleteRole(Integer roleId) throws UserManagementException;
}