package ru.practicum.shareit.user.repository;

import ru.practicum.shareit.user.model.User;

public interface UserRepository {

    User create(User user);

    User update(Long id, User user);

    User find(Long id);

    void remove(Long id);
}
