package com.Kernova.ERP.domain.model;

public enum SkillCategory {

    TECHNICAL("Technical"),
    SOFT_SKILL("Soft Skill"),
    MANAGEMENT("Management"),
    LANGUAGE("Language"),
    CERTIFICATION("Certification"),
    DOMAIN("Domain");

    private final String value;

    SkillCategory(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static boolean isValid(String category) {
        for (SkillCategory c : values()) {
            if (c.value.equalsIgnoreCase(category)) {
                return true;
            }
        }
        return false;
    }

    public static String[] getAllValues() {
        String[] values = new String[values().length];
        int i = 0;
        for (SkillCategory c : values()) {
            values[i++] = c.value;
        }
        return values;
    }
}