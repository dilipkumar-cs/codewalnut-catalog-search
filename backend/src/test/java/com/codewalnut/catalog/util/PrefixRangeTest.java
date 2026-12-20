package com.codewalnut.catalog.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

class PrefixRangeTest {

    @Test
    void incrementsLastCharacter() {
        assertThat(PrefixRange.upperBoundExclusive("alpha")).contains("alphb");
        assertThat(PrefixRange.upperBoundExclusive("a+b")).contains("a+c");
        assertThat(PrefixRange.upperBoundExclusive(".*")).contains(".+");
    }

    @Test
    void emptyPrefixHasNoUpperBound() {
        assertThat(PrefixRange.upperBoundExclusive("")).isEmpty();
    }

    @Test
    void skipsSurrogateRange() {
        assertThat(PrefixRange.upperBoundExclusive("a퟿")).contains("a");
    }

    @Test
    void carriesPastMaxCodePoint() {
        String maxCodePoint = new String(Character.toChars(Character.MAX_CODE_POINT));

        assertThat(PrefixRange.upperBoundExclusive("a" + maxCodePoint)).contains("b");
        assertThat(PrefixRange.upperBoundExclusive(maxCodePoint + maxCodePoint)).isEmpty();
    }

    @Test
    void incrementsSupplementaryCodePointAsOneUnit() {
        // U+1F600 -> U+1F601; a naive char increment would corrupt the surrogate pair.
        assertThat(PrefixRange.upperBoundExclusive("a😀")).contains("a😁");
    }

    /** The property MongoDB relies on: byte-wise UTF-8 order, as Mongo compares strings. */
    @Test
    void boundContainsExactlyTheStringsWithThePrefix() {
        String prefix = "alpha";
        String upper = PrefixRange.upperBoundExclusive(prefix).orElseThrow();

        List<String> inside = List.of("alpha", "alpha drill", "alpha￿", "alpha😀", "alphazzz");
        List<String> outside = List.of("alph", "alphb", "alpi", "b", "a+b", "Alpha");

        inside.forEach(s -> assertThat(inRange(s, prefix, upper)).as(s).isTrue());
        outside.forEach(s -> assertThat(inRange(s, prefix, upper)).as(s).isFalse());
    }

    private static boolean inRange(String value, String lowerInclusive, String upperExclusive) {
        return compareUtf8(value, lowerInclusive) >= 0 && compareUtf8(value, upperExclusive) < 0;
    }

    private static int compareUtf8(String a, String b) {
        return Arrays.compareUnsigned(a.getBytes(StandardCharsets.UTF_8), b.getBytes(StandardCharsets.UTF_8));
    }
}
