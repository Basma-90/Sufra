package com.sufra.menu;

import java.util.*;
import java.util.function.Predicate;
import com.sufra.common.Egp;

/**
 * The kitchen's menu. For now it is a fixed-size array searched with a loop.
 * (We will revisit this design when we reach collections.)
 */
public class Menu {
    public static final int CAPACITY = 50;

    // private final MenuItem[] items = new MenuItem[CAPACITY];
    private final Map<String, MenuItem> items = new LinkedHashMap<String, MenuItem>() {
    };

    public void add(MenuItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item is required");
        }
        if (items.size() == CAPACITY) {
            throw new IllegalStateException("Menu is full: " + CAPACITY + " items");
        }
        if (contains(item.getCode())) {
            throw new IllegalArgumentException("Duplicate item code: " + item.getCode());
        }
        items.put(item.getCode(), item);
    }

    public MenuItem find(String code) {
        return lookup(code).orElseThrow(() -> new ItemNotFoundException(code));
    }

    public boolean contains(String code) {
        return items.containsKey(code);
    }

    public int size() {
        return items.size();
    }

    public List<MenuItem> allItems() {
        return Collections.unmodifiableList(new ArrayList<>(items.values()));
    }

    public List<MenuItem> itemsIn(Category category) {
        return search(item -> item.getCategory() == category);
    }

    List<MenuItem> search(Predicate<MenuItem> filter) {
        List<MenuItem> result = new ArrayList<>();
        for (MenuItem item : items.values()) {
            if (filter.test(item)) {
                result.add(item);
            }
        }
        return Collections.unmodifiableList(result);
    }

    List<MenuItem> sortedBy(Comparator<MenuItem> order) {
        List<MenuItem> result = new ArrayList<>(items.values());
        result.sort(order);
        return Collections.unmodifiableList(result);
    }

    public Optional<MenuItem> lookup(String code) {
        return Optional.ofNullable(items.get(code));
    }

    public String priceOf(String code) {
        return lookup(code)
                .map(item -> item.getName() + ": " + Egp.format(item.getPricePiastres()))
                .orElse(code + " is not on the menu");
    }

}
