package com.shahn.orders;

/**
 * A product on the shelf; price in long piastres. Owner: Ziad.
 */


public record Product(String sku, String name, Category category, long pricePiastres,
                      int stock) {//record is the same as a class with a private final fields

    //product validations
    public Product {
        if (sku == null || sku.isBlank()) throw new IllegalArgumentException("Sku must not be blank");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name must not be blank");
        if (category == null) throw new IllegalArgumentException("Category must not be null");
        if (pricePiastres <= 0) throw new IllegalArgumentException("Price must be positive: " + pricePiastres);
        if (stock < 0) throw new IllegalArgumentException("Stock must not be negative: " + stock);
    }


    public Product withStock(int newStock) {
        // Returns a new Product with the given stock; the constructor checks it again.
        return new Product(sku, name, category, pricePiastres, newStock);
    }
}
