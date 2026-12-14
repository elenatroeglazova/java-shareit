package ru.practicum.shareit.base;

import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import ru.practicum.shareit.user.repository.UserRepository;

public class UserBaseTest extends BaseTest {
    @Autowired
    protected UserRepository userRepository;

    @BeforeEach
    public void setUp() {
        userRepository.clear();
    }
}
