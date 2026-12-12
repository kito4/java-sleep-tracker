package ru.yandex.practicum.sleeptracker;

/** Хронотип пользователя: сова, жаворонок или голубь. */
public enum Chronotype {
    OWL("сова"),
    LARK("жаворонок"),
    DOVE("голубь");

    private final String displayName;

    Chronotype(String displayName) {
        this.displayName = displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
