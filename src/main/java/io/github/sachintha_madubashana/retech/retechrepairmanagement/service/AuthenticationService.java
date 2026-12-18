package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.common.result.Result;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.User;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.UserRepository;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.util.PasswordUtil;
import lombok.Getter;

import java.util.Optional;

public class AuthenticationService {
    private final UserRepository userRepository;

    @Getter
    private User authenticatedUser;

    public AuthenticationService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public Result<User> authenticate(User credential) {
        authenticatedUser = null;

        if (credential == null) {
            return Result.error("Credentials are Empty");
        }

        if (credential.username() == null || credential.password() == null) {
            return Result.error("Username or Password is Empty");
        }

        String username = credential.username().trim();
        String password = credential.password().trim();

        if (username.isEmpty() || password.isEmpty()) {
            return Result.error("Username or Password is Empty");
        }

        if (username.length() < 3 || password.length() < 3) {
            return Result.error("Username or Password is too short");
        }

        Optional<User> user = userRepository.findUser(new User(username, password));

        if (user.isEmpty()) {
            return Result.error("User not found");
        }

        if (!PasswordUtil.verify(password, user.get().password())) {
            return Result.error("Invalid Credentials");
        }

        User authenticated = user.get();
        authenticatedUser = new User(authenticated.username(), null);
        return Result.success("User Authenticated", authenticated);
    }
}
