package com.doomsday.core;

public enum Category {
    PLAYER("Player"), MOVEMENT("Movement"), COMBAT("Combat"), WORLD("World"), RENDER("Render"), MISC("Misc");

    private final String display;
    Category(String display) { this.display = display; }
    public String display() { return display; }
}
