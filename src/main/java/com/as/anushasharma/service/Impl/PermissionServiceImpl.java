package com.as.anushasharma.service.Impl;

import com.as.anushasharma.mapper.PermissionMapper;
import com.as.anushasharma.payload.PermissionResponseDTO;
import com.as.anushasharma.repository.PermissionRepository;
import com.as.anushasharma.service.Interfaces.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;
    private final PermissionMapper permissionMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PermissionResponseDTO> getAllPermissions() {
        return permissionMapper.toResponseList(permissionRepository.findAll(Sort.by("id")));
    }
}