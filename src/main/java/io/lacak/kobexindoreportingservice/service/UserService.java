package io.lacak.kobexindoreportingservice.service;

import io.lacak.kobexindoreportingservice.model.request.UserRequest;
import io.lacak.kobexindoreportingservice.model.response.UserResponse;

import java.util.List;

public interface UserService {
    UserResponse create(UserRequest request);
    UserResponse update(UserRequest request, Long id);
    List<UserResponse> getAllUser();
    UserResponse getById(Long id);
    String deleteUser(Long id);
}
