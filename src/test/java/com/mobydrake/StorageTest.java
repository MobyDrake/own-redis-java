package com.mobydrake;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class StorageTest {

    private Storage storage;

    @BeforeEach
    void setUp() {
        storage = new Storage();
    }

    @Test
    void getList() {
        final String key = "myList";
        final List<String> expected = List.of("1", "2", "3", "4", "5");
        storage.putList(key, expected);
        List<String> actual = storage.getList(key);
        assertThat(actual).isEqualTo(expected);
    }

    @Test
    void getListWithIndex() {
        final String key = "myList";
        final List<String> elements = List.of("1", "2", "3", "4", "5");
        storage.putList(key, elements);
        List<String> expected = elements.subList(1, 4);
        List<String> actual = storage.getList(key, 1, 3);
        assertThat(actual).isEqualTo(expected);
    }
}