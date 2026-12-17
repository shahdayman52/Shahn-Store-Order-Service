package com.shahn.orders;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Function;

/** Generic in-memory repository backed by a LinkedHashMap (plan.md 3.6). Owner: Roqaya. */
public class Repository<ID, T> {

    private final Function<T, ID> idOf;
    private final Map<ID, T> items = new LinkedHashMap<>();

    public Repository(Function<T, ID> idOf) {
        this.idOf = Objects.requireNonNull(idOf, "idOf must not be null");
    }

    public T save(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Item must not be null");
        }
        items.put(idOf.apply(item), item);
        return item;
    }

    public Optional<T> findById(ID id) {
        return Optional.ofNullable(items.get(id));
    }

    /** A list nobody can change, in insertion order. */
    public List<T> findAll() {
        return List.copyOf(items.values());
    }

    public boolean existsById(ID id) {
        return items.containsKey(id);
    }

    public int count() {
        return items.size();
    }
}
