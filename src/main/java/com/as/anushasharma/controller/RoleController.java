package com.as.anushasharma.controller;

import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.payload.RoleRequestDTO;
import com.as.anushasharma.payload.RoleResponseDTO;
import com.as.anushasharma.payload.UserManagementResponse;
import com.as.anushasharma.service.Interfaces.RoleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @PostMapping
    @PreAuthorize("hasAuthority('PER_CREATE_ROLE')")
    public ResponseEntity<UserManagementResponse<RoleResponseDTO>> createRole(
            @Valid @RequestBody RoleRequestDTO requestDTO) throws UserManagementException {
        RoleResponseDTO created = roleService.createRole(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UserManagementResponse.successResponse("ROLE_CREATED", created));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PER_VIEW_ROLE')")
    public ResponseEntity<UserManagementResponse<List<RoleResponseDTO>>> getAllRoles() {
        List<RoleResponseDTO> roles = roleService.getAllRoles();
        return ResponseEntity.ok(UserManagementResponse.successResponse("ROLES_FETCHED", roles));
    }

    @GetMapping("/{roleId}")
    @PreAuthorize("hasAuthority('PER_VIEW_ROLE')")
    public ResponseEntity<UserManagementResponse<RoleResponseDTO>> getRoleById(
            @PathVariable Integer roleId) throws UserManagementException {
        RoleResponseDTO role = roleService.getRoleById(roleId);
        return ResponseEntity.ok(UserManagementResponse.successResponse("ROLE_FETCHED", role));
    }

    @PutMapping("/{roleId}")
    @PreAuthorize("hasAuthority('PER_UPDATE_ROLE')")
    public ResponseEntity<UserManagementResponse<RoleResponseDTO>> updateRole(
            @PathVariable Integer roleId,
            @Valid @RequestBody RoleRequestDTO requestDTO) throws UserManagementException {
        RoleResponseDTO updated = roleService.updateRole(roleId, requestDTO);
        return ResponseEntity.ok(UserManagementResponse.successResponse("ROLE_UPDATED", updated));
    }

    @DeleteMapping("/{roleId}")
    @PreAuthorize("hasAuthority('PER_DELETE_ROLE')")
    public ResponseEntity<UserManagementResponse<Void>> deleteRole(
            @PathVariable Integer roleId) throws UserManagementException {
        roleService.deleteRole(roleId);
        return ResponseEntity.ok(UserManagementResponse.successResponse("ROLE_DELETED", null));
    }
}