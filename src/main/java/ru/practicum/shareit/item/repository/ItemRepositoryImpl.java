package ru.practicum.shareit.item.repository;

import org.springframework.stereotype.Repository;
import ru.practicum.shareit.exception.NotAuthorizedException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.utils.IdSequenceGenerator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static org.springframework.util.ObjectUtils.isEmpty;

@Repository
public class ItemRepositoryImpl implements ItemRepository {
    private final Map<Long, Item> items = new HashMap<>();

    @Override
    public Item create(Item newItem) {
        long id = IdSequenceGenerator.getNext(items.keySet());
        items.put(id, newItem.setId(id));
        return newItem;
    }

    @Override
    public Item update(Long itemId, Item item) {
        Item updating = find(itemId);

        if (!Objects.equals(updating.getOwnerId(), item.getOwnerId())) {
            throw new NotAuthorizedException("Пользователю с id=" + item.getOwnerId() +
                    " не доступно редактирование проедмета с id=" + updating.getOwnerId());
        }

        if (!isEmpty(item.getName())) {
            updating.setName(item.getName());
        }

        if (!isEmpty(item.getDescription())) {
            updating.setDescription(item.getDescription());
        }

        if (!isEmpty(item.getAvailable())) {
            updating.setAvailable(item.getAvailable());
        }

        return updating;
    }

    @Override
    public Item find(Long id) {
        return items.values().stream()
                .filter(i -> i.getId() == id)
                .findFirst()
                .orElseThrow(() -> new NotFoundException("Вещь с id=" + id + " не найдена"));
    }

    @Override
    public List<Item> findAll(Long ownerId) {
        return items.values().stream()
                .filter(i -> i.getOwnerId().equals(ownerId))
                .toList();
    }

    @Override
    public List<Item> find(String text) {
        String normalizedText = text.toLowerCase();

        if (text.isBlank()) {
            return List.of();
        }

        return items.values().stream()
                .filter(i -> (i.getName().toLowerCase().contains(normalizedText)
                        || i.getDescription().toLowerCase().contains(normalizedText))
                        && i.getAvailable())
                .toList();
    }

    @Override
    public void clear() {
        items.clear();
    }
}
