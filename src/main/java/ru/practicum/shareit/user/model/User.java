package ru.practicum.shareit.user.model;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * TODO Sprint add-controllers.
 */

@Data
@Builder
@Accessors(chain = true)
public class User {
    private long id;
    private String name;
    private String email;
}
