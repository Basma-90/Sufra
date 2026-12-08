package com.sufra.menu;

import com.sufra.common.Egp;

/** One dish on Sufra's menu. Price is in piastres. */
public final class MenuItem {
    private final String code;
    private final String name;
    private final long pricePiastres;
    private final Category category;

    public MenuItem(String code, String name, long pricePiastres, Category category) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Item code is required");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Item name is required");
        }
        if (pricePiastres <= 0) {
            throw new IllegalArgumentException("Price must be positive: " + pricePiastres);
        }
        if (category == null) {
            throw new IllegalArgumentException("Category is required");
        }
        this.code = code;
        this.name = name;
        this.pricePiastres = pricePiastres;
        this.category = category;
    }

    public String getCode()        { return code; }
    public String getName()        { return name; }
    public long getPricePiastres() { return pricePiastres; }
    public Category getCategory()  { return category; }

    @Override
    public String toString() {
        return code + " " + name + " " + Egp.format(pricePiastres);
    }
}
