package com.ecomerce.utilidades;

import java.util.Locale;

public final class TextoUtil {

    private TextoUtil() {}

    /** Así "Ana@Mail.com" y "ana@mail.com" son la misma cuenta. */
    public static String normalizarEmail(String email) {
        return email.strip().toLowerCase(Locale.ROOT);
    }

    /** Así "m" y " M " son el mismo talle. */
    public static String normalizarTalle(String talle) {
        return talle.strip().toUpperCase(Locale.ROOT);
    }

    /** Saca los espacios de las puntas. Si no queda nada, devuelve null. */
    public static String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.strip();
    }
}
