package com.sufra.order;

import com.sufra.menu.MenuItem;

/** One line of an order: a dish and how many. */
public final class OrderLine {
    public static final int MAX_QUANTITY = 20;

    private final MenuItem item;
    private final int quantity;

    public OrderLine(MenuItem item, int quantity) {
        if (item == null) {
            throw new IllegalArgumentException("Item is required");
        }
        if (quantity < 1 || quantity > MAX_QUANTITY) {
            throw new IllegalArgumentException("Quantity must be 1 to " + MAX_QUANTITY + ": " + quantity);
        }
        this.item = item;
        this.quantity = quantity;
    }

    public MenuItem getItem() { return item; }
    public int getQuantity()  { return quantity; }

    public long lineTotalPiastres() {
        return Math.multiplyExact(item.getPricePiastres(), quantity);
    }
}
