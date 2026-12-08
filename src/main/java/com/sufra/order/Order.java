package com.sufra.order;

import com.sufra.common.Phone;
import com.sufra.menu.MenuItem;

/**
 * A customer's order. Lines can be added only while it is PLACED.
 * Status moves PLACED -> PREPARING -> OUT_FOR_DELIVERY -> DELIVERED,
 * and an order can be CANCELLED only before it leaves the kitchen.
 */
public class Order {
    public static final int MAX_LINES = 10;

    private final String id;
    private final Phone customer;
    private final OrderLine[] lines = new OrderLine[MAX_LINES];
    private int lineCount;
    private OrderStatus status = OrderStatus.PLACED;

    public Order(String id, Phone customer) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Order id is required");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Customer phone is required");
        }
        this.id = id;
        this.customer = customer;
    }

    public void addLine(MenuItem item, int quantity) {
        requireStatus(OrderStatus.PLACED, "add lines");
        if (lineCount == MAX_LINES) {
            throw new IllegalStateException("An order can hold at most " + MAX_LINES + " lines");
        }
        lines[lineCount++] = new OrderLine(item, quantity);
    }

    public long subtotalPiastres() {
        long total = 0;
        for (int i = 0; i < lineCount; i++) {
            total = Math.addExact(total, lines[i].lineTotalPiastres());
        }
        return total;
    }

    public void startPreparing() {
        requireStatus(OrderStatus.PLACED, "start preparing");
        if (lineCount == 0) {
            throw new IllegalStateException("Cannot prepare an empty order");
        }
        status = OrderStatus.PREPARING;
    }

    public void dispatch() {
        requireStatus(OrderStatus.PREPARING, "dispatch");
        status = OrderStatus.OUT_FOR_DELIVERY;
    }

    public void deliver() {
        requireStatus(OrderStatus.OUT_FOR_DELIVERY, "deliver");
        status = OrderStatus.DELIVERED;
    }

    public void cancel() {
        if (status != OrderStatus.PLACED && status != OrderStatus.PREPARING) {
            throw new IllegalStateException("Cannot cancel an order that is " + status);
        }
        status = OrderStatus.CANCELLED;
    }

    private void requireStatus(OrderStatus expected, String action) {
        if (status != expected) {
            throw new IllegalStateException("Cannot " + action + " when the order is " + status);
        }
    }

    public String getId()          { return id; }
    public Phone getCustomer()     { return customer; }
    public OrderStatus getStatus() { return status; }
    public int getLineCount()      { return lineCount; }
    public boolean isEmpty()       { return lineCount == 0; }

    public OrderLine getLine(int index) {
        if (index < 0 || index >= lineCount) {
            throw new IndexOutOfBoundsException("No line at index " + index);
        }
        return lines[index];
    }
}
