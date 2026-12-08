package com.sufra.menu;

/**
 * The kitchen's menu. For now it is a fixed-size array searched with a loop.
 * (We will revisit this design when we reach collections.)
 */
public class Menu {
    public static final int CAPACITY = 50;

    private final MenuItem[] items = new MenuItem[CAPACITY];
    private int count;

    public void add(MenuItem item) {
        if (item == null) {
            throw new IllegalArgumentException("Item is required");
        }
        if (count == CAPACITY) {
            throw new IllegalStateException("Menu is full: " + CAPACITY + " items");
        }
        if (contains(item.getCode())) {
            throw new IllegalArgumentException("Duplicate item code: " + item.getCode());
        }
        items[count++] = item;
    }

    public MenuItem find(String code) {
        for (int i = 0; i < count; i++) {
            if (items[i].getCode().equals(code)) {
                return items[i];
            }
        }
        throw new ItemNotFoundException(code);
    }

    public boolean contains(String code) {
        for (int i = 0; i < count; i++) {
            if (items[i].getCode().equals(code)) {
                return true;
            }
        }
        return false;
    }

    public int size() {
        return count;
    }
}
