package io.github.sachintha_madubashana.retech.retechrepairmanagement.service;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.UserRepository;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate.HibernateUserRepository;
import lombok.Getter;

public class AppServices {
    @Getter(lazy = true)
    private static final AppServices instance = new AppServices();

    @Getter
    private final AuthenticationService authenticationService;

    private AppServices() {
        UserRepository userRepository = new HibernateUserRepository();
        authenticationService = new AuthenticationService(userRepository);
    }
}
