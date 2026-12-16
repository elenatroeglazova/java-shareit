package ru.practicum.shareit.item.repository;

import ru.practicum.shareit.item.model.Item;

import java.util.List;
import java.util.Optional;

public interface ItemRepository {
    Item create(Item newItem);

    Item update(Long itemId, Item item);

    Optional<Item> find(Long id);

    List<Item> findAll(Long ownerId);

    List<Item> find(String text);

    void clear();
}
