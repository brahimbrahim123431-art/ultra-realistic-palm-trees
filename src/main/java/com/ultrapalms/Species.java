package com.ultrapalms;

public enum Species {
    DATE("date", 2),
    COCONUT("coconut", 3);

    public final String id;
    public final int youngHeight;

    Species(String id, int youngHeight) {
        this.id = id;
        this.youngHeight = youngHeight;
    }
}
