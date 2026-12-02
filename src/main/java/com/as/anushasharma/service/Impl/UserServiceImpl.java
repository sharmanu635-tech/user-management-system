package com.as.anushasharma.service.Impl;

import com.as.anushasharma.entity.Address;
import com.as.anushasharma.entity.ContactInfo;
import com.as.anushasharma.entity.PasswordResetToken;
import com.as.anushasharma.entity.Role;
import com.as.anushasharma.entity.User;
import com.as.anushasharma.entity.UserActivity;
import com.as.anushasharma.entity.UserDetail;
import com.as.anushasharma.enums.UserActivityAction;
import com.as.anushasharma.enums.UserStatusEnums;
import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.mapper.UserActivityMapper;
import com.as.anushasharma.mapper.UserMapper;
import com.as.anushasharma.payload.AssignRolesRequestDTO;
import com.as.anushasharma.payload.BlockUserRequestDTO;
import com.as.anushasharma.payload.ChangeStatusRequestDTO;
import com.as.anushasharma.payload.MyProfileResponseDTO;
import com.as.anushasharma.payload.PageResponseDTO;
import com.as.anushasharma.payload.UserActivityResponseDTO;
import com.as.anushasharma.payload.UserCreateRequestDTO;
import com.as.anushasharma.payload.UserResponseDTO;
import com.as.anushasharma.payload.UserUpdateRequestDTO;
import com.as.anushasharma.repository.AddressRepository;
import com.as.anushasharma.repository.ContactInfoRepository;
import com.as.anushasharma.repository.PasswordResetTokenRepository;
import com.as.anushasharma.repository.PermissionRepository;
import com.as.anushasharma.repository.RoleRepository;
import com.as.anushasharma.repository.UserActivityRepository;
import com.as.anushasharma.repository.UserDetailRepository;
import com.as.anushasharma.repository.UserRepository;
import com.as.anushasharma.security.LockoutGuard;
import com.as.anushasharma.service.Interfaces.EmailService;
import com.as.anushasharma.service.Interfaces.UserService;
import com.as.anushasharma.util.Constants;
import com.as.anushasharma.util.GenericExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private static final Map<String, String> SORTABLE_FIELDS = Map.of(
            "userId", "userId",
            "email", "email",
            "status", "status",
            "firstName", "userDetail.firstName",
            "lastName", "userDetail.lastName"
    );

    private final UserRepository userRepository;
    private final UserDetailRepository userDetailRepository;
    private final AddressRepository addressRepository;
    private final ContactInfoRepository contactInfoRepository;
    private final UserActivityRepository userActivityRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final LockoutGuard lockoutGuard;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final UserMapper userMapper;
    private final UserActivityMapper userActivityMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserResponseDTO createUser(UserCreateRequestDTO requestDTO) throws UserManagementException {
        if (userRepository.existsByEmail(requestDTO.getEmail())) {
            throw GenericExceptions.emailAlreadyExists(requestDTO.getEmail());
        }

        if (requestDTO.getSecondaryEmail() != null
                && requestDTO.getSecondaryEmail().equalsIgnoreCase(requestDTO.getEmail())) {
            throw GenericExceptions.secondaryEmailSameAsPrimary(requestDTO.getSecondaryEmail());
        }

        if (contactInfoRepository.existsByPhoneNumber(requestDTO.getPhoneNumber())) {
            throw GenericExceptions.phoneNumberAlreadyExists(requestDTO.getPhoneNumber());
        }

        if (requestDTO.getMobileNumber() != null
                && contactInfoRepository.existsByMobileNumber(requestDTO.getMobileNumber())) {
            throw GenericExceptions.mobileNumberAlreadyExists(requestDTO.getMobileNumber());
        }

        List<Role> roles = resolveRoles(requestDTO.getRoleIds());

        Address savedAddress = addressRepository.save(userMapper.toAddress(requestDTO));
        ContactInfo savedContactInfo = contactInfoRepository.save(userMapper.toContactInfo(requestDTO));

        UserDetail userDetail = userMapper.toUserDetail(requestDTO);
        userDetail.setAddress(savedAddress);
        userDetail.setContactInfo(savedContactInfo);
        UserDetail savedUserDetail = userDetailRepository.save(userDetail);

        User user = User.builder()
                .email(requestDTO.getEmail())
                .password(passwordEncoder.encode(UUID.randomUUID().toString()))
                .status(UserStatusEnums.ACTIVE)
                .userDetail(savedUserDetail)
                .roles(new HashSet<>(roles))
                .build();
        User savedUser = userRepository.save(user);

        String token = UUID.randomUUID().toString();
        PasswordResetToken setupToken = PasswordResetToken.builder()
                .token(token)
                .user(savedUser)
                .expiresAt(LocalDateTime.now().plusMinutes(Constants.PASSWORD_SETUP_TOKEN_EXPIRY_MINUTES))
                .used(false)
                .build();
        passwordResetTokenRepository.save(setupToken);

        UserResponseDTO response = userMapper.toResponse(savedUser);

        emailService.sendAccountSetupEmail(savedUser.getEmail(), requestDTO.getFirstName(), token,
                Constants.PASSWORD_SETUP_TOKEN_EXPIRY_MINUTES);

        return response;
    }

    @Override
    @Transactional
    public UserResponseDTO updateUser(Integer userId, UserUpdateRequestDTO requestDTO) throws UserManagementException {
        User user = findUserOrThrow(userId);

        if (user.getStatus() == UserStatusEnums.DELETED) {
            throw GenericExceptions.cannotUpdateDeletedUser(userId);
        }

        UserDetail userDetail = user.getUserDetail();
        if (userDetail == null) {
            throw GenericExceptions.userDetailNotFound(userId);
        }

        Address address = userDetail.getAddress();
        if (address == null) {
            throw GenericExceptions.addressNotFound(userId);
        }

        ContactInfo contactInfo = userDetail.getContactInfo();
        if (contactInfo == null) {
            throw GenericExceptions.contactInfoNotFound(userId);
        }

        if (requestDTO.getSecondaryEmail() != null
                && requestDTO.getSecondaryEmail().equalsIgnoreCase(user.getEmail())) {
            throw GenericExceptions.secondaryEmailSameAsPrimary(requestDTO.getSecondaryEmail());
        }

        if (contactInfoRepository.existsByPhoneNumberAndContactInfoIdNot(
                requestDTO.getPhoneNumber(), contactInfo.getContactInfoId())) {
            throw GenericExceptions.phoneNumberAlreadyExists(requestDTO.getPhoneNumber());
        }

        if (requestDTO.getMobileNumber() != null
                && contactInfoRepository.existsByMobileNumberAndContactInfoIdNot(
                requestDTO.getMobileNumber(), contactInfo.getContactInfoId())) {
            throw GenericExceptions.mobileNumberAlreadyExists(requestDTO.getMobileNumber());
        }

        userMapper.updateUserDetail(requestDTO, userDetail);
        userMapper.updateAddress(requestDTO, address);
        userMapper.updateContactInfo(requestDTO, contactInfo);

        addressRepository.save(address);
        contactInfoRepository.save(contactInfo);
        userDetailRepository.save(userDetail);

        User updatedUser = userRepository.save(user);
        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getUserById(Integer userId) throws UserManagementException {
        User user = findUserOrThrow(userId);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public MyProfileResponseDTO getCurrentUser(String email) throws UserManagementException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> GenericExceptions.userNotFound(email));

        List<String> permissions = permissionRepository.findPermissionCodesByUserEmail(email)
                .stream()
                .sorted()
                .toList();

        return MyProfileResponseDTO.builder()
                .user(userMapper.toResponse(user))
                .permissions(permissions)
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponseDTO<UserResponseDTO> getAllUsers(int page, int size, String sortBy, String sortDir)
            throws UserManagementException {

        if (page < 0 || size <= 0 || size > Constants.MAX_PAGE_SIZE) {
            throw GenericExceptions.invalidPagination(page, size);
        }

        String entitySortField = SORTABLE_FIELDS.get(sortBy);
        if (entitySortField == null) {
            throw GenericExceptions.invalidSortField(sortBy, String.join(", ", SORTABLE_FIELDS.keySet()));
        }

        Sort.Direction direction;
        try {
            direction = Sort.Direction.fromString(sortDir);
        } catch (IllegalArgumentException e) {
            throw GenericExceptions.invalidSortDirection(sortDir);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, entitySortField));
        Page<User> userPage = userRepository.findAll(pageable);

        return PageResponseDTO.<UserResponseDTO>builder()
                .content(userMapper.toResponseList(userPage.getContent()))
                .page(userPage.getNumber())
                .size(userPage.getSize())
                .totalElements(userPage.getTotalElements())
                .totalPages(userPage.getTotalPages())
                .last(userPage.isLast())
                .sortBy(sortBy)
                .sortDir(direction.name())
                .build();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Integer userId) throws UserManagementException {
        User user = findUserOrThrow(userId);

        if (user.getStatus() == UserStatusEnums.DELETED) {
            throw GenericExceptions.userAlreadyDeleted(userId);
        }

        user.setStatus(UserStatusEnums.DELETED);
        userRepository.saveAndFlush(user);

        lockoutGuard.ensureRoleManagerRemains();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserResponseDTO changeUserStatus(Integer userId, ChangeStatusRequestDTO requestDTO) throws UserManagementException {
        User user = findUserOrThrow(userId);

        if (user.getStatus() == UserStatusEnums.DELETED) {
            throw GenericExceptions.cannotChangeStatusOfDeletedUser(userId);
        }

        if (user.getStatus() == requestDTO.getStatus()) {
            throw GenericExceptions.statusAlreadySet(requestDTO.getStatus());
        }

        user.setStatus(requestDTO.getStatus());
        User updatedUser = userRepository.saveAndFlush(user);

        if (requestDTO.getStatus() != UserStatusEnums.ACTIVE) {
            lockoutGuard.ensureRoleManagerRemains();
        }

        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserResponseDTO blockUser(Integer userId, BlockUserRequestDTO requestDTO, String performedBy)
            throws UserManagementException {
        User user = findUserOrThrow(userId);

        if (user.getStatus() == UserStatusEnums.DELETED) {
            throw GenericExceptions.cannotBlockDeletedUser(userId);
        }

        if (user.getStatus() == UserStatusEnums.SUSPENDED) {
            throw GenericExceptions.userAlreadyBlocked(userId);
        }

        user.setStatus(UserStatusEnums.SUSPENDED);
        User updatedUser = userRepository.saveAndFlush(user);

        lockoutGuard.ensureRoleManagerRemains();

        UserActivity activity = UserActivity.builder()
                .user(updatedUser)
                .action(UserActivityAction.BLOCKED)
                .reason(requestDTO.getReason())
                .performedBy(performedBy)
                .performedAt(LocalDateTime.now())
                .build();
        userActivityRepository.save(activity);

        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional
    public UserResponseDTO unblockUser(Integer userId, String performedBy) throws UserManagementException {
        User user = findUserOrThrow(userId);

        if (user.getStatus() == UserStatusEnums.DELETED) {
            throw GenericExceptions.cannotUnblockDeletedUser(userId);
        }

        if (user.getStatus() != UserStatusEnums.SUSPENDED) {
            throw GenericExceptions.userAlreadyActive(userId);
        }

        user.setStatus(UserStatusEnums.ACTIVE);
        user.setRemainingLoginAttempts(Constants.MAX_FAILED_LOGIN_ATTEMPTS);
        user.setLockedAt(null);
        User updatedUser = userRepository.save(user);

        UserActivity activity = UserActivity.builder()
                .user(updatedUser)
                .action(UserActivityAction.UNBLOCKED)
                .reason(null)
                .performedBy(performedBy)
                .performedAt(LocalDateTime.now())
                .build();
        userActivityRepository.save(activity);

        return userMapper.toResponse(updatedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserActivityResponseDTO> getUserActivity(Integer userId) throws UserManagementException {
        findUserOrThrow(userId);

        return userActivityMapper.toResponseList(
                userActivityRepository.findByUser_UserIdOrderByPerformedAtDesc(userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UserResponseDTO assignRoles(Integer userId, AssignRolesRequestDTO requestDTO, String performedBy)
            throws UserManagementException {
        User user = findUserOrThrow(userId);

        // nobody can change their own roles, not even an admin
        if (performedBy != null && performedBy.equalsIgnoreCase(user.getEmail())) {
            throw GenericExceptions.cannotChangeOwnRoles();
        }

        if (user.getStatus() == UserStatusEnums.DELETED) {
            throw GenericExceptions.cannotAssignRolesToDeletedUser(userId);
        }

        List<Role> roles = resolveRoles(requestDTO.getRoleIds());

        // replace the user's roles with the given list
        user.getRoles().clear();
        user.getRoles().addAll(roles);
        User updatedUser = userRepository.saveAndFlush(user);

        // if this removed the role-management permissions from the last manager, roll it back
        lockoutGuard.ensureRoleManagerRemains();

        String roleNames = roles.stream()
                .map(Role::getName)
                .sorted()
                .collect(Collectors.joining(", "));

        UserActivity activity = UserActivity.builder()
                .user(updatedUser)
                .action(UserActivityAction.ROLE_ASSIGNED)
                .reason("Roles assigned: " + roleNames)
                .performedBy(performedBy)
                .performedAt(LocalDateTime.now())
                .build();
        userActivityRepository.save(activity);

        return userMapper.toResponse(updatedUser);
    }

    private List<Role> resolveRoles(List<Integer> requestedIds) throws UserManagementException {
        Set<Integer> roleIds = new LinkedHashSet<>();
        if (requestedIds != null) {
            roleIds.addAll(requestedIds);
        }

        if (roleIds.isEmpty()) {
            throw GenericExceptions.userRequiresRole();
        }

        List<Role> roles = roleRepository.findAllById(roleIds);
        Set<Integer> foundIds = roles.stream()
                .map(Role::getId)
                .collect(Collectors.toSet());

        for (Integer roleId : roleIds) {
            if (!foundIds.contains(roleId)) {
                throw GenericExceptions.roleNotFound(roleId);
            }
        }
        return roles;
    }

    private User findUserOrThrow(Integer userId) throws UserManagementException {
        if (userId == null || userId <= 0) {
            throw GenericExceptions.invalidUserId(userId);
        }
        return userRepository.findById(userId)
                .orElseThrow(() -> GenericExceptions.userNotFound(userId));
    }
}