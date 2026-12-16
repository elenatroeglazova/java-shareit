package ru.practicum.shareit.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.DuplicatedDataException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.mapper.UserMapper;
import ru.practicum.shareit.user.model.User;
import ru.practicum.shareit.user.repository.UserRepository;

import static org.springframework.util.ObjectUtils.isEmpty;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public UserDto create(UserDto userDto) {
        User user = UserMapper.mapToUser(userDto);
        String email = user.getEmail();

        if (userRepository.emailIsExisted(email)) {
            throw new DuplicatedDataException("Email " + email + " уже используется");
        }

        user = userRepository.create(user);
        return UserMapper.mapToDto(user);
    }

    @Override
    public UserDto update(Long userId, UserDto userDto) {
        User user = UserMapper.mapToUser(userDto);
        String email = user.getEmail();

        if (userRepository.emailIsExisted(email)) {
            throw new DuplicatedDataException("Email " + email + " уже используется");
        }

        User updating = userRepository.find(userId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id=" + userId + " не найден"));

        if (!isEmpty(email)) {
            updating.setEmail(user.getEmail());
        }

        if (!isEmpty(user.getName())) {
            updating.setName(user.getName());
        }

        user = userRepository.update(userId, updating);
        return UserMapper.mapToDto(user);
    }

    @Override
    public UserDto getById(Long id) {
        User user = userRepository.find(id)
                .orElseThrow(() -> new NotFoundException("Пользователь с id=" + id + " не найден"));
        return UserMapper.mapToDto(user);
    }

    @Override
    public void remove(Long id) {
        userRepository.remove(id);
    }
}
