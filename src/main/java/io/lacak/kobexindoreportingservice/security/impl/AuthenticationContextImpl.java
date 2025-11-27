package io.lacak.kobexindoreportingservice.security.impl;

import io.lacak.kobexindoreportingservice.entity.User;
import io.lacak.kobexindoreportingservice.exception.ServiceException;
import io.lacak.kobexindoreportingservice.repository.UserRepository;
import io.lacak.kobexindoreportingservice.security.AuthenticationContext;
import io.lacak.kobexindoreportingservice.security.SecurityUser;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthenticationContextImpl implements AuthenticationContext {
    private final UserRepository userRepository;
    @Override
    public User getCurrentLoggedInUser() {
        Authentication authentication = this.getAuthentication();

        if (authentication.getPrincipal().equals("anonymousUser") || !authentication.isAuthenticated()) {
            return null;
        } else {
            SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
            User user = securityUser.getUser();
            user = userRepository.findById(user.getId())
                .orElseThrow(() -> new ServiceException("User not found", ServiceException.FORBIDDEN_STATUS_CODE));
            return user;
        }

    }

    private Authentication getAuthentication() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
