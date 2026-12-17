package com.shahn.orders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class RepositoryTest {
    private record Item(String id, String label) {
    }

    private Repository<String, Item> repository;

    @BeforeEach
    void setup() {
        repository = new Repository<>(Item::id);
    }

    @Test
    void savedItemCanBeFoundById() {
        Item item = new Item("A", "First");
        repository.save(item);
        assertEquals(Optional.of(item), repository.findById("A"));
    }

    @Test
    void saveReturnsTheSavedItem() {
        Item item = new Item("A", "first");

        assertEquals(item, repository.save(item));
    }

    @Test
    void unknownIdGivesEmptyOptional() {
        assertEquals(Optional.empty(), repository.findById("nope"));
    }

    @Test
    void savingTheSameIdReplacesTheItem() {
        repository.save(new Item("A", "old"));
        repository.save(new Item("A", "new"));

        assertEquals(1, repository.count());
        assertEquals("new", repository.findById("A").orElseThrow().label());

    }

    @Test
    void findAllKeepsInsertionOrder() {
        Item a = new Item("A", "First");
        Item b = new Item("B", "Second");
        Item c = new Item("C", "Third");
        repository.save(a);
        repository.save(b);
        repository.save(c);
        assertEquals(List.of(a, b, c), repository.findAll());
    }

    @Test
    void findAllListCannotBeChanged() {
        repository.save(new Item("A", "First"));
        List<Item> items = repository.findAll();
        assertThrows(UnsupportedOperationException.class, () -> items.add(new Item("B", "Second")));
    }

    @Test
    void existsByIdAndCountReflectWhatWasSaved() {
        assertFalse(repository.existsById("A"));
        assertEquals(0, repository.count());

        repository.save(new Item("A", "a"));

        assertTrue(repository.existsById("A"));
        assertEquals(1, repository.count());
    }

    @Test
    void savingNullIsRejected() {
        IllegalArgumentException e =
                assertThrows(IllegalArgumentException.class, () -> repository.save(null));

        assertEquals("Item must not be null", e.getMessage());
    }
}
