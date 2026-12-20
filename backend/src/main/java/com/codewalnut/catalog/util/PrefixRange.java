package com.codewalnut.catalog.util;

import java.util.Optional;

/**
 * Turns a literal prefix into a half-open string range {@code [prefix, upperBound)}.
 *
 * <p>Prefix search is done as a range query, not a regex, for two reasons:
 *
 * <ul>
 *   <li>User input is never read as a pattern. {@code ".*"} and {@code "A+B"} are matched
 *       literally, and there is nothing to escape.
 *   <li>A range on {@code nameKey} is a tight index bound. MongoDB walks only the matching keys.
 * </ul>
 *
 * <p>MongoDB compares strings (with no collation) by their UTF-8 bytes, which is the same as
 * Unicode code point order. Every string that starts with {@code prefix} therefore sorts at or
 * after {@code prefix} and before the prefix with its last code point incremented.
 */
public final class PrefixRange {

    private PrefixRange() {
    }

    /**
     * Returns the smallest string greater than every string that starts with {@code prefix}, or
     * empty when no such bound exists (empty prefix, or a prefix made only of U+10FFFF).
     */
    public static Optional<String> upperBoundExclusive(String prefix) {
        int[] codePoints = prefix.codePoints().toArray();
        for (int i = codePoints.length - 1; i >= 0; i--) {
            int next = nextCodePoint(codePoints[i]);
            if (next != -1) {
                StringBuilder bound = new StringBuilder();
                for (int j = 0; j < i; j++) {
                    bound.appendCodePoint(codePoints[j]);
                }
                return Optional.of(bound.appendCodePoint(next).toString());
            }
            // Last code point is U+10FFFF and cannot be incremented. Drop it and carry left.
        }
        return Optional.empty();
    }

    private static int nextCodePoint(int codePoint) {
        if (codePoint >= Character.MAX_CODE_POINT) {
            return -1;
        }
        int next = codePoint + 1;
        // Surrogates are not valid scalar values and cannot be encoded in UTF-8; skip past them.
        return next >= Character.MIN_SURROGATE && next <= Character.MAX_SURROGATE
                ? Character.MAX_SURROGATE + 1
                : next;
    }
}
