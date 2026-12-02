package com.as.anushasharma.service.Interfaces;

import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.payload.AssignRolesRequestDTO;
import com.as.anushasharma.payload.BlockUserRequestDTO;
import com.as.anushasharma.payload.ChangeStatusRequestDTO;
import com.as.anushasharma.payload.MyProfileResponseDTO;
import com.as.anushasharma.payload.PageResponseDTO;
import com.as.anushasharma.payload.UserActivityResponseDTO;
import com.as.anushasharma.payload.UserCreateRequestDTO;
import com.as.anushasharma.payload.UserResponseDTO;
import com.as.anushasharma.payload.UserUpdateRequestDTO;

import java.util.List;

public interface UserService {

    UserResponseDTO createUser(UserCreateRequestDTO requestDTO) throws UserManagementException;

    UserResponseDTO updateUser(Integer userId, UserUpdateRequestDTO requestDTO) throws UserManagementException;

    UserResponseDTO getUserById(Integer userId) throws UserManagementException;

    MyProfileResponseDTO getCurrentUser(String email) throws UserManagementException;

    PageResponseDTO<UserResponseDTO> getAllUsers(int page, int size, String sortBy, String sortDir)
            throws UserManagementException;

    void deleteUser(Integer userId) throws UserManagementException;

    UserResponseDTO changeUserStatus(Integer userId, ChangeStatusRequestDTO requestDTO) throws UserManagementException;

    UserResponseDTO blockUser(Integer userId, BlockUserRequestDTO requestDTO, String performedBy) throws UserManagementException;

    UserResponseDTO unblockUser(Integer userId, String performedBy) throws UserManagementException;

    List<UserActivityResponseDTO> getUserActivity(Integer userId) throws UserManagementException;

    UserResponseDTO assignRoles(Integer userId, AssignRolesRequestDTO requestDTO, String performedBy)
            throws UserManagementException;
}