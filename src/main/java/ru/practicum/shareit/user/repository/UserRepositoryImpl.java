package ru.practicum.shareit.user.repository;

import org.springframework.stereotype.Repository;
import ru.practicum.shareit.exception.DuplicatedDataException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.utils.IdSequenceGenerator;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.springframework.util.ObjectUtils.isEmpty;

@Repository
public class UserRepositoryImpl implements UserRepository {
    private final Map<Long, User> users = new HashMap<>();

    @Override
    public User create(User user) {
        confirmEmailDuplicate(user.getEmail());

        long id = IdSequenceGenerator.getNext(users.keySet());
        users.put(id, user.setId(id));
        return user;
    }

    @Override
    public User update(Long id, User user) {
        confirmEmailDuplicate(user.getEmail());
        User updating = find(id);

        if (!isEmpty(user.getEmail())) {
            updating.setEmail(user.getEmail());
        }

        if (!isEmpty(user.getName())) {
            updating.setName(user.getName());
        }
        return updating;
    }

    @Override
    public User find(Long id) {
        return users.values().stream()
                .filter(u -> u.getId() == id)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Пользователь с id=" + id + " не найден"));
    }

    @Override
    public Collection<User> findAll() {
        return users.values();
    }

    @Override
    public void remove(Long id) {
        users.values().removeIf(u -> u.getId() == id);
    }

    @Override
    public void clear() {
        users.clear();
    }

    private void confirmEmailDuplicate(String email) {
        boolean existed = users.values().stream()
                .anyMatch(v -> v.getEmail().equals(email));

        if (existed) {
            throw new DuplicatedDataException("Email " + email + " уже используется");
        }
    }
}
