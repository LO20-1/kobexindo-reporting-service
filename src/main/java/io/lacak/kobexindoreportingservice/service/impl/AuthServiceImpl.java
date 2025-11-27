package io.lacak.kobexindoreportingservice.service.impl;

import io.lacak.kobexindoreportingservice.entity.User;
import io.lacak.kobexindoreportingservice.exception.ServiceException;
import io.lacak.kobexindoreportingservice.model.request.AuthRequest;
import io.lacak.kobexindoreportingservice.model.response.JWTResponse;
import io.lacak.kobexindoreportingservice.repository.UserRepository;
import io.lacak.kobexindoreportingservice.security.SecurityUser;
import io.lacak.kobexindoreportingservice.service.AuthService;
import io.lacak.kobexindoreportingservice.util.JWTUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class AuthServiceImpl implements AuthService {
    private final JWTUtils jwtUtils;
    private final AuthenticationManager authenticationManager;


    @Override
    public JWTResponse getToken(AuthRequest request) {
        String token;
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));
        } catch (DisabledException | BadCredentialsException | LockedException e) {
            log.error("Error When Authenticate User With Message : " + e.getMessage());
            throw new ServiceException("Error When Authenticate User", ServiceException.BAD_REQUEST_STATUS_CODE);
        }

        SecurityUser securityUser = (SecurityUser) authentication.getPrincipal();
        User user = securityUser.getUser();

        token = jwtUtils.generateToken(user);
        JWTResponse data = JWTResponse.builder().accessToken(token).build();
        return data;

    }
}
