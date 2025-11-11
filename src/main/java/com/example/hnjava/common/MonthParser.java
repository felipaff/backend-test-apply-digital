package com.example.hnjava.common;

import java.time.*;
import java.time.format.TextStyle;
import java.util.Locale;

public final class MonthParser {
    private MonthParser() {}

    public static Integer parseMonth(String s) {
        if (s == null || s.isBlank()) return null;
        try { return Month.valueOf(s.trim().toUpperCase(Locale.ENGLISH)).getValue(); }
        catch (Exception ignore) {
            for (Month m : Month.values()) {
                if (m.getDisplayName(TextStyle.SHORT, Locale.ENGLISH).equalsIgnoreCase(s.trim())) {
                    return m.getValue();
                }
            }
            return null;
        }
    }

    public static Instant startOfMonthUtc(int year, int month) {
        return ZonedDateTime.of(year, month, 1, 0, 0, 0, 0, ZoneOffset.UTC).toInstant();
    }

    public static Instant endOfMonthUtc(int year, int month) {
        return ZonedDateTime.of(year, month, 1, 0, 0, 0, 0, ZoneOffset.UTC).plusMonths(1).toInstant();
    }
}
