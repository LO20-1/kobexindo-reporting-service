package io.lacak.kobexindoreportingservice.security;

import io.lacak.kobexindoreportingservice.entity.User;

public interface AuthenticationContext {
    User getCurrentLoggedInUser();
}
