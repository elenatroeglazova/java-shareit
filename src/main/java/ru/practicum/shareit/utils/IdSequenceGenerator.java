package ru.practicum.shareit.utils;

import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.stream.LongStream;

import static lombok.AccessLevel.PRIVATE;

@NoArgsConstructor(access = PRIVATE)
public class IdSequenceGenerator {
    public static Long getNext(Set<Long> idsSet) {
        long current = LongStream.iterate(1, idsSet::contains, i -> i + 1)
                .max()
                .orElse(0);
        return ++current;
    }
}
