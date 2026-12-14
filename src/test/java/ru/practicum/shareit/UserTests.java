package ru.practicum.shareit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import ru.practicum.shareit.base.BaseTest;
import ru.practicum.shareit.user.dto.UserDto;
import ru.practicum.shareit.user.repository.UserRepository;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UserTests extends BaseTest {
    @BeforeEach
    public void setUp() {
        userRepository.clear();
    }

    @Test
    @DisplayName("Успешное создание пользователя")
    public void createUserSuccessTest() throws Exception {
        UserDto userDto = UserDto.builder()
                .email("katy@pochta.ru")
                .name("Katy")
                .build();

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("katy@pochta.ru"))
                .andExpect(jsonPath("$.name").value("Katy"));

        assertThat(userRepository.findAll())
                .as("Количество созданных пользователей")
                .hasSize(1);
    }

    @Test
    @DisplayName("Создание пользователя без указания email'а")
    public void createUserWithoutEmailTest() throws Exception {
        UserDto userDto = UserDto.builder()
                .name("Katy")
                .build();

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .characterEncoding(UTF_8)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value(containsString("Электронная почта не должна быть пустой")));

        assertThat(userRepository.findAll())
                .as("Количество созданных пользователей")
                .hasSize(0);
    }

    @Test
    @DisplayName("Создание пользователя с пустым email'ом")
    public void createUserWithBlankEmailTest() throws Exception {
        UserDto userDto = UserDto.builder()
                .email("")
                .name("Katy")
                .build();

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value(containsString("Электронная почта не должна быть пустой")));

        assertThat(userRepository.findAll())
                .as("Количество созданных пользователей")
                .hasSize(0);
    }

    @Test
    @DisplayName("Успешное создание пользователя")
    public void createUserWithoutNameTest() throws Exception {
        UserDto requested = UserDto.builder()
                .email("katy@pochta.ru")
                .build();

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(requested)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("katy@pochta.ru"))
                .andExpect(jsonPath("$.name").doesNotExist());

        assertThat(userRepository.findAll())
                .as("Количество созданных пользователей")
                .hasSize(1);
    }

    @Test
    @DisplayName("Создание пользователя с уже существующей почтой")
    public void createUserWIthExistingEmailTest() throws Exception {
        UserDto firstUser = UserDto.builder()
                .email("katy@pochta.ru")
                .name("Katy")
                .build();

        UserDto secondUser = UserDto.builder()
                .email("katy@pochta.ru")
                .name("Katya")
                .build();

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstUser)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondUser)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value(containsString("Email katy@pochta.ru уже используется")));

        assertThat(userRepository.findAll())
                .as("Количество созданных пользователей")
                .hasSize(1);
    }

    @Test
    @DisplayName("Успешное изменение данных пользователя")
    public void updateUserFullTest() throws Exception {
        UserDto created = UserDto.builder()
                .email("katy@pochta.ru")
                .name("Katy")
                .build();

        UserDto updated = UserDto.builder()
                .email("sveta@pochta.ru")
                .name("Sveta")
                .build();

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(created)))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/users/1")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("sveta@pochta.ru"))
                .andExpect(jsonPath("$.name").value("Sveta"));
    }

    @Test
    @DisplayName("Успешное изменение имени пользователя")
    public void updateUserNameTest() throws Exception {
        UserDto created = UserDto.builder()
                .email("katy@pochta.ru")
                .name("Katy")
                .build();

        UserDto updated = UserDto.builder()
                .name("Sveta")
                .build();

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(created)))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/users/1")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("katy@pochta.ru"))
                .andExpect(jsonPath("$.name").value("Sveta"));
    }

    @Test
    @DisplayName("Успешное изменение email пользователя")
    public void updateUserEmailTest() throws Exception {
        UserDto created = UserDto.builder()
                .email("katy@pochta.ru")
                .name("Katy")
                .build();

        UserDto updated = UserDto.builder()
                .email("sveta@pochta.ru")
                .build();

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(created)))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/users/1")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.email").value("sveta@pochta.ru"))
                .andExpect(jsonPath("$.name").value("Katy"));
    }

    @Test
    @DisplayName("Попытка изменения несуществующено пользователя")
    public void updateNotExistingUserTest() throws Exception {
        UserDto existing = UserDto.builder()
                .email("katy@pochta.ru")
                .name("Katy")
                .build();

        UserDto updated = UserDto.builder()
                .email("sveta@pochta.ru")
                .name("Sveta")
                .build();

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(existing)))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/users/999")
                        .contentType(APPLICATION_JSON)
                        .characterEncoding(UTF_8)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value(containsString("Пользователь с id=999 не найден")));
    }

    @Test
    @DisplayName("Попытка обновить пользователя с уже существующей почтой")
    public void updateUserWIthExistingEmailTest() throws Exception {
        UserDto firstUser = UserDto.builder()
                .email("katy@pochta.ru")
                .name("Katy")
                .build();

        UserDto secondUser = UserDto.builder()
                .email("sveta@pochta.ru")
                .name("Sveta")
                .build();

        UserDto updated = UserDto.builder()
                .email("katy@pochta.ru")
                .build();

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(firstUser)))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(secondUser)))
                .andExpect(status().isCreated());

        mockMvc.perform(patch("/users/2")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updated)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.error")
                        .value(containsString("Email katy@pochta.ru уже используется")));
    }
}
