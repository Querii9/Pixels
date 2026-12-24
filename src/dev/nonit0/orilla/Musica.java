package dev.nonit0.orilla;

import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.media.AudioManager;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSessionManager;
import android.media.session.PlaybackState;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.service.notification.NotificationListenerService;
import android.view.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * La música que suena en el móvil, sea de la app que sea. Android solo deja ver los reproductores a quien tiene acceso a
 * las notificaciones; por eso esto es un servicio de notificaciones, pero no lee ninguna: solo mira los reproductores.
 */
public class Musica extends NotificationListenerService {
    /** Una canción en pausa se queda en el widget este rato. */
    private static final long GUARDA = 30 * Tiempo.MINUTO;

    private static Escena.Cancion leida;
    private static long leidaEn = -1;

    private static ComponentName yo(Context c) { return new ComponentName(c, Musica.class); }

    /**
     * Hay dos APK: el completo lleva este servicio y el normal no, porque Play Protect bloquea las apps bajadas del navegador
     * que lo piden. Sin él no se sabe qué canción es, pero los botones funcionan igual que los de unos auriculares.
     */
    static boolean completa(Context c) {
        try { c.getPackageManager().getServiceInfo(yo(c), 0); return true; }
        catch (PackageManager.NameNotFoundException e) { return false; }
    }
    static SharedPreferences prefs(Context c) { return c.getSharedPreferences("musica", Context.MODE_PRIVATE); }
    static boolean botones(Context c) { return prefs(c).getBoolean("botones", false); }

    static boolean permiso(Context c) {
        String s = Settings.Secure.getString(c.getContentResolver(), "enabled_notification_listeners");
        if (s != null) for (String x : s.split(":")) if (yo(c).equals(ComponentName.unflattenFromString(x))) return true;
        return false;
    }

    private static boolean suena(PlaybackState p) {
        return p != null && (p.getState() == PlaybackState.STATE_PLAYING || p.getState() == PlaybackState.STATE_BUFFERING);
    }
    private static String texto(MediaMetadata m, String... claves) {
        if (m != null) for (String k : claves) {
            CharSequence t = m.getText(k);
            if (t != null && t.length() > 0) return t.toString();
        }
        return "";
    }
    private static String titulo(MediaController m) { return texto(m.getMetadata(), MediaMetadata.METADATA_KEY_TITLE, MediaMetadata.METADATA_KEY_DISPLAY_TITLE); }

    /** El reproductor que manda: el que suena o, si no suena ninguno, el que se ha parado hace poco. Null si no hay. */
    private static MediaController mando(Context c) {
        if (!permiso(c)) return null;
        try {
            MediaController parado = null;
            for (MediaController m : c.getSystemService(MediaSessionManager.class).getActiveSessions(yo(c))) {
                PlaybackState p = m.getPlaybackState();
                if (p == null || titulo(m).isEmpty()) continue;
                if (suena(p)) return m;
                if (parado == null && p.getState() == PlaybackState.STATE_PAUSED
                    && SystemClock.elapsedRealtime() - p.getLastPositionUpdateTime() < GUARDA) parado = m;
            }
            return parado;
        } catch (SecurityException e) { return null; /* acaban de quitar el permiso */ }
    }

    /** La canción de ahora, o null. Se recuerda un momento porque un pase pinta muchas veces seguidas. */
    static synchronized Escena.Cancion ahora(Context c) {
        long t = SystemClock.elapsedRealtime();
        if (leidaEn >= 0 && t - leidaEn < 1500) return leida;
        MediaController m = mando(c);
        leida = null; leidaEn = t;
        if (m == null && !permiso(c) && botones(c)) {
            Escena.Cancion r = new Escena.Cancion();
            r.suena = c.getSystemService(AudioManager.class).isMusicActive();
            r.titulo = Idioma.t("Música", "Music");
            r.artista = r.suena ? Idioma.t("Sonando", "Playing") : Idioma.t("En pausa", "Paused");
            return leida = r;
        }
        if (m == null) return null;
        MediaMetadata d = m.getMetadata();
        Escena.Cancion r = new Escena.Cancion();
        r.titulo = titulo(m);
        r.artista = texto(d, MediaMetadata.METADATA_KEY_ARTIST, MediaMetadata.METADATA_KEY_ALBUM_ARTIST, MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE);
        r.suena = suena(m.getPlaybackState());
        r.portada = portada(d);
        return leida = r;
    }
    static synchronized void olvida() { leidaEn = -1; }

