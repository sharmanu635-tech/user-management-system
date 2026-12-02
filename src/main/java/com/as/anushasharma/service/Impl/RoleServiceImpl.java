package com.as.anushasharma.service.Impl;

import com.as.anushasharma.entity.Permission;
import com.as.anushasharma.entity.Role;
import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.mapper.RoleMapper;
import com.as.anushasharma.payload.RoleRequestDTO;
import com.as.anushasharma.payload.RoleResponseDTO;
import com.as.anushasharma.repository.PermissionRepository;
import com.as.anushasharma.repository.RoleRepository;
import com.as.anushasharma.repository.UserRepository;
import com.as.anushasharma.security.LockoutGuard;
import com.as.anushasharma.service.Interfaces.RoleService;
import com.as.anushasharma.util.GenericExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final UserRepository userRepository;
    private final LockoutGuard lockoutGuard;
    private final RoleMapper roleMapper;

    @Override
    @Transactional
    public RoleResponseDTO createRole(RoleRequestDTO requestDTO) throws UserManagementException {
        String name = requestDTO.getName().trim();

        if (roleRepository.existsByNameIgnoreCase(name)) {
            throw GenericExceptions.roleNameAlreadyExists(name);
        }

        Set<Permission> permissions = resolvePermissions(requestDTO.getPermissionCodes());

        Role role = Role.builder()
                .name(name)
                .description(requestDTO.getDescription())
                .permissions(permissions)
                .build();

        Role savedRole = roleRepository.save(role);
        return roleMapper.toResponse(savedRole);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoleResponseDTO> getAllRoles() {
        return roleMapper.toResponseList(roleRepository.findAll(Sort.by("id")));
    }

    @Override
    @Transactional(readOnly = true)
    public RoleResponseDTO getRoleById(Integer roleId) throws UserManagementException {
        Role role = findRoleOrThrow(roleId);
        return roleMapper.toResponse(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public RoleResponseDTO updateRole(Integer roleId, RoleRequestDTO requestDTO) throws UserManagementException {
        Role role = findRoleOrThrow(roleId);
        String name = requestDTO.getName().trim();

        if (roleRepository.existsByNameIgnoreCaseAndIdNot(name, roleId)) {
            throw GenericExceptions.roleNameAlreadyExists(name);
        }

        Set<Permission> permissions = resolvePermissions(requestDTO.getPermissionCodes());

        role.setName(name);
        role.setDescription(requestDTO.getDescription());
        role.getPermissions().clear();
        role.getPermissions().addAll(permissions);

        Role savedRole = roleRepository.saveAndFlush(role);

        lockoutGuard.ensureRoleManagerRemains();

        return roleMapper.toResponse(savedRole);
    }

    @Override
    @Transactional
    public void deleteRole(Integer roleId) throws UserManagementException {
        Role role = findRoleOrThrow(roleId);

        if (userRepository.existsByRoles_Id(roleId)) {
            throw GenericExceptions.roleAssignedToUsers(roleId);
        }

        roleRepository.delete(role);
    }

    private Set<Permission> resolvePermissions(List<String> permissionCodes) throws UserManagementException {
        if (permissionCodes == null || permissionCodes.isEmpty()) {
            throw GenericExceptions.roleRequiresPermission();
        }

        Set<String> codes = new LinkedHashSet<>();
        for (String code : permissionCodes) {
            codes.add(code.trim());
        }

        List<Permission> found = permissionRepository.findByCodeIn(codes);
        Set<String> foundCodes = found.stream()
                .map(Permission::getCode)
                .collect(Collectors.toSet());

        for (String code : codes) {
            if (!foundCodes.contains(code)) {
                throw GenericExceptions.permissionNotFound(code);
            }
        }

        return new HashSet<>(found);
    }

    private Role findRoleOrThrow(Integer roleId) throws UserManagementException {
        return roleRepository.findById(roleId)
                .orElseThrow(() -> GenericExceptions.roleNotFound(roleId));
    }
}