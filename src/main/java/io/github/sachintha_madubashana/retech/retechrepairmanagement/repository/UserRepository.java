package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.User;

import java.util.Optional;

public interface UserRepository {
    Optional<User> findUser(User user);
}
