package com.cts.safetydesk.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum TrendGranularity {

    DAILY("daily"),
    WEEKLY("weekly"),
    MONTHLY("monthly");

    private final String label;

    TrendGranularity(String label) { this.label = label; }

    @JsonValue
    public String getLabel() { return label; }

    @JsonCreator
    public static TrendGranularity fromValue(String value) {
        for (TrendGranularity g : values()) {
            if (g.label.equalsIgnoreCase(value) || g.name().equalsIgnoreCase(value)) return g;
        }
        throw new IllegalArgumentException("Invalid TrendGranularity: " + value);
    }
}
