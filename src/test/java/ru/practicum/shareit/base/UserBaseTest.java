package ru.practicum.shareit.base;

import org.junit.jupiter.api.BeforeEach;

public class UserBaseTest extends BaseTest {
    @BeforeEach
    public void setUp() {
        userRepository.clear();
    }
}
