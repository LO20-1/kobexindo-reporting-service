package io.lacak.kobexindoreportingservice.service;

import io.lacak.kobexindoreportingservice.model.request.AuthRequest;
import io.lacak.kobexindoreportingservice.model.response.JWTResponse;

public interface AuthService {
    JWTResponse getToken(AuthRequest request);
}
