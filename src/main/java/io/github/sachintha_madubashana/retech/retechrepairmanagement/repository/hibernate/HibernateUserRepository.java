package io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.hibernate;

import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.HibernateSessionFactory;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.database.entity.UserEntity;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.model.User;
import io.github.sachintha_madubashana.retech.retechrepairmanagement.repository.UserRepository;
import org.hibernate.Session;

import java.util.Optional;

public class HibernateUserRepository implements UserRepository {
    @Override
    public Optional<User> findUser(User user) {
        try(Session session = HibernateSessionFactory.getSessionFactory().openSession()) {
            var query = session.createQuery("FROM UserEntity WHERE username = :username", UserEntity.class);
            query.setParameter("username", user.username());
            var userEntity = query.uniqueResult();
            if (userEntity != null) {
                return Optional.of(toDto(userEntity));
            }
        }
        return Optional.empty();
    }

    // Converts a user entity to the model representation.
    private User toDto(UserEntity userEntity) {
        return new User(userEntity.getUsername(), userEntity.getPassword());
    }
}
