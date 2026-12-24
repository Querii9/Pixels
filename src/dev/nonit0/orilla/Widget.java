package dev.nonit0.orilla;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.BroadcastReceiver;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.TreeSet;

public class Widget extends AppWidgetProvider {
    static final int[] FOTOS = {R.id.f0, R.id.f1, R.id.f2, R.id.f3};

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) {
        Tarea.programa(c);
        aparte(this, c, true);
    }
    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle o) { aparte(this, c, false); }
    @Override public void onDeleted(Context c, int[] ids) { for (int id : ids) Sitio.quitaWidget(c, id); }
    @Override public void onDisabled(Context c) { Tarea.quita(c); }

    /** Repinta fuera del hilo principal y, si toca, baja datos nuevos. */
    static void aparte(BroadcastReceiver r, Context c, boolean bajar) {
        BroadcastReceiver.PendingResult fin = r.goAsync();
        Context app = c.getApplicationContext();
        new Thread(() -> {
            try { refresca(app, conWidget(app), bajar, 20 * Tiempo.MINUTO); } finally { fin.finish(); }
        }).start();
    }

    /** Baja a la vez los sitios caducados y repinta los widgets. Devuelve false si alguno hacía falta y no se ha podido. */
    static boolean refresca(Context c, Collection<Integer> sitios, boolean bajar, long caduca) {
        boolean[] bien = {true};
        List<Thread> hilos = new ArrayList<>();
        if (bajar) for (int s : sitios) {
            if (!Tiempo.caducado(c, s, caduca)) continue;
            if (!Tiempo.prefs(c, s).contains("datos")) pinta(c, s, Tiempo.foto(c, s, System.currentTimeMillis()), Escena.FOTOGRAMAS);
            Thread h = new Thread(() -> {
                boolean si = Tiempo.actualiza(c, s);
                Tiempo.prefs(c, s).edit().putBoolean("fallo", !si).commit();
                if (!si) synchronized (bien) { bien[0] = false; }
            });
            h.start();
            hilos.add(h);
        }
        for (Thread h : hilos) try { h.join(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); return false; }
        pintaTodos(c);
        synchronized (bien) { return bien[0]; }
    }

    private static int[] puestos(Context c) { return AppWidgetManager.getInstance(c).getAppWidgetIds(new ComponentName(c, Widget.class)); }
    /** Sitios que se ven en algún widget. */
    static Collection<Integer> conWidget(Context c) {
        Collection<Integer> r = new TreeSet<>();
        int[] w = puestos(c);
        for (int id : w) r.add(Sitio.deWidget(c, id, w));
        return r;
    }

    static void pintaTodos(Context c) {
        for (int s : conWidget(c)) pinta(c, s, Tiempo.foto(c, s, System.currentTimeMillis()), Escena.FOTOGRAMAS);
    }

    /** Repinta los widgets de un sitio. */
    static synchronized void pinta(Context c, int s, Tiempo.Foto f, int fotogramas) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        float d = c.getResources().getDisplayMetrics().density;
        int[] todos = puestos(c);
        f.estado.cancion = Musica.ahora(c);
        f.estado.luces = Toque.luces(c);
        PendingIntent abre = f.estado.cancion == null ? null : Musica.abre(c);
        for (int id : todos) {
            if (Sitio.deWidget(c, id, todos) != s) continue;
            Bundle o = m.getAppWidgetOptions(id);
            int an = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0), al = o.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            if (an <= 0 || al <= 0) { an = 320; al = 330; }
            RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
            Pintor.Hoja h = Pintor.pinta(c, f, Math.round(an * d), Math.round(al * d), fotogramas, fotogramas == 1 && f.estado.pez == 0);
            for (int i = 0; i < FOTOS.length; i++) v.setImageViewBitmap(FOTOS[i], h.fotos[i % h.fotos.length]);
            v.setContentDescription(android.R.id.background, f.lugar + ", "
                + (f.estado.hayDatos ? f.estado.grados + Idioma.t(" grados, ", " degrees, ") : "") + f.texto);
            // El cielo abre la app; lo demás se queda en el widget
            PendingIntent app = PendingIntent.getActivity(c, 1000 + s,
                new Intent(c, Inicio.class).putExtra("sitio", s).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            v.setOnClickPendingIntent(android.R.id.background, app);
            boolean barras = h.conBarras && f.estado.temps != null;
            v.setViewVisibility(R.id.horas, barras ? View.VISIBLE : View.INVISIBLE);
            v.setViewVisibility(R.id.play, barras ? View.VISIBLE : View.GONE);
            v.setContentDescription(R.id.play, Idioma.t("Pasar el día entero", "Play the whole day"));
            v.setOnClickPendingIntent(R.id.play, toque(c, s, Toque.PASE));
            float col = an * d / h.esc.w, fila = al * d / h.esc.h;
            int zona = Math.round(47 * fila), franja = Math.round(h.esc.franja * fila);
            v.setViewPadding(R.id.mando, 0, 0, 0, zona + franja);
            v.setViewPadding(R.id.horas, 0, 0, 0, franja);
            int casa = Math.round(h.esc.w * .655f);
            zona(v, R.id.zlago, h.esc, col, fila, 0, h.esc.horizonte + 1, h.esc.w, h.esc.suelo);
            v.setOnClickPendingIntent(R.id.lago, toque(c, s, Toque.LAGO));
            zona(v, R.id.zcasa, h.esc, col, fila, casa - 6, h.esc.horizonte - 26, casa + 36, h.esc.horizonte + 6);
            v.setOnClickPendingIntent(R.id.casa, toque(c, s, Toque.CASA));
            v.setContentDescription(R.id.casa, f.estado.encendida() ? Idioma.t("Apagar las luces de la casa", "Turn off the house lights") : Idioma.t("Encender las luces de la casa", "Turn on the house lights"));
            v.setContentDescription(R.id.lago, f.estado.tema == Tema.TOKIO ? Idioma.t("La calle", "The street") : f.estado.tema == Tema.OSAKA ? Idioma.t("El canal", "The canal") : f.estado.tema == Tema.CALDES ? Idioma.t("La plaza", "The square") : Idioma.t("El lago", "The lake"));
            v.setViewVisibility(R.id.musica, franja > 0 ? View.VISIBLE : View.GONE);
            if (franja > 0) {
                Escena.Cancion k = f.estado.cancion;
                int cima = h.esc.cimaFranja();
                zona(v, R.id.zcancion, h.esc, col, fila, 0, cima, h.esc.centroMando(0) - 11, h.esc.h);
                v.setContentDescription(R.id.cancion, k.titulo + (k.artista.isEmpty() ? "" : ", " + k.artista));
                v.setOnClickPendingIntent(R.id.cancion, abre != null ? abre : app);
                int[] zonas = {R.id.zanterior, R.id.zpausa, R.id.zsiguiente}, botones = {R.id.anterior, R.id.pausa, R.id.siguiente};
                String[] dice = {Idioma.t("Canción anterior", "Previous song"), k.suena ? Idioma.t("Pausa", "Pause") : Idioma.t("Reproducir", "Play"), Idioma.t("Canción siguiente", "Next song")};
                for (int i = 0; i < 3; i++) {
                    int x = h.esc.centroMando(i);
                    zona(v, zonas[i], h.esc, col, fila, x - 11, cima, i == 2 ? h.esc.w : x + 12, h.esc.h);
                    v.setOnClickPendingIntent(botones[i], toque(c, s, Toque.ANTERIOR + i));
                    v.setContentDescription(botones[i], dice[i]);
                }
            }
            for (int i = 0; i < 24; i++) {
                int barra = c.getResources().getIdentifier("h" + i, "id", c.getPackageName());
                v.setViewPadding(barra, 0, zona, 0, 0);
                v.setOnClickPendingIntent(barra, toque(c, s, i));
            }
            m.updateAppWidget(id, v);
        }
    }

    /** Coloca una zona que se toca sobre un trozo del dibujo, de (x0, y0) a (x1, y1). Con relleno, que vale desde Android 8. */
    private static void zona(RemoteViews v, int id, Escena e, float col, float fila, int x0, int y0, int x1, int y1) {
        v.setViewPadding(id, Math.round(x0 * col), Math.round(y0 * fila), Math.round((e.w - x1) * col), Math.round((e.h - y1) * fila));
    }

    static PendingIntent toque(Context c, int s, int hora) {
        return PendingIntent.getBroadcast(c, s * 100 + hora + 10, new Intent(c, Toque.class).putExtra("sitio", s).putExtra("hora", hora),
            PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }
}
