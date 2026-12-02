package com.as.anushasharma.service.Interfaces;

import com.as.anushasharma.payload.PermissionResponseDTO;

import java.util.List;

public interface PermissionService {

    List<PermissionResponseDTO> getAllPermissions();
}