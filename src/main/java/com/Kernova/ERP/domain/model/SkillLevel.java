package com.Kernova.ERP.domain.model;

public enum SkillLevel {

    BEGINNER(1),
    INTERMEDIATE(2),
    ADVANCED(3),
    EXPERT(4);

    private final int index;

    SkillLevel(int index) {
        this.index = index;
    }

    public int getIndex() {
        return index;
    }

    public static int getLevelIndex(String level) {
        for (SkillLevel sl : values()) {
            if (sl.name().equalsIgnoreCase(level)) {
                return sl.index;
            }
        }
        throw new IllegalArgumentException("Invalid skill level: " + level);
    }

    public static boolean isValid(String level) {
        for (SkillLevel sl : values()) {
            if (sl.name().equalsIgnoreCase(level)) {
                return true;
            }
        }
        return false;
    }

    public static String[] getAllValues() {
        String[] values = new String[values().length];
        int i = 0;
        for (SkillLevel sl : values()) {
            values[i++] = sl.name();
        }
        return values;
    }
}