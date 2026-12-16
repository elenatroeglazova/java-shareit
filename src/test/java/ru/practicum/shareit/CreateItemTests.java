package ru.practicum.shareit;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.base.ItemBaseTest;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.dto.UserDto;

import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class CreateItemTests extends ItemBaseTest {
    @BeforeAll
    public void prepare() throws Exception {
        userRepository.clear();

        UserDto userDto = UserDto.builder()
                .email("katy@pochta.ru")
                .name("Katy")
                .build();

        mockMvc.perform(post("/users")
                        .contentType(APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userDto)))
                .andExpect(status().isCreated());
    }

    @BeforeEach
    public void clearItemRepo() {
        itemRepository.clear();
    }

    @Test
    @DisplayName("Успешное добавление вещи пользователем")
    public void createItemSuccessTest() throws Exception {
        ItemDto itemDto = ItemDto.builder()
                .name("Куртка")
                .description("Женская, синего цвета")
                .available(true)
                .build();

        mockMvc.perform((post("/items"))
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1)
                        .content(objectMapper.writeValueAsString(itemDto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Куртка"))
                .andExpect(jsonPath("$.description").value("Женская, синего цвета"))
                .andExpect(jsonPath("$.available").value(true));

        assertThat(itemRepository.findAll(1L))
                .as("Количество добавленных вещей")
                .hasSize(1);
    }

    @Test
    @DisplayName("Попытка добавления вещи несуществующим пользователем")
    public void createItemByNotExistingUserTest() throws Exception {
        ItemDto itemDto = ItemDto.builder()
                .name("Куртка")
                .description("Женская, синего цвета")
                .available(true)
                .build();

        mockMvc.perform(post("/items")
                        .contentType(APPLICATION_JSON)
                        .characterEncoding(UTF_8)
                        .header("X-Sharer-User-Id", 2)
                        .content(objectMapper.writeValueAsString(itemDto)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value(containsString("Пользователь с id=2 не найден")));

        assertThat(itemRepository.findAll(1L))
                .as("Количество добавленных вещей")
                .hasSize(0);
    }

    @Test
    @DisplayName("Попытка добавления вещи без заголовка с id владельца")
    public void createItemWithoutOwnerIdHeaderTest() throws Exception {
        ItemDto itemDto = ItemDto.builder()
                .name("Куртка")
                .description("Женская, синего цвета")
                .available(true)
                .build();

        mockMvc.perform(post("/items")
                        .contentType(APPLICATION_JSON)
                        .characterEncoding(UTF_8)
                        .content(objectMapper.writeValueAsString(itemDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value(containsString("Required request header 'X-Sharer-User-Id' " +
                                "for method parameter type Long is not present")));

        assertThat(itemRepository.findAll(1L))
                .as("Количество добавленных вещей")
                .hasSize(0);
    }

    @Test
    @DisplayName("Добавление вещи без наименования")
    public void createItemWithoutNameTest() throws Exception {
        ItemDto itemDto = ItemDto.builder()
                .description("Женская, синего цвета")
                .available(true)
                .build();

        mockMvc.perform((post("/items"))
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1)
                        .content(objectMapper.writeValueAsString(itemDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value(containsString("Должно быть указано наимениование вещи")));

        assertThat(itemRepository.findAll(1L))
                .as("Количество добавленных вещей")
                .hasSize(0);
    }

    @Test
    @DisplayName("Добавление вещи без описания")
    public void createItemWithoutDescriptionTest() throws Exception {
        ItemDto itemDto = ItemDto.builder()
                .name("Куртка")
                .available(true)
                .build();

        mockMvc.perform((post("/items"))
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1)
                        .content(objectMapper.writeValueAsString(itemDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value(containsString("У вещи лоджно быть описание")));

        assertThat(itemRepository.findAll(1L))
                .as("Количество добавленных вещей")
                .hasSize(0);
    }

    @Test
    @DisplayName("Добавление вещи без флага доступности")
    public void createItemWithoutAvailabilityFlagTest() throws Exception {
        ItemDto itemDto = ItemDto.builder()
                .name("Куртка")
                .description("Женская, синего цвета")
                .build();

        mockMvc.perform((post("/items"))
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1)
                        .content(objectMapper.writeValueAsString(itemDto)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error")
                        .value(containsString("Должно быть обозначено наличие или отсутствие вещи")));

        assertThat(itemRepository.findAll(1L))
                .as("Количество добавленных вещей")
                .hasSize(0);
    }
}
