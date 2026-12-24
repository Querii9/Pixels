package dev.nonit0.orilla;

import java.util.Locale;

/** Los textos van en el idioma elegido en los ajustes o, si se prefiere, en el del móvil: castellano, catalán, o inglés si es cualquier otro. Java puro. */
final class Idioma {
    /** ca, es, en, o vacío para seguir al móvil. Lo pone App al arrancar. */
    static volatile String elegido = "";
    private static String usa() { return elegido.isEmpty() ? Locale.getDefault().getLanguage() : elegido; }
    /** Con el móvil en gallego, euskera o asturiano se entiende mejor el castellano que el inglés. */
    static boolean es() { return "es gl eu ast".contains(usa()); }
    static boolean ca() { return usa().equals("ca"); }
    static String codigo() { return ca() ? "ca" : es() ? "es" : "en"; }
    static String t(String es, String en) { return ca() ? Catalan.T.getOrDefault(es, es) : es() ? es : en; }
}
