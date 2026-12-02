package com.as.anushasharma.controller;

import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.payload.AssignRolesRequestDTO;
import com.as.anushasharma.payload.BlockUserRequestDTO;
import com.as.anushasharma.payload.ChangeStatusRequestDTO;
import com.as.anushasharma.payload.MyProfileResponseDTO;
import com.as.anushasharma.payload.PageResponseDTO;
import com.as.anushasharma.payload.UserActivityResponseDTO;
import com.as.anushasharma.payload.UserCreateRequestDTO;
import com.as.anushasharma.payload.UserManagementResponse;
import com.as.anushasharma.payload.UserResponseDTO;
import com.as.anushasharma.payload.UserUpdateRequestDTO;
import com.as.anushasharma.service.Interfaces.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserManagementResponse<MyProfileResponseDTO>> getMyProfile(
            Authentication authentication) throws UserManagementException {
        MyProfileResponseDTO profile = userService.getCurrentUser(authentication.getName());
        return ResponseEntity.ok(UserManagementResponse.successResponse("USER_PROFILE_FETCHED", profile));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('PER_CREATE_USER')")
    public ResponseEntity<UserManagementResponse<UserResponseDTO>> createUser(
            @Valid @RequestBody UserCreateRequestDTO requestDTO) throws UserManagementException {
        UserResponseDTO created = userService.createUser(requestDTO);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(UserManagementResponse.successResponse("USER_CREATED", created));
    }

    @PutMapping("/{userId}")
    @PreAuthorize("hasAuthority('PER_UPDATE_USER')")
    public ResponseEntity<UserManagementResponse<UserResponseDTO>> updateUser(
            @PathVariable Integer userId,
            @Valid @RequestBody UserUpdateRequestDTO requestDTO) throws UserManagementException {
        UserResponseDTO updated = userService.updateUser(userId, requestDTO);
        return ResponseEntity.ok(UserManagementResponse.successResponse("USER_UPDATED", updated));
    }

    @GetMapping("/{userId}")
    @PreAuthorize("hasAuthority('PER_VIEW_USER') or @userSecurity.isSelf(#userId, authentication)")
    public ResponseEntity<UserManagementResponse<UserResponseDTO>> getUserById(
            @PathVariable Integer userId) throws UserManagementException {
        UserResponseDTO user = userService.getUserById(userId);
        return ResponseEntity.ok(UserManagementResponse.successResponse("USER_FETCHED", user));
    }

    @GetMapping
    @PreAuthorize("hasAuthority('PER_LIST_USERS')")
    public ResponseEntity<UserManagementResponse<PageResponseDTO<UserResponseDTO>>> getAllUsers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "userId") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) throws UserManagementException {
        PageResponseDTO<UserResponseDTO> users = userService.getAllUsers(page, size, sortBy, sortDir);
        return ResponseEntity.ok(UserManagementResponse.successResponse("USERS_FETCHED", users));
    }

    @DeleteMapping("/{userId}")
    @PreAuthorize("hasAuthority('PER_DELETE_USER')")
    public ResponseEntity<UserManagementResponse<Void>> deleteUser(
            @PathVariable Integer userId) throws UserManagementException {
        userService.deleteUser(userId);
        return ResponseEntity.ok(UserManagementResponse.successResponse("USER_DELETED", null));
    }

    @PatchMapping("/{userId}/status")
    @PreAuthorize("hasAuthority('PER_CHANGE_USER_STATUS')")
    public ResponseEntity<UserManagementResponse<UserResponseDTO>> changeUserStatus(
            @PathVariable Integer userId,
            @Valid @RequestBody ChangeStatusRequestDTO requestDTO) throws UserManagementException {
        UserResponseDTO updated = userService.changeUserStatus(userId, requestDTO);
        return ResponseEntity.ok(UserManagementResponse.successResponse("USER_STATUS_CHANGED", updated));
    }

    @PostMapping("/{userId}/block")
    @PreAuthorize("hasAuthority('PER_BLOCK_USER')")
    public ResponseEntity<UserManagementResponse<UserResponseDTO>> blockUser(
            @PathVariable Integer userId,
            @Valid @RequestBody BlockUserRequestDTO requestDTO,
            Authentication authentication) throws UserManagementException {
        UserResponseDTO blocked = userService.blockUser(userId, requestDTO, authentication.getName());
        return ResponseEntity.ok(UserManagementResponse.successResponse("USER_BLOCKED", blocked));
    }

    @PostMapping("/{userId}/unblock")
    @PreAuthorize("hasAuthority('PER_UNBLOCK_USER')")
    public ResponseEntity<UserManagementResponse<UserResponseDTO>> unblockUser(
            @PathVariable Integer userId,
            Authentication authentication) throws UserManagementException {
        UserResponseDTO unblocked = userService.unblockUser(userId, authentication.getName());
        return ResponseEntity.ok(UserManagementResponse.successResponse("USER_UNBLOCKED", unblocked));
    }

    @GetMapping("/{userId}/activity")
    @PreAuthorize("hasAuthority('PER_VIEW_USER_ACTIVITY')")
    public ResponseEntity<UserManagementResponse<List<UserActivityResponseDTO>>> getUserActivity(
            @PathVariable Integer userId) throws UserManagementException {
        List<UserActivityResponseDTO> activity = userService.getUserActivity(userId);
        return ResponseEntity.ok(UserManagementResponse.successResponse("USER_ACTIVITY_FETCHED", activity));
    }

    @PutMapping("/{userId}/roles")
    @PreAuthorize("hasAuthority('PER_ASSIGN_USER_ROLES')")
    public ResponseEntity<UserManagementResponse<UserResponseDTO>> assignRoles(
            @PathVariable Integer userId,
            @Valid @RequestBody AssignRolesRequestDTO requestDTO,
            Authentication authentication) throws UserManagementException {
        UserResponseDTO updated = userService.assignRoles(userId, requestDTO, authentication.getName());
        return ResponseEntity.ok(UserManagementResponse.successResponse("USER_ROLES_ASSIGNED", updated));
    }
}