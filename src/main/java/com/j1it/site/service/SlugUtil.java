package com.j1it.site.service;

import java.text.Normalizer;
import java.util.Locale;

/**
 * Builds URL-safe slugs. Korean characters are kept (URL-encoded by the browser) so slugs remain readable,
 * while whitespace and special characters are collapsed into dashes.
 */
public final class SlugUtil {

    private SlugUtil() {}

    public static String slugify(String input) {
        if (input == null) return "";
        String s = Normalizer.normalize(input, Normalizer.Form.NFKC).trim().toLowerCase(Locale.ROOT);
        s = s.replaceAll("[^\\p{L}\\p{N}]+", "-");
        s = s.replaceAll("^-+|-+$", "");
        if (s.length() > 150) s = s.substring(0, 150);
        return s.isEmpty() ? "item" : s;
    }
}
