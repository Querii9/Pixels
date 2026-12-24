package dev.nonit0.orilla;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

/** Lo primero que arranca, también cuando Android solo despierta al widget: aquí se lee el idioma elegido. */
public class App extends Application {
    static final String[] IDIOMAS = {"ca", "es", "en", ""};

    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("idioma", Context.MODE_PRIVATE); }
    @Override public void onCreate() { super.onCreate(); Idioma.elegido = prefs(this).getString("idioma", "ca"); }

    static void otroIdioma(Context c) {
        int i = 0;
        while (i < IDIOMAS.length - 1 && !IDIOMAS[i].equals(Idioma.elegido)) i++;
        Idioma.elegido = IDIOMAS[(i + 1) % IDIOMAS.length];
        prefs(c).edit().putString("idioma", Idioma.elegido).commit();
    }
    /** Cada uno en su propio idioma, para encontrarlo aunque se haya puesto otro por error. */
    static String nombre() {
        switch (Idioma.elegido) {
            case "ca": return "català";
            case "es": return "castellano";
            case "en": return "English";
            default: return Idioma.t("el del móvil", "same as phone");
        }
    }
}
