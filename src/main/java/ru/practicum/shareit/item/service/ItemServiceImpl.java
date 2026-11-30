package ru.practicum.shareit.item.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.mapper.ItemMapper;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.user.repository.UserRepository;

import java.util.List;

import static ru.practicum.shareit.item.mapper.ItemMapper.mapToDto;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Override
    public ItemDto addNewItem(Long ownerId, ItemDto itemDto) {
        userRepository.find(ownerId);

        Item newItem = ItemMapper.mapToItem(itemDto);
        newItem.setOwnerId(ownerId);
        newItem = itemRepository.create(newItem);

        return mapToDto(newItem);
    }

    @Override
    public ItemDto update(Long ownerId, Long itemId, ItemDto itemDto) {
        Item item = ItemMapper.mapToItem(itemDto);
        item.setOwnerId(ownerId);
        item = itemRepository.update(itemId, item);
        return mapToDto(item);
    }

    @Override
    public ItemDto get(Long itemId) {
        Item item = itemRepository.find(itemId);
        return mapToDto(item);
    }

    @Override
    public List<ItemDto> getAll(Long ownerId) {
        List<Item> items = itemRepository.findAll(ownerId);
        return items.stream()
                .map(ItemMapper::mapToDto)
                .toList();
    }

    @Override
    public List<ItemDto> search(String text) {
        List<Item> items = itemRepository.find(text);
        return items.stream()
                .map(ItemMapper::mapToDto)
                .toList();
    }
}
