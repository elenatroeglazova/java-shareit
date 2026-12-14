package ru.practicum.shareit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.base.UserBaseTest;
import ru.practicum.shareit.user.dto.UserDto;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UpdateUserTests extends UserBaseTest {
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
