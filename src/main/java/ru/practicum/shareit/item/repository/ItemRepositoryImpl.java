package ru.practicum.shareit.item.repository;

import org.springframework.stereotype.Repository;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.utils.IdSequenceGenerator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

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
        return items.put(itemId, item);
    }

    @Override
    public Optional<Item> find(Long id) {
        Item item = items.get(id);
        return item == null
                ? Optional.empty()
                : Optional.of(item);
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
