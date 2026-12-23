package ru.nsu.msafonova1.task151.table;

/** Варианты выравнивания столбцов. */
public enum Alignment {
    /** Выравнивание по умолчанию. */
    DEFAULT("---"),
    /** Выравнивание по левому краю. */
    LEFT(":---"),
    /** Выравнивание по центру. */
    CENTER(":---:"),
    /** Выравнивание по правому краю. */
    RIGHT("---:");

    private final String marker;

    String marker() {
        return marker;
    }

    Alignment(String marker) {
        this.marker = marker;
    }
}
