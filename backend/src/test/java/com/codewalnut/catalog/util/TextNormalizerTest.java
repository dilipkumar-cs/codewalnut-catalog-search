package com.codewalnut.catalog.util;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Locale;
import org.junit.jupiter.api.Test;

class TextNormalizerTest {

    @Test
    void trimsAndLowercases() {
        assertThat(TextNormalizer.normalize("  ALPHA Drill \t")).isEqualTo("alpha drill");
    }

    @Test
    void nullBecomesEmpty() {
        assertThat(TextNormalizer.normalize(null)).isEmpty();
    }

    @Test
    void isIndependentOfDefaultLocale() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            // With the Turkish locale, "I".toLowerCase() would be the dotless "ı".
            assertThat(TextNormalizer.normalize("ITEM")).isEqualTo("item");
        } finally {
            Locale.setDefault(original);
        }
    }
}
