package dev.nonit0.orilla;

import android.app.AlarmManager;
import android.appwidget.AppWidgetManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.SystemClock;

/** Toques del widget: una barra enseña esa hora un par de minutos (la alarma es inexacta), el botón pasa el día entero, la casa enciende sus luces, en el lago salta un pez y la franja lleva la música. */
public class Toque extends BroadcastReceiver {
    static final int VUELVE = -2, PASE = -3, PUESTO = -4;
    /** Lejos de las horas, que van de 0 a 23. Los tres últimos, seguidos. */
    static final int LAGO = 40, CASA = 41, ANTERIOR = 42, PAUSA = 43, SIGUIENTE = 44;
    /** Cambia con cada toque; si cambia durante un pase, el pase se para. */
    private static volatile int turno = 0;
    static volatile boolean pasando = false;

    @Override public void onReceive(Context c, Intent i) {
        int h = i.getIntExtra("hora", VUELVE), s = i.getIntExtra("sitio", Sitio.todos(c).get(0)), mio;
        if (h == PUESTO) {
            // El widget que se ha puesto desde la app, con el sitio elegido allí
            int w = i.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, 0);
            if (w != 0) Sitio.ponWidget(c, w, s);
            Widget.aparte(this, c, true);
            return;
        }
        if (h >= ANTERIOR) {
            Context a = c.getApplicationContext();
            PendingResult fin = goAsync();
            new Thread(() -> {
                // El cambio lo avisa el reproductor; se repinta también aquí por si el servicio aún no ha arrancado
                try { Musica.manda(a, h); SystemClock.sleep(700); Musica.olvida(); if (!pasando) Widget.pintaTodos(a); } finally { fin.finish(); }
            }).start();
            return;
        }
        if (h == CASA) { cambiaLuces(c, s); if (!pasando) Widget.aparte(this, c, false); return; }
        if (h == LAGO && pasando) return;
        mio = ++turno;
        if (h == LAGO) {
            PendingResult fin = goAsync();
            Context a = c.getApplicationContext();
            pasando = true;
            new Thread(() -> {
                try { salto(a, s, mio); } finally { pasando = false; fin.finish(); }
            }).start();
            return;
        }
        if (h >= 0) {
            Tiempo.prefs(c, s).edit().putInt("elegida", h).putLong("elegidaEn", System.currentTimeMillis()).commit();
            c.getSystemService(AlarmManager.class).set(AlarmManager.ELAPSED_REALTIME, SystemClock.elapsedRealtime() + 61_000, Widget.toque(c, s, VUELVE));
            Widget.aparte(this, c, false);
            return;
        }
        Tiempo.prefs(c, s).edit().remove("elegida").commit();
        if (h != PASE || pasando) { Widget.aparte(this, c, h == VUELVE); return; }
        PendingResult fin = goAsync();
        Context app = c.getApplicationContext();
        pasando = true;
        new Thread(() -> {
            try { pase(app, s, mio); } finally { pasando = false; fin.finish(); }
        }).start();
    }

    /** Las luces puestas a mano duran unas horas; luego vuelven a ir con el cielo. 0 si van solas. */
    static int luces(Context c) {
        SharedPreferences p = c.getSharedPreferences("casa", Context.MODE_PRIVATE);
        long hace = System.currentTimeMillis() - p.getLong("en", 0);
        return hace >= 0 && hace < 6 * Tiempo.HORA ? p.getInt("luces", 0) : 0;
    }
    private static void cambiaLuces(Context c, int s) {
        Escena.Estado e = Tiempo.foto(c, s, System.currentTimeMillis()).estado;
        e.luces = luces(c);
        e.cancion = Musica.ahora(c);
        c.getSharedPreferences("casa", Context.MODE_PRIVATE).edit().putInt("luces", e.encendida() ? 2 : 1).putLong("en", System.currentTimeMillis()).commit();
    }

    /** Un pez salta en el lago. */
    private static void salto(Context c, int s, int mio) {
        Tiempo.Foto f = Tiempo.foto(c, s, System.currentTimeMillis());
        f.estado.pezX = (float) Math.random();
        long empieza = SystemClock.elapsedRealtime();
        for (int p = 1; p <= Escena.PASOS_PEZ && turno == mio; ) {
            f.estado.pez = p;
            Widget.pinta(c, s, f, 1);
            long va = SystemClock.elapsedRealtime() - empieza, toca = p * 140L;
            if (toca > va) SystemClock.sleep(toca - va);
            p = Math.max(p + 1, (int) ((SystemClock.elapsedRealtime() - empieza) / 140) + 1);   // si el móvil va lento, salta pasos
        }
        if (turno == mio) Widget.pintaTodos(c);
    }

    /** Las 24 horas seguidas, con margen de sobra bajo los 10 s que Android deja a un receptor. */
    private static void pase(Context c, int s, int mio) {
        long ahora = System.currentTimeMillis(), empieza = SystemClock.elapsedRealtime();
        Tiempo.Datos d = Tiempo.datos(c, s);
        int dia = d == null ? -1 : d.dia(ahora);
        if (dia >= 0) for (int h = 0; h < 24 && turno == mio; ) {
            Widget.pinta(c, s, Tiempo.foto(c, s, d, dia, h * 60, ahora), 1);
            long va = SystemClock.elapsedRealtime() - empieza, toca = (h + 1) * 270L;
            if (toca > va) SystemClock.sleep(toca - va);
            h = Math.max(h + 1, (int) ((SystemClock.elapsedRealtime() - empieza) / 270));   // si el móvil va lento, salta horas
        }
        if (turno == mio) Widget.pintaTodos(c);
    }
}
