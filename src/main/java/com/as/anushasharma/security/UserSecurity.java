package com.as.anushasharma.security;

import com.as.anushasharma.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

@Component("userSecurity")
@RequiredArgsConstructor
public class UserSecurity {

    private final UserRepository userRepository;

    public boolean isSelf(Integer userId, Authentication authentication) {
        if (authentication == null || userId == null) {
            return false;
        }
        return userRepository.findByEmail(authentication.getName())
                .map(user -> user.getUserId().equals(userId))
                .orElse(false);
    }
}