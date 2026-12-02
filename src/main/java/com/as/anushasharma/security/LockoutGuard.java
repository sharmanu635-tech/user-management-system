package com.as.anushasharma.security;

import com.as.anushasharma.config.SecurityProperties;
import com.as.anushasharma.enums.UserStatusEnums;
import com.as.anushasharma.exception.UserManagementException;
import com.as.anushasharma.repository.UserRepository;
import com.as.anushasharma.util.GenericExceptions;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class LockoutGuard {

    private final UserRepository userRepository;
    private final SecurityProperties securityProperties;

    public void ensureRoleManagerRemains() throws UserManagementException {
        List<String> codes = securityProperties.getRoleManagementPermissions();

        if (codes == null || codes.isEmpty()) {
            return;
        }

        List<Integer> managers = userRepository.findUserIdsHoldingAllPermissions(
                UserStatusEnums.ACTIVE, codes, codes.size());

        if (managers.isEmpty()) {
            throw GenericExceptions.roleManagerRequired();
        }
    }
}