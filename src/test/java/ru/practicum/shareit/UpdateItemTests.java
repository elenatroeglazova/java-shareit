package ru.practicum.shareit;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.base.ItemBaseTest;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.dto.UserDto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class UpdateItemTests extends ItemBaseTest {
    @BeforeAll
    public void createUser() throws Exception {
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
    public void prepare() throws Exception {
        itemRepository.clear();

        ItemDto itemDto = ItemDto.builder()
                .name("Куртка")
                .description("Женская, синего цвета")
                .available(true)
                .build();

        mockMvc.perform((post("/items"))
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1)
                        .content(objectMapper.writeValueAsString(itemDto)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("Успешное обновление данных вещи пользователем")
    public void updateItemSuccessTest() throws Exception {
        ItemDto newData = ItemDto.builder()
                .name("Футболка")
                .description("Женская, черного цвета")
                .available(false)
                .build();

        mockMvc.perform((patch("/items/1"))
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1)
                        .content(objectMapper.writeValueAsString(newData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Футболка"))
                .andExpect(jsonPath("$.description").value("Женская, черного цвета"))
                .andExpect(jsonPath("$.available").value(false));

        assertThat(itemRepository.findAll(1L))
                .as("Количество вещей")
                .hasSize(1);
    }

    @Test
    @DisplayName("Обновление данных вещи не владельцем")
    public void updateItemByNotOwnerTest() throws Exception {
        ItemDto newData = ItemDto.builder()
                .name("Футболка")
                .description("Женская, черного цвета")
                .available(false)
                .build();

        mockMvc.perform((patch("/items/1"))
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 2)
                        .content(objectMapper.writeValueAsString(newData)))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error")
                        .value(containsString("Пользователю с id=2 не доступно редактирование проедмета с id=1")));

        assertThat(itemRepository.findAll(1L))
                .as("Количество вещей")
                .hasSize(1);
    }

    @Test
    @DisplayName("Обновление данных не созданной ранее вещи")
    public void updateNotExistingItemTest() throws Exception {
        ItemDto newData = ItemDto.builder()
                .name("Футболка")
                .description("Женская, черного цвета")
                .available(false)
                .build();

        mockMvc.perform((patch("/items/2"))
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1)
                        .content(objectMapper.writeValueAsString(newData)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value(containsString("Вещь с id=2 не найдена")));

        assertThat(itemRepository.findAll(1L))
                .as("Количество вещей")
                .hasSize(1);
    }

    @Test
    @DisplayName("Успешное обновление наименование вещи пользователем")
    public void updateItemNameSuccessTest() throws Exception {
        ItemDto newData = ItemDto.builder()
                .name("Футболка")
                .build();

        mockMvc.perform((patch("/items/1"))
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1)
                        .content(objectMapper.writeValueAsString(newData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Футболка"))
                .andExpect(jsonPath("$.description").value("Женская, синего цвета"))
                .andExpect(jsonPath("$.available").value(true));

        assertThat(itemRepository.findAll(1L))
                .as("Количество вещей")
                .hasSize(1);
    }

    @Test
    @DisplayName("Успешное обновление описания вещи пользователем")
    public void updateItemDescriptionSuccessTest() throws Exception {
        ItemDto newData = ItemDto.builder()
                .description("Женская, черного цвета")
                .build();

        mockMvc.perform((patch("/items/1"))
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1)
                        .content(objectMapper.writeValueAsString(newData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Куртка"))
                .andExpect(jsonPath("$.description").value("Женская, черного цвета"))
                .andExpect(jsonPath("$.available").value(true));

        assertThat(itemRepository.findAll(1L))
                .as("Количество вещей")
                .hasSize(1);
    }

    @Test
    @DisplayName("Успешное обновление флага доступности для бронирования вещи пользователем")
    public void updateItemAvailabilitySuccessTest() throws Exception {
        ItemDto newData = ItemDto.builder()
                .available(false)
                .build();

        mockMvc.perform((patch("/items/1"))
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1)
                        .content(objectMapper.writeValueAsString(newData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Куртка"))
                .andExpect(jsonPath("$.description").value("Женская, синего цвета"))
                .andExpect(jsonPath("$.available").value(false));

        assertThat(itemRepository.findAll(1L))
                .as("Количество вещей")
                .hasSize(1);
    }
}
