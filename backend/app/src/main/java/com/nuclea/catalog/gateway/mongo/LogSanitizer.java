package com.nuclea.catalog.gateway.mongo;

import java.util.regex.Pattern;

public final class LogSanitizer {
    public static final String REMOVED = "[REMOVIDO]";

    private static final Pattern MONGO_URI = Pattern.compile("mongodb(\\+srv)?://\\S+", Pattern.CASE_INSENSITIVE);
    private static final Pattern CONTROL_CHARACTERS = Pattern.compile("\\p{Cntrl}");

    private LogSanitizer() {
    }

    public static String sanitize(String text) {
        if (text == null) {
            return "";
        }
        String withoutUris = MONGO_URI.matcher(text).replaceAll(REMOVED);
        return CONTROL_CHARACTERS.matcher(withoutUris).replaceAll(" ");
    }
}
