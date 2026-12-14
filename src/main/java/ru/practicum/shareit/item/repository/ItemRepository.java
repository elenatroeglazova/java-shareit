package ru.practicum.shareit.item.repository;

import ru.practicum.shareit.item.model.Item;

import java.util.List;

public interface ItemRepository {
    Item create(Item newItem);

    Item update(Long itemId, Item item);

    Item find(Long id);

    List<Item> findAll(Long ownerId);

    List<Item> find(String text);

    void clear();
}
