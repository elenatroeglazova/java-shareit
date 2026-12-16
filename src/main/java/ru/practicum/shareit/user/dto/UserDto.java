package ru.practicum.shareit.user.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;
import org.springframework.validation.annotation.Validated;

import static com.fasterxml.jackson.annotation.JsonProperty.Access.READ_ONLY;

@Data
@Builder
@Validated
public class UserDto {
    @JsonProperty(access = READ_ONLY)
    private long id;
    private String name;

    @NotBlank(message = "Электронная почта не должна быть пустой")
    @Email(message = "Email имеет некорректный формат")
    private String email;
}
