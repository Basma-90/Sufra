package com.sufra.menu;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Comparator;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Issue F, part 1: one search method instead of one method per question. */
class MenuSearchTest {

    private Menu menu;
    private MenuItem koshary;
    private MenuItem omAli;
    private MenuItem hawawshi;
    private MenuItem sobia;

    @BeforeEach
    void setUp() {
        menu = new Menu();
        koshary = new MenuItem("KSH-L", "Koshary, large", 8_500, Category.MAIN);
        omAli = new MenuItem("OMA-1", "Om Ali", 6_500, Category.DESSERT);
        hawawshi = new MenuItem("HAW-1", "Hawawshi", 9_000, Category.MAIN);
        sobia = new MenuItem("SOB-1", "Sobia", 3_000, Category.DRINK);
        menu.add(koshary);
        menu.add(omAli);
        menu.add(hawawshi);
        menu.add(sobia);
    }

    @Test
    void searchKeepsTheDishesThatMatchInMenuOrder() {
        assertEquals(List.of(omAli, sobia), menu.search(item -> item.getPricePiastres() < 7_000));
    }

    @Test
    void searchWithNoMatchGivesAnEmptyList() {
        assertTrue(menu.search(item -> item.getPricePiastres() > 50_000).isEmpty());
    }

    @Test
    void theResultIsReadOnly() {
        List<MenuItem> all = menu.search(item -> true);

        assertThrows(UnsupportedOperationException.class, () -> all.add(koshary));
    }

    @Test
    void sortedByUsesTheRuleItIsGivenAndLeavesTheMenuAlone() {
        assertEquals(List.of(sobia, omAli, koshary, hawawshi),
                menu.sortedBy(Comparator.comparing(MenuItem::getPricePiastres)));
        assertEquals(List.of(koshary, omAli, hawawshi, sobia), menu.allItems());
    }
}