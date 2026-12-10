package com.koda.kodastore.product.models;

import java.util.List;

public record ProductPage(List<Product> items, Long nextCursor) {
    public ProductPage {
        items = items == null ? List.of() : List.copyOf(items);
    }

    public boolean hasMore() {
        return nextCursor != null;
    }
}
