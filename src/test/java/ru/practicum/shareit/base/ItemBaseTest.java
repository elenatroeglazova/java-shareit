package ru.practicum.shareit.base;

import org.springframework.beans.factory.annotation.Autowired;
import ru.practicum.shareit.item.repository.ItemRepository;

public class ItemBaseTest extends BaseTest {
    @Autowired
    protected ItemRepository itemRepository;
}
