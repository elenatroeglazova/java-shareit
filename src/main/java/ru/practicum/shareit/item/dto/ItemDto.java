package ru.practicum.shareit.item.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import static com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY;

/**
 * TODO Sprint add-controllers.
 */
@Data
@Builder
@Validated
public class ItemDto {
    @JsonProperty(access = READ_ONLY)
    private long id;

    @NotBlank(message = "Должно быть указано наимениование вещи")
    private String name;

    @NotBlank(message = "У вещи лоджно быть описание")
    private String description;

    @NotNull(message = "Должно быть обозначено наличие или отсутствие вещи")
    private Boolean available;
}
