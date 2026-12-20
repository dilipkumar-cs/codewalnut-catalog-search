package com.codewalnut.catalog.util;

import java.util.Locale;

/** The one normalization rule shared by stored name keys and search input. */
public final class TextNormalizer {

    private TextNormalizer() {
    }

    /**
     * Trims and lowercases with {@link Locale#ROOT}, so the result does not depend on the
     * server's default locale (for example, the Turkish dotless i).
     */
    public static String normalize(String value) {
        return value == null ? "" : value.strip().toLowerCase(Locale.ROOT);
    }
}
