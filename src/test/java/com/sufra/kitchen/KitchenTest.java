package com.sufra.kitchen;

import com.sufra.common.Phone;
import com.sufra.menu.Category;
import com.sufra.menu.MenuItem;
import com.sufra.order.Order;
import com.sufra.order.OrderStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Issue C acceptance tests. */
class KitchenTest {

    private static final MenuItem KOSHARY = new MenuItem("KSH-L", "Koshary, large", 8_500, Category.MAIN);

    private Kitchen kitchen;

    @BeforeEach
    void setUp() {
        kitchen = new Kitchen();
    }

    private static Order orderWithFood(String id) {
        Order order = new Order(id, new Phone("01012345678"));
        order.addLine(KOSHARY, 1);
        return order;
    }

    @Test
    void earliestPromiseIsCookedFirst() {
        kitchen.accept(orderWithFood("SF-1"), LocalTime.of(20, 30));
        kitchen.accept(orderWithFood("SF-2"), LocalTime.of(20, 10));
        kitchen.accept(orderWithFood("SF-3"), LocalTime.of(20, 20));

        assertEquals("SF-2", kitchen.next().getId());
        assertEquals("SF-3", kitchen.next().getId());
        assertEquals("SF-1", kitchen.next().getId());
    }

    @Test
    void samePromisedTimeGoesByOrderId() {
        kitchen.accept(orderWithFood("SF-9"), LocalTime.of(21, 0));
        kitchen.accept(orderWithFood("SF-4"), LocalTime.of(21, 0));

        assertEquals("SF-4", kitchen.next().getId());
    }

    @Test
    void waitingListIsInCookingOrder() {
        kitchen.accept(orderWithFood("SF-A"), LocalTime.of(20, 0));
        kitchen.accept(orderWithFood("SF-B"), LocalTime.of(20, 30));
        kitchen.accept(orderWithFood("SF-C"), LocalTime.of(20, 10));
        kitchen.accept(orderWithFood("SF-D"), LocalTime.of(20, 40));
        kitchen.accept(orderWithFood("SF-E"), LocalTime.of(20, 20));

        assertEquals(List.of("SF-A", "SF-C", "SF-E", "SF-B", "SF-D"), kitchen.waitingOrderIds());
        assertEquals(5, kitchen.waiting());
    }

    @Test
    void acceptingStartsPreparing() {
        Order order = orderWithFood("SF-1");

        kitchen.accept(order, LocalTime.of(20, 0));

        assertEquals(OrderStatus.PREPARING, order.getStatus());
    }

    @Test
    void anEmptyOrderIsRefused() {
        Order empty = new Order("SF-0", new Phone("01012345678"));

        assertThrows(IllegalStateException.class, () -> kitchen.accept(empty, LocalTime.of(20, 0)));
        assertEquals(0, kitchen.waiting());
    }

    @Test
    void anOrderCannotEnterTheKitchenTwice() {
        Order order = orderWithFood("SF-1");
        kitchen.accept(order, LocalTime.of(20, 0));

        assertThrows(IllegalStateException.class, () -> kitchen.accept(order, LocalTime.of(20, 5)));
        assertEquals(1, kitchen.waiting());
    }

    @Test
    void nextOnAnEmptyKitchenExplainsWhy() {
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> kitchen.next());

        assertEquals("No orders waiting in the kitchen", e.getMessage());
    }

    @Test
    void waitingReturnsZeroAfterAllOrdersAreCooked() {
        kitchen.accept(orderWithFood("SF-1"), LocalTime.of(20, 0));
        kitchen.accept(orderWithFood("SF-2"), LocalTime.of(20, 10));

        kitchen.next();
        kitchen.next();

        assertEquals(0, kitchen.waiting());
        assertEquals(List.of(), kitchen.waitingOrderIds());
    }

    @Test
    void removingNextOrderDoesNotAffectRemainingCookingOrder() {
        kitchen.accept(orderWithFood("SF-1"), LocalTime.of(20, 30));
        kitchen.accept(orderWithFood("SF-2"), LocalTime.of(20, 10));
        kitchen.accept(orderWithFood("SF-3"), LocalTime.of(20, 20));

        assertEquals("SF-2", kitchen.next().getId());

        assertEquals(List.of("SF-3", "SF-1"), kitchen.waitingOrderIds());
        assertEquals(2, kitchen.waiting());
    }

    @Test
    void waitingOrderIdsDoesNotModifyTheKitchenQueue() {
        kitchen.accept(orderWithFood("SF-1"), LocalTime.of(20, 30));
        kitchen.accept(orderWithFood("SF-2"), LocalTime.of(20, 10));
        kitchen.accept(orderWithFood("SF-3"), LocalTime.of(20, 20));

        List<String> firstCall = kitchen.waitingOrderIds();
        List<String> secondCall = kitchen.waitingOrderIds();

        assertEquals(List.of("SF-2", "SF-3", "SF-1"), firstCall);
        assertEquals(firstCall, secondCall);
        assertEquals(3, kitchen.waiting());
    }
}