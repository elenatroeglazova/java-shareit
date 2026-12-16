package ru.practicum.shareit.item.model;

import lombok.Builder;
import lombok.Data;
import lombok.experimental.Accessors;

/**
 * TODO Sprint add-controllers.
 */

@Data
@Builder
@Accessors(chain = true)
public class Item {
    private long id;
    private String name;
    private String description;
    private Boolean available;
    private Long ownerId;
}
