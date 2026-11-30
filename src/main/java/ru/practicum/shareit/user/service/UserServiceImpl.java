package ru.practicum.shareit.user.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.user.mapper.UserMapper;
import ru.practicum.shareit.user.repository.UserRepository;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.model.User;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;

    @Override
    public UserDto create(UserDto userDto) {

        User user = UserMapper.mapToUser(userDto);
        user = userRepository.create(user);
        return UserMapper.mapToDto(user);
    }

    @Override
    public UserDto update(Long userId, UserDto userDto) {
        User user = UserMapper.mapToUser(userDto);
        user = userRepository.update(userId, user);
        return UserMapper.mapToDto(user);
    }

    @Override
    public UserDto getById(Long id) {
        User user = userRepository.find(id);
        return UserMapper.mapToDto(user);
    }

    @Override
    public void remove(Long id) {
        userRepository.remove(id);
    }
}
