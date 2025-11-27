package io.lacak.kobexindoreportingservice.service.impl;

import io.lacak.kobexindoreportingservice.entity.GroupAccess;
import io.lacak.kobexindoreportingservice.entity.User;
import io.lacak.kobexindoreportingservice.exception.ServiceException;
import io.lacak.kobexindoreportingservice.model.request.UserRequest;
import io.lacak.kobexindoreportingservice.model.response.UserResponse;
import io.lacak.kobexindoreportingservice.repository.GroupAccessRepository;
import io.lacak.kobexindoreportingservice.repository.UserRepository;
import io.lacak.kobexindoreportingservice.security.AuthenticationContext;
import io.lacak.kobexindoreportingservice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final GroupAccessRepository groupAccessRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationContext authContext;

    @Override
    public UserResponse create(UserRequest request) {
        this.isAdminUser();

        Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
        if (userOptional.isPresent())
            throw new ServiceException("Email already exist.",
                ServiceException.BAD_REQUEST_STATUS_CODE);

        User user = new User();
        BeanUtils.copyProperties(request, user);
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        Optional<GroupAccess> groupAccessOptional =
            groupAccessRepository.findById(request.getGroupAccessId());
        if (!groupAccessOptional.isPresent())
            throw new ServiceException("Group Access Not Found",
                ServiceException.NOT_FOUND_STATUS_CODE);

        user.setGroupAccess(groupAccessOptional.get());

        return this.convertToResponse(userRepository.save(user));
    }

    @Override
    public UserResponse update(UserRequest request, Long id) {
        this.isAdminUser();

        Optional<User> user = userRepository.findById(id);
        if (!user.isPresent())
            throw new ServiceException("User Not Found", ServiceException.NOT_FOUND_STATUS_CODE);

        User userEntity = user.get();
        userEntity.setName(request.getName());

        if (!userEntity.getEmail().equalsIgnoreCase(request.getEmail())) {
            Optional<User> userOptional = userRepository.findByEmail(request.getEmail());
            if (userOptional.isPresent())
                throw new ServiceException("Email already exist.",
                    ServiceException.BAD_REQUEST_STATUS_CODE);

            userEntity.setEmail(request.getEmail());
        }
        userEntity.setPassword(passwordEncoder.encode(request.getPassword()));

        Optional<GroupAccess> groupAccessOptional =
            groupAccessRepository.findById(request.getGroupAccessId());
        if (!groupAccessOptional.isPresent())
            throw new ServiceException("Group Access Not Found",
                ServiceException.NOT_FOUND_STATUS_CODE);

        userEntity.setGroupAccess(groupAccessOptional.get());

        return this.convertToResponse(userRepository.save(userEntity));
    }

    @Override
    public List<UserResponse> getAllUser() {
        this.isAdminUser();

        List<User> userList = userRepository.findAll();
        return userList.stream().map(u -> {
            return this.convertToResponse(u);
        }).collect(Collectors.toList());
    }

    @Override
    public UserResponse getById(Long id) {
        this.isAdminUser();

        Optional<User> user = userRepository.findById(id);
        if (!user.isPresent())
            throw new ServiceException("User Not Found", ServiceException.NOT_FOUND_STATUS_CODE);

        return this.convertToResponse(user.get());
    }

    @Override
    public String deleteUser(Long id) {
        this.isAdminUser();

        Optional<User> user = userRepository.findById(id);
        if (!user.isPresent())
            throw new ServiceException("User Not Found", ServiceException.NOT_FOUND_STATUS_CODE);

        userRepository.deleteUser(id);

        return "Success delete user!";
    }

    private void isAdminUser() {
        User currentUser = authContext.getCurrentLoggedInUser();
        if (!currentUser.getGroupAccess().getName().equalsIgnoreCase("ADMIN"))
            throw new ServiceException("User cannot access.",
                ServiceException.FORBIDDEN_STATUS_CODE);
    }

    private UserResponse convertToResponse(User user) {
        UserResponse response = new UserResponse();
        BeanUtils.copyProperties(user, response);
        response.setGroupAccess(user.getGroupAccess().getName());

        return response;
    }
}