    private static int[] portada(MediaMetadata d) {
        if (d == null) return null;
        Bitmap b = d.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART);
        if (b == null) b = d.getBitmap(MediaMetadata.METADATA_KEY_ART);
        if (b == null) b = d.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON);
        if (b == null) return null;
        int n = Escena.PORTADA;
        Bitmap normal = b.copy(Bitmap.Config.ARGB_8888, false);     // puede venir en memoria gráfica, que no se deja leer
        if (normal == null) return null;
        // Reducir de golpe se salta píxeles: se pasa antes por un tamaño intermedio
        Bitmap x = Bitmap.createScaledBitmap(Bitmap.createScaledBitmap(normal, n * 4, n * 4, true), n * 2, n * 2, true);
        int[] px = new int[n * n];
        Bitmap.createScaledBitmap(x, n, n, true).getPixels(px, 0, n, 0, 0, n, n);
        return px;
    }

    /** Lo que abre el propio reproductor, o null. */
    static PendingIntent abre(Context c) {
        MediaController m = mando(c);
        return m == null ? null : m.getSessionActivity();
    }

    static void manda(Context c, int que) {
        MediaController m = mando(c);
        if (m == null && !permiso(c)) {
            int tecla = que == Toque.ANTERIOR ? KeyEvent.KEYCODE_MEDIA_PREVIOUS : que == Toque.SIGUIENTE ? KeyEvent.KEYCODE_MEDIA_NEXT : KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE;
            AudioManager a = c.getSystemService(AudioManager.class);
            a.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, tecla));
            a.dispatchMediaKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, tecla));
            olvida();
        }
        if (m == null) return;
        MediaController.TransportControls t = m.getTransportControls();
        if (que == Toque.ANTERIOR) t.skipToPrevious();
        else if (que == Toque.SIGUIENTE) t.skipToNext();
        else if (suena(m.getPlaybackState())) t.pause();
        else t.play();
        olvida();
    }

    // ---------- avisos: cuando cambia la canción se repintan los widgets ----------
    private final Handler hilo = new Handler(Looper.getMainLooper());
    private final ExecutorService taller = Executors.newSingleThreadExecutor();
    private final List<MediaController> oidos = new ArrayList<>();
    private String antes = "";
    private boolean puesto;

    private final MediaController.Callback cambia = new MediaController.Callback() {
        @Override public void onPlaybackStateChanged(PlaybackState p) { avisa(); }
        @Override public void onMetadataChanged(MediaMetadata m) { avisa(); }
        @Override public void onSessionDestroyed() { avisa(); }
    };
    private final MediaSessionManager.OnActiveSessionsChangedListener sesiones = this::engancha;
    // Los reproductores avisan varias veces por canción: se espera a que acaben, y solo se pinta si cambia algo que se ve
    private final Runnable mira = () -> taller.execute(() -> {
        olvida();
        Escena.Cancion x = ahora(this);
        String clave = x == null ? "" : x.titulo + "\n" + x.artista + "\n" + x.suena + "\n" + java.util.Arrays.hashCode(x.portada);
        if (clave.equals(antes)) return;
        antes = clave;
        if (!Toque.pasando) Widget.pintaTodos(getApplicationContext());     // el pase repinta todo al acabar
    });

    private void avisa() { hilo.removeCallbacks(mira); hilo.postDelayed(mira, 300); }
    private void suelta() {
        for (MediaController m : oidos) m.unregisterCallback(cambia);
        oidos.clear();
    }
    private void engancha(List<MediaController> l) {
        suelta();
        if (l != null) for (MediaController m : l) { m.registerCallback(cambia, hilo); oidos.add(m); }
        avisa();
    }

    @Override public void onListenerConnected() {
        MediaSessionManager m = getSystemService(MediaSessionManager.class);
        try {
            if (!puesto) m.addOnActiveSessionsChangedListener(sesiones, yo(this), hilo);
            puesto = true;
            engancha(m.getActiveSessions(yo(this)));
        } catch (SecurityException e) { /* han quitado el permiso mientras arrancaba */ }
    }
    private void apaga() {
        if (puesto) getSystemService(MediaSessionManager.class).removeOnActiveSessionsChangedListener(sesiones);
        puesto = false;
        suelta();
    }
    @Override public void onListenerDisconnected() { apaga(); avisa(); }
    @Override public void onDestroy() { apaga(); hilo.removeCallbacks(mira); taller.shutdown(); super.onDestroy(); }
}
