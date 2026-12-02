package com.as.anushasharma.config;

import com.as.anushasharma.entity.Address;
import com.as.anushasharma.entity.ContactInfo;
import com.as.anushasharma.entity.Permission;
import com.as.anushasharma.entity.Role;
import com.as.anushasharma.entity.User;
import com.as.anushasharma.entity.UserDetail;
import com.as.anushasharma.enums.UserStatusEnums;
import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.repository.AddressRepository;
import com.as.anushasharma.repository.ContactInfoRepository;
import com.as.anushasharma.repository.PermissionRepository;
import com.as.anushasharma.repository.RoleRepository;
import com.as.anushasharma.repository.UserDetailRepository;
import com.as.anushasharma.repository.UserRepository;
import com.as.anushasharma.util.Constants;
import com.as.anushasharma.util.PasswordPolicyValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Slf4j
@Component
@Order(2)
@RequiredArgsConstructor
public class InitialSetupRunner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final AddressRepository addressRepository;
    private final ContactInfoRepository contactInfoRepository;
    private final UserDetailRepository userDetailRepository;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicyValidator passwordPolicyValidator;
    private final SecurityProperties securityProperties;

    @Value("${app.initial-admin.role-name}")
    private String roleName;

    @Value("${app.initial-admin.email}")
    private String email;

    @Value("${app.initial-admin.password}")
    private String password;

    @Value("${app.initial-admin.first-name}")
    private String firstName;

    @Value("${app.initial-admin.last-name}")
    private String lastName;

    @Value("${app.initial-admin.location}")
    private String location;

    @Value("${app.initial-admin.phone-number}")
    private String phoneNumber;

    @Override
    @Transactional
    public void run(String... args) {
        List<String> codes = securityProperties.getRoleManagementPermissions();
        if (codes == null || codes.isEmpty()) {
            throw new IllegalStateException(
                    "app.security.role-management-permissions must contain at least one permission code");
        }

        List<Permission> allPermissions = permissionRepository.findAll();

        Set<String> knownCodes = allPermissions.stream()
                .map(Permission::getCode)
                .collect(Collectors.toSet());
        for (String code : codes) {
            if (!knownCodes.contains(code)) {
                throw new IllegalStateException(
                        "app.security.role-management-permissions contains unknown permission code: " + code);
            }
        }

        List<Integer> managers = userRepository.findUserIdsHoldingAllPermissions(
                UserStatusEnums.ACTIVE, codes, codes.size());

        if (!managers.isEmpty()) {
            log.info("An active user with role-management permissions already exists. Initial setup skipped.");
            return;
        }

        Role role = roleRepository.findByNameIgnoreCase(roleName)
                .orElseGet(() -> Role.builder()
                        .name(roleName)
                        .description("Role with all permissions, created at startup")
                        .build());
        role.getPermissions().clear();
        role.getPermissions().addAll(allPermissions);
        Role savedRole = roleRepository.save(role);

        Optional<User> existingUser = userRepository.findByEmail(email);

        if (existingUser.isPresent()) {
            User user = existingUser.get();
            user.getRoles().add(savedRole);
            user.setStatus(UserStatusEnums.ACTIVE);
            user.setRemainingLoginAttempts(Constants.MAX_FAILED_LOGIN_ATTEMPTS);
            user.setLockedAt(null);
            userRepository.save(user);
            log.warn("User {} already existed. Role {} was assigned and the account was activated.",
                    email, savedRole.getName());
            return;
        }

        try {
            passwordPolicyValidator.enforce(password, email);
        } catch (UserManagementException e) {
            throw new IllegalStateException(
                    "app.initial-admin.password does not satisfy the password policy: " + e.getMessage(), e);
        }

        Address address = addressRepository.save(Address.builder()
                .permanentLocation(location)
                .build());

        ContactInfo contactInfo = contactInfoRepository.save(ContactInfo.builder()
                .phoneNumber(phoneNumber)
                .build());

        UserDetail userDetail = userDetailRepository.save(UserDetail.builder()
                .firstName(firstName)
                .lastName(lastName)
                .address(address)
                .contactInfo(contactInfo)
                .build());

        Set<Role> roles = new HashSet<>();
        roles.add(savedRole);

        User user = User.builder()
                .email(email)
                .password(passwordEncoder.encode(password))
                .status(UserStatusEnums.ACTIVE)
                .userDetail(userDetail)
                .roles(roles)
                .build();
        userRepository.save(user);

        log.info("Initial user {} created with role {}.", email, savedRole.getName());
    }
}