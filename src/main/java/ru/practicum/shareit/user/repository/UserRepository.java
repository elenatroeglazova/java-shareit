package ru.practicum.shareit.user.repository;

import ru.practicum.shareit.user.model.User;

import java.util.Collection;
import java.util.Optional;

public interface UserRepository {

    User create(User user);

    User update(Long id, User user);

    Optional<User> find(Long id);

    Collection<User> findAll();

    void remove(Long id);

    void clear();

    boolean emailIsExisted(String email);
}
