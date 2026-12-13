package ru.practicum.shareit.user.repository;

import ru.practicum.shareit.user.model.User;

import java.util.Collection;

public interface UserRepository {

    User create(User user);

    User update(Long id, User user);

    User find(Long id);

    Collection<User> findAll();

    void remove(Long id);

    void clear();
}
