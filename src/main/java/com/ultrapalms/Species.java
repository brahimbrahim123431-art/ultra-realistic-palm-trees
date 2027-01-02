package com.ultrapalms;

public enum Species {
    DATE("date", 2, 3),
    COCONUT("coconut", 3, 4),
    DOUM("doum", 2, 2),
    BISMARCK("bismarck", 2, 2),
    FOXTAIL("foxtail", 2, 2),
    SPINDLE("spindle", 2, 2),
    WINDMILL("windmill", 3, 2),
    LICUALA("licuala", 1, 1),
    PAUROTIS("paurotis", 2, 2),
    COPERNICIA("copernicia", 1, 1),
    FALLAENSIS("fallaensis", 2, 3),
    TAHINA("tahina", 3, 3),
    RAVENALA("ravenala", 2, 1),
    PSEUDOPHOENIX("pseudophoenix", 2, 2);

    public final String id;
    public final int youngHeight;

    /** Trunk blocks gained at each growth step. */
    public final int step;

    Species(String id, int youngHeight, int step) {
        this.step = step;
        this.id = id;
        this.youngHeight = youngHeight;
    }
}
