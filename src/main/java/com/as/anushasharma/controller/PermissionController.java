package com.as.anushasharma.controller;

import com.as.anushasharma.payload.PermissionResponseDTO;
import com.as.anushasharma.payload.UserManagementResponse;
import com.as.anushasharma.service.Interfaces.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    @GetMapping
    @PreAuthorize("hasAuthority('PER_VIEW_PERMISSION')")
    public ResponseEntity<UserManagementResponse<List<PermissionResponseDTO>>> getAllPermissions() {
        List<PermissionResponseDTO> permissions = permissionService.getAllPermissions();
        return ResponseEntity.ok(UserManagementResponse.successResponse("PERMISSIONS_FETCHED", permissions));
    }
}