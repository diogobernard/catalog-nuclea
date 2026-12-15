package com.nuclea.catalog.model.dictionary;

import java.text.Normalizer;
import java.util.Locale;
import java.util.Objects;
import java.util.regex.Pattern;

public final class DictionaryKey {
    private static final Pattern KEY_FORMAT = Pattern.compile("^[a-z0-9-]+$");
    private static final Pattern DIACRITICS = Pattern.compile("\\p{M}+");
    private static final Pattern SEPARATORS = Pattern.compile("[^a-z0-9]+");
    private static final Pattern DISTINGUISHING_SYMBOLS = Pattern.compile("[+#]");
    private static final Pattern EDGE_HYPHENS = Pattern.compile("^-+|-+$");

    private DictionaryKey() {
    }

    public static boolean isValid(String key) {
        return key != null && KEY_FORMAT.matcher(key).matches();
    }

    public static String requireValid(String key) {
        if (!isValid(key)) {
            throw new IllegalArgumentException(
                "A chave \"" + key + "\" deve usar apenas letras minúsculas, números e hífen");
        }
        return key;
    }

    public static String fromLabel(String label) {
        Objects.requireNonNull(label, "O rótulo é obrigatório");
        if (DISTINGUISHING_SYMBOLS.matcher(label).find()) {
            throw new IllegalArgumentException(
                "O rótulo \"" + label + "\" tem símbolos que a chave não comporta e que distinguem o nome. "
                    + "Informe a chave, como cpp para C++");
        }
        String withoutAccents = DIACRITICS.matcher(Normalizer.normalize(label, Normalizer.Form.NFD)).replaceAll("");
        String hyphenated = SEPARATORS.matcher(withoutAccents.toLowerCase(Locale.ROOT)).replaceAll("-");
        String key = EDGE_HYPHENS.matcher(hyphenated).replaceAll("");
        if (key.isEmpty()) {
            throw new IllegalArgumentException("Não foi possível derivar uma chave do rótulo \"" + label + "\". Informe a chave");
        }
        return key;
    }
}
