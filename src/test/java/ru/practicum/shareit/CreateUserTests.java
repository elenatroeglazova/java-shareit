package ru.practicum.shareit;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.base.UserBaseTest;
import ru.practicum.shareit.user.dto.UserDto;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class CreateUserTests extends UserBaseTest {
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
}
