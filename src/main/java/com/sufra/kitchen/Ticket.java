package com.sufra.kitchen;

import com.sufra.order.Order;
import java.time.LocalTime;

public record Ticket(Order order, LocalTime promisedBy) {

    public Ticket {
        if (order == null) {
            throw new IllegalArgumentException("Order is required");
        }

        if (promisedBy == null) {
            throw new IllegalArgumentException("Promised time is required");
        }
    }
}