package io.lacak.kobexindoreportingservice.controller;

import io.lacak.kobexindoreportingservice.model.request.UserRequest;
import io.lacak.kobexindoreportingservice.model.response.UserResponse;
import io.lacak.kobexindoreportingservice.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @Operation(summary = "Create New User", operationId = "createUser",
        description = "Register new user")
    @PostMapping()
    public ResponseEntity<UserResponse> createUser(
        @Valid @RequestBody(required = true) UserRequest request) {
        return ResponseEntity.ok().body(userService.create(request));
    }

    @Operation(summary = "Get All User", operationId = "getAllUser",
        description = "Get all data user")
    @GetMapping()
    public ResponseEntity<List<UserResponse>> getAllUser() {
        return ResponseEntity.ok().body(userService.getAllUser());
    }

    @Operation(summary = "Get User By Id", operationId = "getUser",
        description = "Get data user by id")
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable("id") Long id) {
        return ResponseEntity.ok().body(userService.getById(id));
    }

    @Operation(summary = "Update User", operationId = "updateUser", description = "Edit data user")
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
        @Valid @RequestBody(required = true) UserRequest request, @PathVariable("id") Long id) {
        return ResponseEntity.ok().body(userService.update(request, id));
    }

    @Operation(summary = "Delete User", operationId = "deleteUser",
        description = "Delete data user")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteUser(@PathVariable("id") Long id) {
        return ResponseEntity.ok().body(userService.deleteUser(id));
    }
}
