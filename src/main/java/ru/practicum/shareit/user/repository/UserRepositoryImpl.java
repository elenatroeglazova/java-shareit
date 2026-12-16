package ru.practicum.shareit.user.repository;

import org.springframework.stereotype.Repository;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.utils.IdSequenceGenerator;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class UserRepositoryImpl implements UserRepository {
    private final Map<Long, User> users = new HashMap<>();

    @Override
    public User create(User user) {
        long id = IdSequenceGenerator.getNext(users.keySet());
        users.put(id, user.setId(id));
        return user;
    }

    @Override
    public User update(Long id, User user) {
        return users.put(id, user);
    }

    @Override
    public Optional<User> find(Long id) {
        User user = users.get(id);
        return user == null
                ? Optional.empty()
                : Optional.of(user);
    }

    @Override
    public Collection<User> findAll() {
        return users.values();
    }

    @Override
    public void remove(Long id) {
        users.remove(id);
    }

    @Override
    public void clear() {
        users.clear();
    }

    @Override
    public boolean emailIsExisted(String email) {
        return users.values().stream()
                .anyMatch(v -> v.getEmail().equals(email));
    }
}
