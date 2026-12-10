package com.sufra.menu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Issue A acceptance tests. The first four pass on today's array code too: they
 * guard the refactor.
 */
class MenuTest {

    private Menu menu;
    private MenuItem koshary;
    private MenuItem hawawshi;
    private MenuItem omAli;
    private MenuItem molokhia;

    @BeforeEach
    void setUp() {
        menu = new Menu();
        koshary = new MenuItem("KSH-L", "Koshary, large", 8_500, Category.MAIN);
        omAli = new MenuItem("OMA-1", "Om Ali", 6_500, Category.DESSERT);
        hawawshi = new MenuItem("HAW-1", "Hawawshi", 9_000, Category.MAIN);
        molokhia = new MenuItem("MLK-R", "Molokhia with rice", 12_000, Category.MAIN);
        menu.add(koshary);
        menu.add(omAli);
        menu.add(hawawshi);
        menu.add(molokhia);
    }

    // ---- Guard the refactor: these must stay green before and after ----

    @Test
    void findsADishByItsCode() {
        assertSame(hawawshi, menu.find("HAW-1"));
    }

    @Test
    void unknownCodeThrowsWithTheCode() {
        ItemNotFoundException e = assertThrows(ItemNotFoundException.class, () -> menu.find("PIZZA"));
        assertEquals("No menu item with code PIZZA", e.getMessage());
    }

    @Test
    void duplicateCodeIsRefusedAndTheMenuIsUnchanged() {
        MenuItem again = new MenuItem("KSH-L", "Koshary again", 9_000, Category.MAIN);

        assertThrows(IllegalArgumentException.class, () -> menu.add(again));
        assertEquals(4, menu.size());
        assertSame(koshary, menu.find("KSH-L"));
    }

    @Test
    void theMenuStillHoldsAtMostFiftyDishes() {
        for (int i = 5; i <= Menu.CAPACITY; i++) {
            menu.add(new MenuItem("ITEM-" + i, "Dish " + i, 1_000, Category.SIDE));
        }
        MenuItem oneTooMany = new MenuItem("EXTRA", "Extra", 1_000, Category.SIDE);

        assertThrows(IllegalStateException.class, () -> menu.add(oneTooMany));
    }

    // ---- New behaviour: red until you write it ----

    @Test
    void itemsInKeepsMenuOrder() {
        assertEquals(List.of(koshary, hawawshi, molokhia), menu.itemsIn(Category.MAIN));
    }

    @Test
    void aCategoryWithNoDishesGivesAnEmptyList() {
        assertTrue(menu.itemsIn(Category.DRINK).isEmpty());
    }

    @Test
    void allItemsAreInTheOrderTheyWereAdded() {
        assertEquals(List.of(koshary, omAli, hawawshi, molokhia), menu.allItems());
    }

    @Test
    void theReturnedListCannotChangeTheMenu() {
        List<MenuItem> mains = menu.itemsIn(Category.MAIN);

        assertThrows(UnsupportedOperationException.class, () -> mains.add(omAli));
        assertFalse(menu.itemsIn(Category.MAIN).contains(omAli));
    }

    @Test
    void allItemsCannotBeModified() {
        List<MenuItem> items = menu.allItems();

        assertThrows(
                UnsupportedOperationException.class,
                () -> items.add(new MenuItem("DRK-1", "Water", 500, Category.DRINK)));
    }

    @Test
    void addingAnItemUpdatesTheMenu() {
        MenuItem water = new MenuItem("DRK-1", "Water", 500, Category.DRINK);

        menu.add(water);

        assertEquals(5, menu.size());
        assertTrue(menu.contains("DRK-1"));
        assertSame(water, menu.find("DRK-1"));
        assertEquals(water, menu.allItems().get(4));
    }

    @Test
    void nullCategoryReturnsAnEmptyList() {
        assertTrue(menu.itemsIn(null).isEmpty());
    }

}