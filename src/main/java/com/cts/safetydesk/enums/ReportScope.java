package com.cts.safetydesk.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum ReportScope {

    SITE("Site"),
    DEPARTMENT("Department"),
    PERIOD("Period");

    private final String label;

    ReportScope(String label) { this.label = label; }

    @JsonValue
    public String getLabel() { return label; }

    @JsonCreator
    public static ReportScope fromValue(String value) {
        for (ReportScope s : values()) {
            if (s.label.equalsIgnoreCase(value) || s.name().equalsIgnoreCase(value)) return s;
        }
        throw new IllegalArgumentException("Invalid ReportScope: " + value);
    }
}
