package ru.practicum.shareit;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.practicum.shareit.base.ItemBaseTest;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.user.dto.UserDto;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.collection.IsCollectionWithSize.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

public class FindItemTests extends ItemBaseTest {
    @BeforeAll
    public void prepare() throws Exception {
        userRepository.clear();
        itemRepository.clear();

        UserDto userDto;
        ItemDto itemDto;

        for (int i = 1; i < 3; i++) {
            userDto = UserDto.builder()
                    .email("katy" + i + "@pochta.ru")
                    .name("Katy" + i)
                    .build();

            mockMvc.perform(post("/users")
                            .contentType(APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(userDto)))
                    .andExpect(status().isCreated());

            for (int j = 1; j < 3; j++) {
                itemDto = ItemDto.builder()
                        .name("Куртка_" + i + j)
                        .description("Женская, синего цвета (" + i + j + ")")
                        .available(j == 1)
                        .build();

                mockMvc.perform((post("/items"))
                                .contentType(APPLICATION_JSON)
                                .header("X-Sharer-User-Id", i)
                                .content(objectMapper.writeValueAsString(itemDto)))
                        .andExpect(status().isCreated());
            }
        }

        assertThat(itemRepository.findAll(1L))
                .as("Количество добавленных вещей пользователя Katy1")
                .hasSize(2);
        assertThat(itemRepository.findAll(2L))
                .as("Количество добавленных вещей пользователя Katy2")
                .hasSize(2);
    }

    @Test
    @DisplayName("Просмотр списка вещей владельцем")
    public void getAllItemsByOwnerTest() throws Exception {
        mockMvc.perform(get("/items")
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Куртка_11"))
                .andExpect(jsonPath("$[0].description").value("Женская, синего цвета (11)"))
                .andExpect(jsonPath("$[0].available").value(true))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Куртка_12"))
                .andExpect(jsonPath("$[1].description").value("Женская, синего цвета (12)"))
                .andExpect(jsonPath("$[1].available").value(false));

        mockMvc.perform(get("/items")
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 3))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    @DisplayName("Просмотр вещи по id")
    public void getItemByItemIdTest() throws Exception {
        mockMvc.perform(get("/items/3")
                        .contentType(APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(3))
                .andExpect(jsonPath("$.name").value("Куртка_21"))
                .andExpect(jsonPath("$.description").value("Женская, синего цвета (21)"))
                .andExpect(jsonPath("$.available").value(true));
    }

    @Test
    @DisplayName("Попытка найти несущствующую вещь по id")
    public void getNotExistingItemByItemIdTest() throws Exception {
        mockMvc.perform(get("/items/5")
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error")
                        .value(containsString("Вещь с id=5 не найдена")));
    }

    @Test
    @DisplayName("Поиск вещи по тексту в наименовании и описании")
    public void searchItemTest() throws Exception {
        mockMvc.perform(get("/items/search?text=Куртка")
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Куртка_11"))
                .andExpect(jsonPath("$[0].description").value("Женская, синего цвета (11)"))
                .andExpect(jsonPath("$[0].available").value(true))
                .andExpect(jsonPath("$[1].id").value(3))
                .andExpect(jsonPath("$[1].name").value("Куртка_21"))
                .andExpect(jsonPath("$[1].description").value("Женская, синего цвета (21)"))
                .andExpect(jsonPath("$[1].available").value(true));

        mockMvc.perform(get("/items/search?text=Синего цвета")
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Куртка_11"))
                .andExpect(jsonPath("$[0].description").value("Женская, синего цвета (11)"))
                .andExpect(jsonPath("$[0].available").value(true))
                .andExpect(jsonPath("$[1].id").value(3))
                .andExpect(jsonPath("$[1].name").value("Куртка_21"))
                .andExpect(jsonPath("$[1].description").value("Женская, синего цвета (21)"))
                .andExpect(jsonPath("$[1].available").value(true));

        mockMvc.perform(get("/items/search?text=LJLIdmg")
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        mockMvc.perform(get("/items/search?text=")
                        .contentType(APPLICATION_JSON)
                        .header("X-Sharer-User-Id", 1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }
}
