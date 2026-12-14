package com.shahn.orders;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/** Generic in-memory repository backed by a LinkedHashMap (plan.md 3.6). Owner: Roqaya. */
public class Repository<ID, T> {

    public Repository(Function<T, ID> idOf) {
        // TODO Roqaya
    }

    public T save(T item) {
        throw new UnsupportedOperationException("TODO Roqaya");
    }

    public Optional<T> findById(ID id) {
        throw new UnsupportedOperationException("TODO Roqaya");
    }

    /** A list nobody can change, in insertion order. */
    public List<T> findAll() {
        throw new UnsupportedOperationException("TODO Roqaya");
    }

    public boolean existsById(ID id) {
        throw new UnsupportedOperationException("TODO Roqaya");
    }

    public int count() {
        throw new UnsupportedOperationException("TODO Roqaya");
    }
}
