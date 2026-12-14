package com.sufra.kitchen;

import com.sufra.order.Order;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public class Kitchen {

    private final PriorityQueue<Ticket> queue = new PriorityQueue<>(
            Comparator.comparing(Ticket::promisedBy)
                    .thenComparing(ticket -> ticket.order().getId())
    );

    public void accept(Order order, LocalTime promisedBy) {
        order.startPreparing();
        queue.add(new Ticket(order, promisedBy));
    }

    public Order next() {
        if (queue.isEmpty()) {
            throw new IllegalStateException("No orders waiting in the kitchen");
        }

        return queue.remove().order();
    }

    public int waiting() {
        return queue.size();
    }

    public List<String> waitingOrderIds() {
        PriorityQueue<Ticket> copy = new PriorityQueue<>(queue);

        List<String> ids = new ArrayList<>();

        while (!copy.isEmpty()) {
            ids.add(copy.remove().order().getId());
        }

        return ids;
    }
}