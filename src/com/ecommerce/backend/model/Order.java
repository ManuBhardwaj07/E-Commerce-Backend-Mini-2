package com.ecommerce.backend.model;

import java.util.List;

public class Order {
    private final int id;
    private final List<CartItem> items;
    private final double total;
    private final String orderedAt;

    public Order(int id, List<CartItem> items, double total, String orderedAt) {
        this.id = id;
        this.items = items;
        this.total = total;
        this.orderedAt = orderedAt;
    }

    public int getId() {
        return id;
    }

    public List<CartItem> getItems() {
        return items;
    }

    public double getTotal() {
        return total;
    }

    public String getOrderedAt() {
        return orderedAt;
    }
}
