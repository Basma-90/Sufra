package com.sufra.order;

import com.sufra.common.Phone;
import com.sufra.menu.MenuItem;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A customer's order. Lines can be added only while it is PLACED.
 * Status moves PLACED -> PREPARING -> OUT_FOR_DELIVERY -> DELIVERED,
 * and an order can be CANCELLED only before it leaves the kitchen.
 */
public class Order {
    public static final int MAX_LINES = 10;

    private final String id;
    private final Phone customer;
    private final List<OrderLine> lines = new ArrayList<>(MAX_LINES);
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
        if (lines.size() == MAX_LINES) {
            throw new IllegalStateException("An order can hold at most " + MAX_LINES + " lines");
        }
        // if item exists in the order, we just increase its quantity
        for(int i=0; i<lines.size(); i++){
            OrderLine line = lines.get(i);
            if(line.getItem().equals(item)){
                int newQuantity = line.getQuantity() + quantity;
                if(newQuantity > OrderLine.MAX_QUANTITY){
                    throw new IllegalArgumentException("Total quantity for item " + item.getName() + " exceeds maximum of " + OrderLine.MAX_QUANTITY);
                }
                lines.set(i, new OrderLine(item, newQuantity));
                return;
            }
        }
        lines.add(new OrderLine(item, quantity));
    }

    public long subtotalPiastres() {
        long total = 0;
        for (OrderLine line : lines) {
            total = Math.addExact(total, line.lineTotalPiastres());
        }
        return total;
    }

    public void startPreparing() {
        requireStatus(OrderStatus.PLACED, "start preparing");
        if (lines.isEmpty()) {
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
    public int getLineCount()      { return lines.size(); }
    public boolean isEmpty()       { return lines.isEmpty(); }

    public OrderLine getLine(int index) {
        if (index < 0 || index >= lines.size()) {
            throw new IndexOutOfBoundsException("No line at index " + index);
        }
        return lines.get(index);
    }

    public List<OrderLine> getLines(){
        return  Collections.unmodifiableList(lines);
    }
}
