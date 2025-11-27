package io.lacak.kobexindoreportingservice.controller;

import io.lacak.kobexindoreportingservice.model.request.AuthRequest;
import io.lacak.kobexindoreportingservice.model.response.JWTResponse;
import io.lacak.kobexindoreportingservice.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;
    @Operation(summary = "Login user", operationId = "authUser", description = "Generate token from login")
    @PostMapping("/login")
    public ResponseEntity<JWTResponse> generateToken(@RequestBody AuthRequest authRequest){
        return ResponseEntity.ok().body(authService.getToken(authRequest));
    }
}
