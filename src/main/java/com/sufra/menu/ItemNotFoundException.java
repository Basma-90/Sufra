package com.sufra.menu;

public class ItemNotFoundException extends RuntimeException {
    private final String code;

    public ItemNotFoundException(String code) {
        super("No menu item with code " + code);
        this.code = code;
    }

    public String getCode() {
        return code;
    }
}
