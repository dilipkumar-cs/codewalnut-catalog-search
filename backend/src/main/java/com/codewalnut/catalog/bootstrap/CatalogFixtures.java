package com.codewalnut.catalog.bootstrap;

import com.codewalnut.catalog.model.Category;
import com.codewalnut.catalog.model.Product;
import java.util.List;
import java.util.stream.IntStream;

/** Seed data from the spec: 7 explicit fixtures plus deterministic generated "Item" rows. */
public final class CatalogFixtures {

    /** The 7 explicit fixtures from the spec, used by acceptance tests A3–A7. */
    public static final List<Product> EXPLICIT = List.of(
            Product.create("FIX-001", "Alpha Drill", Category.TOOLS, 10_000, true),
            Product.create("FIX-002", "Alpha Drill", Category.TOOLS, 12_000, true),
            Product.create("FIX-003", "Alpha Driver", Category.TOOLS, 8_500, true),
            Product.create("FIX-004", "Alpha Hidden", Category.TOOLS, 5_000, false),
            Product.create("FIX-005", "A+B Adapter", Category.ELECTRONICS, 1_999, true),
            Product.create("FIX-006", "AB Adapter", Category.ELECTRONICS, 2_499, true),
            Product.create("FIX-007", "Alpha Notebook", Category.OFFICE, 799, true));

    private static final Category[] CATEGORIES = Category.values();

    private CatalogFixtures() {
    }

    /**
     * Deterministic generated rows ({@code ITEM-00001 "Item 00001"}, ...). The same index always
     * produces the same product, so the seed is reproducible. Every 20th item is inactive, so
     * the {@code active} filter matters on the full dataset too.
     */
    public static List<Product> generated(int count) {
        return IntStream.rangeClosed(1, count).mapToObj(CatalogFixtures::generatedItem).toList();
    }

    private static Product generatedItem(int index) {
        String number = String.format("%05d", index);
        return Product.create(
                "ITEM-" + number,
                "Item " + number,
                CATEGORIES[index % CATEGORIES.length],
                100 + (index * 7919L) % 99_900,
                index % 20 != 0);
    }
}
