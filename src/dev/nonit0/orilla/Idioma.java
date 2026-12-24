package dev.nonit0.orilla;

import java.util.Locale;

/** Los textos siguen el idioma del móvil: castellano, catalán, o inglés si es cualquier otro. Java puro. */
final class Idioma {
    /** Con el móvil en gallego, euskera o asturiano se entiende mejor el castellano que el inglés. */
    static boolean es() { return "es gl eu ast".contains(Locale.getDefault().getLanguage()); }
    static boolean ca() { return Locale.getDefault().getLanguage().equals("ca"); }
    static String codigo() { return ca() ? "ca" : es() ? "es" : "en"; }
    static String t(String es, String en) { return ca() ? Catalan.T.getOrDefault(es, es) : es() ? es : en; }
}
