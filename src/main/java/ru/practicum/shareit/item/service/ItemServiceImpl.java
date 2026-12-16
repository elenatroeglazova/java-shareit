package ru.practicum.shareit.item.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.shareit.exception.NotAuthorizedException;
import ru.practicum.shareit.exception.NotFoundException;
import ru.practicum.shareit.item.dto.ItemDto;
import ru.practicum.shareit.item.mapper.ItemMapper;
import ru.practicum.shareit.item.model.Item;
import ru.practicum.shareit.item.repository.ItemRepository;
import ru.practicum.shareit.user.repository.UserRepository;

import java.util.List;
import java.util.Objects;

import static org.springframework.util.ObjectUtils.isEmpty;
import static ru.practicum.shareit.item.mapper.ItemMapper.mapToDto;

@Service
@RequiredArgsConstructor
public class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;
    private final UserRepository userRepository;

    @Override
    public ItemDto addNewItem(Long ownerId, ItemDto itemDto) {
        userRepository.find(ownerId)
                .orElseThrow(() -> new NotFoundException("Пользователь с id=" + ownerId + " не найден"));

        Item newItem = ItemMapper.mapToItem(itemDto);
        newItem.setOwnerId(ownerId);
        newItem = itemRepository.create(newItem);

        return mapToDto(newItem);
    }

    @Override
    public ItemDto update(Long ownerId, Long itemId, ItemDto itemDto) {
        Item item = ItemMapper.mapToItem(itemDto);
        Item updating = itemRepository.find(itemId)
                .orElseThrow(() -> new NotFoundException("Вещь с id=" + itemId + " не найдена"));

        if (!Objects.equals(updating.getOwnerId(), ownerId)) {
            throw new NotAuthorizedException("Пользователю с id=" + ownerId +
                    " не доступно редактирование проедмета с id=" + itemId);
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
        item = itemRepository.update(itemId, updating);
        return mapToDto(item);
    }

    @Override
    public ItemDto get(Long itemId) {
        Item item = itemRepository.find(itemId)
                .orElseThrow(() -> new NotFoundException("Вещь с id=" + itemId + " не найдена"));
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
