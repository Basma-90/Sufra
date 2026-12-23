package com.sufra.menu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Issue G, part 1: "maybe there is no such dish" becomes part of the type. */
class MenuLookupTest {

    private Menu menu;
    private MenuItem omAli;

    @BeforeEach
    void setUp() {
        menu = new Menu();
        omAli = new MenuItem("OMA-1", "Om Ali", 6_500, Category.DESSERT);
        menu.add(omAli);
    }

    @Test
    void lookupFindsADish() {
        assertEquals(Optional.of(omAli), menu.lookup("OMA-1"));
    }

    @Test
    void lookupOfAnUnknownCodeIsEmptyNotNull() {
        assertTrue(menu.lookup("PIZZA").isEmpty());
    }

    @Test
    void lookupOfNullIsEmptyToo() {
        assertTrue(menu.lookup(null).isEmpty());
    }

    @Test
    void findStillThrowsForCallersThatNeedTheDish() {
        ItemNotFoundException e = assertThrows(ItemNotFoundException.class, () -> menu.find("PIZZA"));
        assertEquals("No menu item with code PIZZA", e.getMessage());
    }

    @Test
    void priceOfGivesTheNameAndPriceWhenTheDishExists() {
        assertEquals("Om Ali: EGP 65.00", menu.priceOf("OMA-1"));
        assertEquals("PIZZA is not on the menu", menu.priceOf("PIZZA"));
    }
}