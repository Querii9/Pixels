package dev.nonit0.orilla;

import java.util.Arrays;

/** Dibuja el paisaje en pixel art. Java puro (sin Android) para poder probarlo en el PC. */
public final class Escena {
    // Qué cielo hay
    public static final int DESPEJADO = 0, NUBES = 1, CUBIERTO = 2, NIEBLA = 3, LLUVIA = 4, NIEVE = 5, TORMENTA = 6;
    // Qué momento del día es
    public static final int NOCHE = 0, ALBA = 1, MANANA = 2, DIA = 3, OCASO = 4;
    public static final int FOTOGRAMAS = 4;

    /** De qué está hecho cada píxel: cada materia tiene sus propios 6 tonos. */
    static final int CIELO = 0, ROCA = 1, BOSQUE = 2, AGUA = 3, CASA = 4, SUELO = 5, LACA = 6, JADE = 7, PIEDRA = 8;
    static final int[][] MATERIAS = {
        null,
        {0x1f1a33, 0x3b3557, 0x5f5a80, 0x8d8aa6, 0xbdbccb, 0xfbf6e6},
        {0x0b1c20, 0x15382f, 0x27583c, 0x4b8049, 0x8bb05c, 0xe6eaa8},
        {0x0c1a3c, 0x143c6b, 0x1f6a96, 0x3f9fb8, 0x8ed3d0, 0xfff6dc},
        {0x2a1420, 0x7a2c2c, 0xb5502f, 0xdd8f4a, 0xf5d49a, 0xfff3d6},
        null,
        {0x2a0c14, 0x641a22, 0xa82a2a, 0xd8402f, 0xf0784a, 0xffe0b0},
        {0x0c2022, 0x17403c, 0x2a6a5c, 0x4f9a84, 0x9ad0b4, 0xf0ffe0},
        {0x1e1722, 0x4c3a3c, 0x806452, 0xb39478, 0xdfc8a4, 0xfff2d6},
    };
    /** Tonos fijos que se suman a los 6 de la paleta: los usan los dibujos, los textos y las barras. */
    static final int SOL = 6, LLUEVE = 7, GATO = 8, GATO2 = 9, HOJA = 10, ROJO = 11, ROJO2 = 12, PANEL = 13, NUBE = 14, NUBE2 = 15, NUBE3 = 16, ROSA = 17, CIAN = 18, MADERA = 19, MADERA2 = 20;
    private static final int[] ACENTOS = {0xffcf5c, 0x74c7ee, 0xf5a742, 0xd9702a, 0x86c46c, 0xe0574a, 0x9c2f3a};
    private static final int[] DE_TEMA = {0xff6fae, 0x62e6f0, 0xa8683c, 0x6b3d28};
    private static final int[] BLANCOS = {0xe4e8f2, 0xa9b4cf, 0x78839f};
    /** Paletas de 6 tonos, de oscuro a claro. Los oscuros se van al violeta o al azul. */
    static final int[][] CIELOS = {
        {0x0a1030, 0x1b2257, 0x33397f, 0x5a5fa8, 0x9a97cf, 0xfff0c0},
        {0x2a2350, 0x6a3d7c, 0xb8557f, 0xee7f74, 0xfbb483, 0xffeec2},
        {0x123a5c, 0x1f6f9c, 0x3fa3c4, 0x86cfd0, 0xd3ecc8, 0xfff6d8},
        {0x10305c, 0x1a5a9e, 0x2b88cf, 0x63b7e6, 0xb4e1ee, 0xfff6d8},
        {0x2b1a3f, 0x6b2c5e, 0xb8405a, 0xec7044, 0xf9ae4a, 0xffe9a8},
        {0x17223a, 0x2c405c, 0x486580, 0x7190a3, 0xa6bfc4, 0xf4f1dc},
        {0x090d22, 0x161f3e, 0x28355c, 0x43547c, 0x7284a0, 0xeae6cf},
        {0x1e2c48, 0x3d5878, 0x66859f, 0x97b0bd, 0xc9d8d6, 0xfaf3de},
        {0x28345a, 0x506a96, 0x86a0c4, 0xb8cbe0, 0xe2ebf3, 0xffffff},
        {0x2c3848, 0x586a76, 0x879698, 0xb0b9b0, 0xd6d8c6, 0xf7f1de},
    };
    private static final int[][][] HECHAS = new int[CIELOS.length][][];
    public static int[] pal(Estado e) { return rampas(paleta(e))[CIELO]; }
    static synchronized int[][] rampas(int p) {
        if (HECHAS[p] == null) {
            int[][] r = new int[MATERIAS.length][];
            int[] b = java.util.Arrays.copyOf(CIELOS[p], 21);
            for (int i = 0; i < 4; i++) b[ROSA + i] = DE_TEMA[i];
            for (int i = 0; i < 3; i++) b[NUBE + i] = BLANCOS[i];
            for (int i = 0; i < ACENTOS.length; i++) b[6 + i] = ACENTOS[i];
            for (int d = 0; d < 24; d += 8) b[PANEL] |= Math.round(mezcla(b[0] >> d & 255, b[1] >> d & 255, .45f)) << d;
            for (int m = 0; m < r.length; m++) {
                if (MATERIAS[m] == null) { r[m] = b; continue; }
                r[m] = new int[6];
                for (int i = 0; i < 6; i++) r[m][i] =
                    tinta(MATERIAS[m][i], b[i], p == 9 ? .62f : m == CASA ? .15f : m == AGUA ? .42f : .3f);
            }
            HECHAS[p] = r;
        }
        return HECHAS[p];
    }
    static float luzDe(int c) { return (.3f * (c >> 16 & 255) + .59f * (c >> 8 & 255) + .11f * (c & 255)) / 255; }
    /** El color propio con la claridad de la luz del momento, y teñido por ella. */
    static int tinta(int propio, int luz, float f) {
        float q = mezcla(1, luzDe(luz) / Math.max(.02f, luzDe(propio)), .75f);
        int r = 0;
        for (int d = 0; d < 24; d += 8)
            r |= Math.round(Math.min(255, mezcla((propio >> d & 255) * q, luz >> d & 255, f))) << d;
        return r;
    }

    static final int[] BAYER = {0, 8, 2, 10, 12, 4, 14, 6, 3, 11, 1, 9, 15, 7, 13, 5};

    /** Lado de la portada, en píxeles del dibujo, y alto de la franja de la música. */
    public static final int PORTADA = 20, FRANJA = 28;
    /** Lo que suena en el móvil. */
    public static final class Cancion {
        public String titulo = "", artista = "";
        public boolean suena;
        /** PORTADA x PORTADA píxeles, o null. */
        public int[] portada;
    }

    /** Datos de lo que hay que pintar. */
    public static final class Estado {
        public int cielo, momento;
        /** Por dónde va el sol o la luna en su recorrido, de 0 a 1. */
        public float recorrido = .5f;
        /** Fase lunar: 0 nueva, 0.5 llena, 1 nueva. */
        public float fase = .5f;
        public int grados;
        public boolean hayDatos = true;
        /** La pantalla para añadir un sitio: el lago en gris, con un «+». */
        public boolean esqueleto;
        /** Hora elegida, 0-23. */
        public int hora;
        /** Hora actual, para marcarla aunque se mire otra; -1 si es otro día. */
        public int ahora = -1;
        public float[] temps;
        public boolean[] moja;
        /** Solo en el widget: null si no hay música. */
        public Cancion cancion;
        /** Luces de la casa: 0 según la hora, 1 encendidas, 2 apagadas a mano. */
        public int luces;
        /** Paso del salto del pez, de 1 a PASOS_PEZ; 0 si no hay. Y por dónde salta, de 0 a 1. */
        public int pez;
        public float pezX;
        /** Uno de los de Tema. */
        public int tema;
        /** La feria de Navidad en la plaza de Caldes, y la noche de Reyes allí o en el lago. */
        public boolean navidad, reyes;
        /** Días que faltan para el viaje, o -1. */
        public int faltan = -1;
        boolean suena() { return cancion != null && cancion.suena; }
        public boolean encendida() {
            if (tema == Tema.TOKIO || tema == Tema.OSAKA) return luces != 2;     // los neones no se apagan ni de día
            return luces == 1 || luces == 0 && (suena() || momento == NOCHE || momento == OCASO || cielo >= CUBIERTO);
        }
    }

    public static final int PASOS_PEZ = 9;

    /** franja: filas de abajo que ocupa la música, o 0. */
    public final int w, h, horizonte, suelo, margen, techo, franja;
    public final boolean conBarras;
    public final int[] pal;
    final Estado e;
    final float[] t;
    final byte[] m;
    /** Píxeles con un color fijo de la paleta ampliada, o 0. */
    private final byte[] fijo;
    private final int[][] rampas;
    /** Materia con la que pinta pon(). */
    private int de = CIELO;
    final float k;      // brillo general
    final boolean noche, cerrado;
    int solX, solY, solR;

    public Escena(int w, int h, Estado e) { this(w, h, e, 0); }
    /** techo: filas de arriba que tapa la barra de estado. */
    public Escena(int w, int h, Estado e, int techo) {
        this.techo = techo;
        this.w = w; this.h = h; this.e = e;
        franja = e.cancion != null && h >= 95 ? FRANJA : 0;
        conBarras = h - franja >= 125;
        margen = Math.max(8, Math.round(w * .07f));
        suelo = h - franja - (conBarras ? 50 : 7);
        horizonte = Math.round(suelo * (conBarras ? .67f : .74f));
        noche = e.momento == NOCHE;
        cerrado = e.cielo >= CUBIERTO;
        k = noche ? .58f : 1f;
        rampas = rampas(paleta(e));
        pal = rampas[CIELO];
        t = new float[w * h];
        m = new byte[w * h];
        fijo = new byte[w * h];
        solR = Math.max(6, Math.round(Math.min(w, h * 1.1f) * .058f));
        float f = Math.max(0, Math.min(1, e.recorrido));
        solX = Math.round(w * (.13f + .50f * f));
        float alto = horizonte * (conBarras ? .62f : .55f);
        solY = Math.round(horizonte - solR * 1.1f - (float) Math.sin(Math.PI * f) * (alto - solR * .4f));
        int hueco = inicioNumeros() - solR - 4;     // entre el texto y los números
        if (solY - solR < techo + margen + altoNumero() + 3) solX = Math.min(solX, hueco);
        float sube = Math.max(0, Math.min(1, (techo + margen + 34 - (solY - solR)) / 16f));
        if (solX < hueco) solX += Math.round((hueco - solX) * sube * sube * (3 - 2 * sube));
    }

    /** Cielo que corresponde a un código del tiempo de la OMM. */
    public static int cieloDe(int c) {
        if (c >= 95) return TORMENTA;
        if (c >= 71 && c <= 77 || c == 85 || c == 86) return NIEVE;
        if (c >= 51) return LLUVIA;
        if (c == 45 || c == 48) return NIEBLA;
        if (c == 3) return CUBIERTO;
        return c == 2 ? NUBES : DESPEJADO;
    }

    static int paleta(Estado e) {
        if (e.momento == NOCHE) return e.cielo >= CUBIERTO && e.cielo != NIEVE ? 6 : 0;
        switch (e.cielo) {
            case CUBIERTO: return 7;
            case NIEBLA: return 9;
            case LLUVIA: case TORMENTA: return 5;
            case NIEVE: return 8;
            default: return e.momento;
        }
    }

    // ---------- utilidades ----------
    static float azar(int x, int y) {
        int n = x * 374761393 + y * 668265263;
        n = (n ^ (n >>> 13)) * 1274126177;
        n ^= n >>> 16;
        return (n & 0xffff) / 65535f;
    }
    static float ruido(float x, float y) {
        int xi = (int) Math.floor(x), yi = (int) Math.floor(y);
        float fx = x - xi, fy = y - yi;
        fx = fx * fx * (3 - 2 * fx); fy = fy * fy * (3 - 2 * fy);
        float a = azar(xi, yi), b = azar(xi + 1, yi), c = azar(xi, yi + 1), d = azar(xi + 1, yi + 1);
        return (a + (b - a) * fx) * (1 - fy) + (c + (d - c) * fx) * fy;
    }
    static float fbm(float x, float y) {
        return ruido(x, y) * .53f + ruido(x * 2.1f + 9, y * 2.1f) * .28f + ruido(x * 4.3f, y * 4.3f + 5) * .19f;
    }
    void pon(int x, int y, float v) { if (x >= 0 && y >= 0 && x < w && y < h) { t[y * w + x] = v; m[y * w + x] = (byte) de; } }
    float lee(int x, int y) { return t[Math.max(0, Math.min(h - 1, y)) * w + Math.max(0, Math.min(w - 1, x))]; }
    void rect(int x, int y, int an, int al, float v) {
        for (int j = y; j < y + al; j++) for (int i = x; i < x + an; i++) pon(i, j, v);
    }
    static float mezcla(float a, float b, float f) { return a + (b - a) * Math.max(0, Math.min(1, f)); }

    // ---------- pintado ----------
    /** Devuelve w*h píxeles ARGB del fotograma n. */
    public int[] pinta(int n) {
        Arrays.fill(t, 0);
        Arrays.fill(m, (byte) CIELO);
        Arrays.fill(fijo, (byte) 0);
        if (e.esqueleto) return esqueleto(n);
        if (e.pez > 0) n = e.pez / 2 % FOTOGRAMAS;     // el salto va en fotogramas sueltos: el agua sigue moviéndose
        de = CIELO; cielo(n);
        if (!cerrado) astro();
        nubes();
        if (e.faltan >= 0) avion(n);
        if (e.tema == Tema.TOKIO) cruce(n);
        else if (e.tema == Tema.OSAKA) canal(n);
        else if (e.tema == Tema.CALDES) plaza(n);
        else lago(n);
        de = CIELO;
        if (e.cielo == NIEBLA) bruma();
        if (e.cielo == LLUVIA || e.cielo == TORMENTA) lluvia(n);
        if (e.cielo == NIEVE) nieve(n);
        if (e.hayDatos) numeros();
        if (conBarras && e.temps != null) barras();
        if (franja > 0) musica();
        // Con menos trama, los planos quedan limpios y el punteado solo suaviza los bordes
        float trama = .5f;
        int[] px = new int[w * h];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) {
            float u = .5f + ((BAYER[(y & 3) * 4 + (x & 3)] + .5f) / 16f - .5f) * trama;
            int i = (int) Math.floor(t[y * w + x] + u);
            px[y * w + x] = 0xff000000 | (fijo[y * w + x] > 0 ? pal[fijo[y * w + x]] : rampas[m[y * w + x]][Math.max(0, Math.min(5, i))]);
        }
        return px;
    }

    private void lago(int n) {
        de = ROCA; montanas();
        de = BOSQUE; orillaLejana();
        if (e.tema == Tema.NAVIDAD) arbol(n);
        de = CASA; if (Tema.japones(e.tema)) casaJaponesa(); else casa(n);
        de = BOSQUE; abetos();
        de = AGUA; agua(n);
        if (!cerrado) estela(n);
        if (Tema.japones(e.tema)) torii(n);
        de = CASA; barca();
        if (e.suena()) guitarra(n);
        if (e.reyes) barcasReyes(n);
        if (e.pez > 0) pez();
        de = SUELO; primerPlano();
    }

    /** El mismo lago sin luz ni datos, con huecos donde irán el nombre, los grados y las barras. */
    private int[] esqueleto(int n) {
        for (int y = 0; y <= horizonte; y++) for (int x = 0; x < w; x++) pon(x, y, 3.2f);
        montanas(); orillaLejana(); abetos(); agua(0); primerPlano();
        // Silueta en planos lisos
        int[] px = new int[w * h];
        for (int i = 0; i < px.length; i++) {
            float v = t[i];
            int gris = i / w >= suelo || v < .3f ? 0 : i / w > horizonte ? (v > 1.9f ? 13 : 14) : v > 3.1f ? 15 : v > 1.3f ? 14 : 13;
            px[i] = 0xff000000 | tono(gris);
        }
        int hueco = 0xff000000 | tono(n % 4 < 2 ? 16 : 17);
        int a = altoNumero(), an = Math.round(a * .44f) + 3;
        bloque(px, margen, techo + margen, 66, 9, hueco);
        bloque(px, margen, techo + margen + 14, 44, 6, hueco);
        for (int i = 0; i < 2; i++) bloque(px, w - margen - an - i * (an + 5), techo + margen, an, a, hueco);
        if (conBarras) for (int i = 0; i < 24; i++) {
            int g = Math.max(2, (int) ((w - 2 * margen) / 24f * .62f)), al = 5 + Math.round(9 * (float) Math.sin(i * Math.PI / 23));
            bloque(px, Math.round(centroBarra(i) - g / 2f), baseBarras() - al, g, al, hueco);
        }
        // El botón: una tabla con el borde a trazos y el «+» en claro
        int lado = 45, x0 = (w - lado) / 2, y0 = cajaMas(), claro = 0xff000000 | pal[5], borde = 0xff000000 | pal[4];
        bloque(px, x0, y0 + 2, lado, lado, 0xff000000 | pal[0]);
        bloque(px, x0, y0, lado, lado, 0xff000000 | pal[PANEL]);
        for (int i = 3; i < lado - 3; i++) if ((i + 1) % 6 < 4) {
            punto(px, x0 + i, y0, borde); punto(px, x0 + i, y0 + lado - 1, borde);
            punto(px, x0, y0 + i, borde); punto(px, x0 + lado - 1, y0 + i, borde);
        }
        int c = lado / 2, sube = n % 4 < 2 ? 0 : 1;
        for (int k = 0; k < 2; k++) {
            int col = k == 0 ? 0xff000000 | pal[GATO2] : claro, dy = k == 0 ? 2 : 0;
            bloque(px, x0 + c - 11, y0 + c - 2 + dy - sube, 23, 5, col);
            bloque(px, x0 + c - 2, y0 + c - 11 + dy - sube, 5, 23, col);
        }
        return px;
    }
    /** Fila donde empieza el botón del «+». */
    int cajaMas() { return Math.max(techo + margen + altoNumero() + 6, horizonte - 58); }
    static final int LADO_MAS = 45;
    /** Tonos apagados entre el fondo y el segundo de la paleta. */
    private int tono(int c) {
        float f = c == 0 ? 0 : new float[]{.35f, .55f, .8f, 1.15f, 1.35f}[c - 13];
        int r = 0;
        for (int d = 0; d < 24; d += 8) {
            int a = pal[0] >> d & 255, b = pal[1] >> d & 255, q = pal[2] >> d & 255;
            r |= Math.round(f <= 1 ? mezcla(a, b, f) : mezcla(b, q, f - 1)) << d;
        }
        return r;
    }
    private void punto(int[] px, int x, int y, int c) { if (x >= 0 && y >= 0 && x < w && y < h) px[y * w + x] = c; }
    private void bloque(int[] px, int x, int y, int an, int al, int c) {
        for (int j = 0; j < al; j++) for (int i = 0; i < an; i++) {
            boolean esquina = an > 5 && al > 5 && (i == 0 || i == an - 1) && (j == 0 || j == al - 1);
            if (!esquina) punto(px, x + i, y + j, c);
        }
    }

    void cielo(int n) {
        for (int y = 0; y <= horizonte; y++) {
            float v = y / (float) horizonte;
            for (int x = 0; x < w; x++) {
                float s;
                if (cerrado) {
                    float m = fbm(x / 34f + y / 60f, y / 11f);
                    s = mezcla(.55f, 3.3f, v * v) + (m - .5f) * 2.6f * (1 - v * .6f);
                    if (e.cielo == NIEVE || e.cielo == CUBIERTO) s += .5f;
                    if (e.cielo == NIEBLA) s = 2.4f + v * 1.3f + (m - .5f);
                } else {
                    s = mezcla(noche ? .35f : 1.75f, noche ? 3.5f : 3.35f, (float) Math.pow(v, 1.5));
                    float dx = x - solX, dy = y - solY;
                    float d = (float) Math.sqrt(dx * dx + dy * dy) / solR;
                    s += (noche ? 1.9f * luz() : 1.7f) * (float) Math.exp(-(d - 1) / 2.1f);
                    s = Math.min(s, 4.3f);
                }
                t[y * w + x] = s * k;
            }
        }
        if (e.cielo == TORMENTA && n == 2) {   // relámpago
            for (int i = 0; i < (horizonte + 1) * w; i++) t[i] += .7f;
            int x = Math.round(w * .2f);
            for (int y = horizonte / 4; y < horizonte - 8; y++) {
                x += azar(y / 3, 77) > .45f ? 1 : -1;
                pon(x, y, 5); pon(x + 1, y, 5);
            }
        }
        if (noche && !cerrado) {
            int total = w * horizonte / 190;
            for (int i = 0; i < total; i++) {
                int x = (int) (azar(i, 1) * w), y = (int) (azar(i, 2) * horizonte * .8f);
                boolean parpadea = i % 5 == n;
                pon(x, y, parpadea ? 2.5f : azar(i, 3) > .5f ? 5 : 4);
                if (i % 13 == 0 && !parpadea) { pon(x - 1, y, 4); pon(x + 1, y, 4); pon(x, y - 1, 4); pon(x, y + 1, 4); pon(x, y, 5); }
            }
        }
        // pájaros
        if (!noche && !cerrado) {
            int bx = Math.round(w * .50f), by = Math.round(horizonte * .47f);
            int[][] p = {{0, 0}, {9, 4}, {-8, 5}, {16, -1}};
            for (int i = 0; i < p.length; i++) {
                int x = bx + p[i][0], y = by + p[i][1], a = (n + i) % 4 < 2 ? -1 : 0;
                pon(x, y, .6f); pon(x - 1, y + a, .6f); pon(x + 1, y + a, .6f); pon(x - 2, y + a, .6f); pon(x + 2, y + a, .6f);
            }
        }
    }

    float luz() { return (1 - (float) Math.cos(e.fase * 2 * Math.PI)) / 2; }

    void astro() {
        for (int y = -solR; y <= solR; y++) for (int x = -solR; x <= solR; x++) {
            if (x * x + y * y > solR * solR + solR * .6f) continue;
            float v = 5;
            if (noche) {
                // terminador de la fase: a la derecha si crece, a la izquierda si mengua
                double borde = Math.sqrt(Math.max(0, solR * solR - y * y)) * Math.cos(e.fase * 2 * Math.PI);
                boolean ilum = e.fase < .5f ? x >= borde : x <= -borde;
                if (!ilum) v = 1.1f;
                else {
                    float a = solR / 11f;
                    if (crater(x, y, -3 * a, -4 * a, 3.4f * a) || crater(x, y, 4 * a, 2 * a, 2.6f * a)
                        || crater(x, y, -4 * a, 5 * a, 1.8f * a) || crater(x, y, 3 * a, -6 * a, 1.5f * a)) v = 4;
                }
            }
            pon(solX + x, solY + y, v);
        }
    }
    static boolean crater(int x, int y, float cx, float cy, float r) {
        return (x - cx) * (x - cx) + (y - cy) * (y - cy) < r * r;
    }

    void nubes() {
        if (cerrado) return;
        // {x, y, tamaño} en fracciones
        float[][] c = e.cielo == NUBES
            ? new float[][]{{.10f, .50f, 1.25f}, {.52f, .56f, 1.0f}, {.88f, .66f, 1.35f}, {.33f, .30f, .8f}}
            : new float[][]{{.07f, .58f, .85f}, {.86f, .68f, .95f}};
        for (float[] a : c) {
            int cx = Math.round(a[0] * w), base = Math.round(a[1] * horizonte);
            float r = a[2] * Math.min(w, h * 1.2f) / 200f;
            float[][] bolas = {{-19, -2, 5}, {-11, -5, 7}, {0, -9, 10}, {11, -5, 8}, {20, -2, 5}, {29, 0, 3}};
            int an = Math.round(36 * r), al = Math.round(21 * r);
            for (int y = -al; y <= 2; y++) for (int x = -an; x <= an; x++) {
                float cerca = 9;
                for (float[] b : bolas) {
                    float dx = x - b[0] * r, dy = (y - b[1] * r) * 1.12f;
                    cerca = Math.min(cerca, (float) Math.sqrt(dx * dx + dy * dy) / (b[2] * r));
                }
                cerca += (fbm((cx + x) / 5f, (base + y) / 4f) - .5f) * .5f;
                if (cerca > 1 || y > 0 && azar(cx + x, y) > .4f) continue;
                float arriba = -y / (float) al;
                float v = 3.1f + arriba * 2.6f + (cerca > .8f && y < -3 ? .5f : 0);
                pon(cx + x, base + y, Math.min(5, v) * (noche ? .5f : 1));
            }
        }
    }

    float cresta(float x) {      // perfil de la montaña grande, 0..1
        float d = Math.abs(x - .34f) / (x < .34f ? .27f : .31f);
        float v = Math.max(0, 1 - d);
        v = (float) Math.pow(v, 1.12) + (ruido(x * 26, 3) - .5f) * .13f * Math.min(1, v * 4) + (ruido(x * 70, 8) - .5f) * .08f * Math.min(1, v * 4);
        return Math.max(0, v);
    }

    /** El Fuji: laderas que se abren hacia abajo y la cumbre plana. */
    float cono(float x) {
        float d = Math.abs(x - .34f) / .40f;
        return Math.min(.93f + (ruido(x * 90, 4) - .5f) * .04f, (float) Math.pow(Math.max(0, 1.03f - d), 1.75));
    }

    void montanas() {
        float alto = horizonte * .56f;
        float aire = cerrado ? 2.2f : 3.0f;
        boolean nevada = e.cielo == NIEVE || e.momento == DIA || e.momento == MANANA || e.tema != 0;
        boolean fuji = e.tema == Tema.JAPON;
        for (int x = 0; x < w; x++) {
            float fx = x / (float) w;
            // sierra del fondo
            float s2 = (.16f + .20f * (float) Math.exp(-Math.pow((fx - .86f) / .16f, 2)) + .10f * (float) Math.exp(-Math.pow((fx - .02f) / .12f, 2))
                + (fbm(fx * 13, 40) - .5f) * .13f) * horizonte;
            for (int y = horizonte - Math.round(s2); y <= horizonte; y++) {
                float b = (horizonte - y) / Math.max(1, s2);
                pon(x, y, mezcla(aire, 2.3f, b) * k);
            }
            float a = fuji ? cono(fx) * alto * 1.1f : cresta(fx) * alto;
            if (a < 1) continue;
            int cima = horizonte - Math.round(a);
            for (int y = cima; y <= horizonte; y++) {
                float b = (horizonte - y) / alto;                       // 1 en la cumbre
                float arista = .34f * w + (ruido(y / 5f, 21) - .5f) * 13 + (1 - b) * 9;
                float grano = fbm(x / 3.2f + y / 5f, y / 4f - x / 9f);
                boolean solana = (x < arista) == (solX < .34f * w || cerrado || e.momento == ALBA);
                float v = solana ? 2.55f : 1.55f;
                v += (grano - .5f) * (fuji ? .8f : 1.5f);
                if (fuji) { if (b > .62f + (ruido(x / 2.6f, 5) - .5f) * .34f) v = solana ? 4.9f : 3.5f; }
                else if (nevada && b > .42f && grano + (b - .42f) * 1.1f > .62f) v = solana ? 4.7f : 3.3f;
                v = mezcla(aire, v, b * 2.6f);
                pon(x, y, v * k);
            }
        }
    }

    void abeto(int cx, int base, int alto, float v) {
        for (int y = 0; y < alto; y++) {
            float f = y / (float) alto;
            int paso = 4;
            float ancho = alto * .23f * f + 0.4f + ((y % paso) - 1.5f) * .45f * Math.min(1, f * 3);
            int an = Math.round(ancho + (azar(cx + y, alto) - .5f) * 1.4f);
            if (y > alto - 3) an = 0;
            for (int x = -Math.max(0, an); x <= Math.max(0, an); x++) {
                float vv = v + (x < 0 && azar(cx + x, y) > .62f ? .9f * k : 0);
                if ((e.cielo == NIEVE || e.tema == Tema.NAVIDAD && azar(cx, 9) > .35f) && (y % paso) == 0 && azar(cx + x, y) > .3f) vv = 4.4f * k;
                pon(cx + x, base - alto + y, vv);
            }
        }
    }

    void orillaLejana() {
        for (int x = 0; x < w; x++) {
            float f = x / (float) w;
            float a = 3 + 6.5f * fbm(f * 9, 60) + 7 * (float) Math.pow(Math.max(0, 1 - f * 3.2f), 1.2);
            for (int y = horizonte - Math.round(a); y <= horizonte; y++) pon(x, y, (1.15f + (azar(x, y) - .5f) * .8f) * (noche ? .7f : 1));
        }
        for (int i = 0; i < w / 7; i++) {
            int x = Math.round(azar(i, 31) * w);
            abeto(x, horizonte + 1, 7 + Math.round(azar(i, 32) * 8), .55f);
        }
        for (int i = 0; i < 5; i++) abeto(Math.round(w * (.21f + i * .021f)), horizonte + 1, 9 + Math.round(azar(i, 35) * 8), .3f);
        rect(0, horizonte, w, 1, .2f);
    }

    void casa(int n) {
        int x = Math.round(w * .655f), y = horizonte - 1;
        float pared = noche ? 1.5f : cerrado ? 3.7f : e.momento == OCASO ? 4.4f : 5, lado = noche ? 1.1f : pared - .9f;
        float tejado = noche ? .2f : .55f;
        // cuerpo lateral
        rect(x + 9, y - 9, 20, 9, lado);
        // tejado
        for (int j = 0; j < 7; j++) rect(x + 5 + (6 - j) / 2, y - 16 + j, 26 - (6 - j) / 2, 1, tejado);
        // hastial
        for (int j = 0; j < 7; j++) rect(x + 5 - j * 5 / 6, y - 16 + j, 1 + j * 10 / 6, 1, pared);
        rect(x, y - 9, 11, 9, pared);
        for (int j = 0; j < 8; j++) { pon(x + 5 - j * 5 / 6 - 1, y - 16 + j, tejado); pon(x + 5 - j * 5 / 6, y - 17 + j, tejado); }
        // chimenea y humo
        rect(x + 22, y - 20, 3, 5, tejado);
        if (!cerrado || e.cielo == NIEVE) for (int i = 0; i < 7; i++) {
            int hx = x + 23 + Math.round((float) Math.sin((i + n) * 1.57f) * 1.2f + i * .5f);
            if ((i + n) % 4 != 0) pon(hx, y - 22 - i * 2, noche ? 2.2f : 4.4f);
        }
        if (e.cielo == NIEVE || e.tema == Tema.NAVIDAD) rect(x + 6, y - 17, 22, 2, noche ? 4 : 5);
        // ventanas: encendidas de noche, al anochecer, con mal tiempo, con música o a mano
        boolean encendida = e.encendida(), viva = encendida && (e.luces == 1 || e.suena());
        float vent = encendida ? 5 : noche ? .3f : .6f;
        int[] vx = {x + 4, x + 14, x + 22};
        for (int v : vx) {
            if (encendida && !noche) rect(v - 1, y - 7, 5, 5, .7f);
            rect(v, y - 6, 3, 3, vent);
            if (viva) for (int j = 0; j < 9; j++) fija(v + j % 3, y - 6 + j / 3, SOL);
        }
        if (viva) fija(x + 5, y - 11, SOL);
        pon(x + 5, y - 11, vent);
        if (e.tema == Tema.NAVIDAD) for (int i = 0; i < 9; i++) luz(x + 5 + i * 3, y - 9 + (i % 2), i + n);
        embarcadero(x, y);
    }
    void embarcadero(int x, int y) {
        rect(x - 10, y + 1, 50, 1, .1f);
        for (int i = 0; i < 5; i++) rect(x - 8 + i * 9, y + 1, 1, 3, .1f);
    }

    // ---------- temas ----------
    private static final int[] LUCES = {ROJO, SOL, HOJA, LLUEVE};
    /** Bombilla de colores; con i + n cambia en cada fotograma. */
    private void luz(int x, int y, int i) { fija(x, y, LUCES[i & 3]); }

    void arbol(int n) {
        int x = Math.round(w * .575f), a = Math.round(30 * Math.min(1, horizonte / 85f)), y = horizonte - a;
        abeto(x, horizonte + 1, a, .7f);
        for (int j = 4; j < a - 4; j += 3) {
            int an = Math.round(j * .2f);
            for (int q = -an; q <= an; q += 3) luz(x + q + (j / 3) % 2, y + j + 1, j / 3 + q + 40 + n);
        }
        for (int[] p : new int[][]{{0, -2}, {-1, -1}, {0, -1}, {1, -1}, {-2, 0}, {-1, 0}, {0, 0}, {1, 0}, {2, 0}, {-1, 1}, {1, 1}}) fija(x + p[0], y + p[1], SOL);
    }

    void avion(int n) {
        // Cuanto menos falta, más lejos ha llegado
        int x = Math.round(w * (.52f - .30f * Math.min(1, e.faltan / 45f))), y = Math.round(techo + margen + (horizonte - techo) * .43f);
        for (int i = 2; i < x; i++) if ((i + n) % 5 != 0 && azar(i, 131) > (x - i) / (float) x * .9f) pon(x - i, y + 3 + (i % 7 == 0 ? 1 : 0), noche ? 3.2f : 5);
        pega(Tema.avion(n % 2 == 0), x, y);
    }

    void torii(int n) {
        int cx = Math.round(w * .19f), y = horizonte + Math.round((suelo - horizonte) * .34f);
        int alto = Math.max(14, Math.min(32, Math.round((suelo - horizonte) * .62f))), an = Math.round(alto * .5f);
        float v = noche ? 2.7f : cerrado ? 2.8f : 3.1f;
        // El reflejo, roto por el agua
        de = LACA;
        for (int j = 1; j < alto * .55f && y + j < suelo; j++) {
            int dx = Math.round((float) Math.sin(j * 1.3f + n * 1.57f) * (.5f + j * .08f));
            if ((j + n) % 4 == 3) continue;
            for (int l = -1; l <= 1; l += 2) rect(cx + l * (an - 4) - 1 + dx, y + j, 3, 1, v * .72f);
        }
        int c = y - alto;
        for (int l = -1; l <= 1; l += 2) {
            rect(cx + l * (an - 4) - 1, c + 4, 3, alto - 3, v);
            rect(cx + l * (an - 4) + 1, c + 4, 1, alto - 3, v - .8f);
            rect(cx + l * (an - 4) - 2, y - 1, 5, 2, .3f);
        }
        rect(cx - an + 1, c + 9, 2 * an - 1, 2, v);
        rect(cx - 1, c + 4, 3, 5, v - .6f);
        // El dintel, con las puntas hacia arriba y el tejadillo oscuro
        for (int x = -an - 3; x <= an + 3; x++) {
            int sube = Math.abs(x) > an + 1 ? 2 : Math.abs(x) > an - 3 ? 1 : 0;
            pon(cx + x, c - sube, .3f); pon(cx + x, c + 1 - sube, .5f);
            pon(cx + x, c + 2 - sube, v + .4f); pon(cx + x, c + 3 - sube, v);
        }
    }

    void casaJaponesa() {
        int x = Math.round(w * .655f), y = horizonte - 1;
        boolean on = e.encendida(), viva = on && (e.luces == 1 || e.suena());
        float papel = on ? 5 : noche ? 1.2f : cerrado ? 3.8f : 4.8f, palo = noche ? .2f : .7f;
        rect(x + 1, y - 9, 28, 9, papel);
        if (on) for (int j = y - 8; j < y - 2; j++) for (int i = x + 2; i < x + 28; i++) if (viva || noche) fija(i, j, SOL);
        for (int i = 0; i <= 28; i += 4) { rect(x + 1 + i, y - 9, 1, 9, palo); for (int j = y - 9; j < y; j++) fija(x + 1 + i, j, 0); }
        for (int i = 1; i < 30; i++) { pon(x + i, y - 5, palo); fija(x + i, y - 5, 0); pon(x + i, y - 1, 1.3f); fija(x + i, y - 1, 0); }
        de = ROCA;
        float teja = noche ? 0 : .3f;
        for (int j = 0; j < 8; j++) {
            int an = 8 + Math.round(j * j * .16f + j * .45f);
            for (int i = -an; i <= an; i++) pon(x + 15 + i, y - 17 + j, teja + (j == 7 ? 2.2f : (i & 3) == 0 ? .9f : 0));
        }
        rect(x + 6, y - 18, 19, 1, teja + 2.6f);
        for (int l = -1; l <= 1; l += 2) { pon(x + 15 + l * 9, y - 19, teja + 2.6f); pon(x + 15 + l * 20, y - 11, teja + 2.2f); pon(x + 15 + l * 21, y - 12, teja + 2.2f); }
        de = CASA;
        for (int l = 0; l < 2; l++) {     // farolillos
            int fx = l == 0 ? x - 4 : x + 32;
            pon(fx + 1, y - 10, .2f);
            for (int j = 0; j < 5; j++) for (int i = 0; i < 3; i++) if (i == 1 || j > 0 && j < 4) fija(fx + i, y - 9 + j, on && i == 1 && j > 0 && j < 4 ? GATO : ROJO);
        }
        embarcadero(x, y);
    }

    // ---------- Tokio: el cruce de Shibuya desde la ventana de un piso alto ----------
    private static final int[] NEON = {ROSA, CIAN, SOL, ROJO, HOJA, GATO};
    /** Fila del horizonte visto desde arriba. La altura del piso es la unidad de medida de todo lo demás. */
    private int lejos() { return Math.round(suelo * .385f); }
    private float focoY() { return (suelo - lejos()) * 1.13f; }
    private int px(float x, float z) { return Math.round(w * .5f + w * .565f * x / z); }
    /** Fila de un punto a una altura a (0 la calle, 1 nuestro piso) y a distancia z. */
    private int py(float a, float z) { return Math.round(lejos() + focoY() * (1 - a) / z); }

    /** Centro del cruce, y calles que salen de él: ángulo y media anchura. */
    private static final float CZ = 1.72f;
    private static final float[][] CALLES = {{176, .27f}, {4, .27f}, {118, .19f}, {58, .19f}, {268, .30f}};
    private static final float CEBRA0 = .43f, CEBRA1 = .60f;

    void cruce(int n) {
        boolean on = e.encendida();
        ciudadLejos();
        pavimento(n, on);
        // De lejos a cerca: {x0, x1, z, fondo, alto, pantalla (0 no, 1 grande, 2 rótulos)}
        float[][] casas = {
            {-3.6f, -2.2f, 3.3f, .5f, 1.02f, 0}, {-1.95f, -1.2f, 3.4f, .5f, 1.16f, 2}, {1.35f, 2.0f, 3.4f, .5f, 1.10f, 2}, {2.2f, 3.5f, 3.2f, .5f, .98f, 0},
            {-.25f, .32f, 3.1f, .4f, 1.0f, 0},
            {-2.7f, -1.72f, 2.42f, .6f, .93f, 2}, {1.70f, 2.8f, 2.42f, .6f, 1.07f, 2},
            {-1.62f, -.84f, 2.36f, .6f, .80f, 1}, {.86f, 1.6f, 2.34f, .6f, .74f, 1},
            {-.36f, .36f, 2.45f, .5f, .86f, 3},
            {-2.4f, -1.16f, 1.42f, .5f, .50f, 2}, {1.16f, 2.4f, 1.38f, .5f, .44f, 2},
        };
        for (int i = 0; i < casas.length; i++) edificio(casas[i], i, on, n);
        if (e.pez > 0) coches();
        gente(n);
        ventana(n);
    }

    /** Hasta donde alcanza la vista: tejados pequeños, alguna torre y la roja. */
    private void ciudadLejos() {
        int hz = lejos(), fin = py(0, 2.6f);
        float z = suelo / 155f;
        de = ROCA;
        for (int fila = 0; fila < 5; fila++) for (int x = -4, i = 0; x < w; i++) {
            int an = 5 + (int) (azar(i, 181 + fila) * 6) + fila, base = hz + 3 + fila * Math.round(4 * z);
            int a = Math.round((4 + azar(i, 191 + fila) * (fila < 2 ? 15 : 8)) * z);
            float v = noche ? 1.25f - fila * .15f + azar(i, 201 + fila) * .3f : 3.1f - fila * .22f - azar(i, 201 + fila) * .4f;
            for (int y = base - a; y <= fin; y++) for (int q = 0; q < an; q++) {
                boolean cristal = q % 2 == 1 && (y - base + a) % 3 == 1 && azar(x + q, y + fila * 9) > .5f;
                de = ROCA;
                pon(x + q, y, cristal && !noche ? v - .7f : v);
                if (x + q >= 0 && x + q < w && y < h) fija(x + q, y, cristal && noche && azar(x + q, y) > .25f ? (azar(y, x + q) > .2f ? SOL : CIAN) : 0);
            }
            x += an;
        }
        int tx = Math.round(w * .70f), ta = Math.round(30 * z);
        de = LACA;
        for (int j = 0; j < ta; j++) {
            float f = j / (float) ta;
            int an = Math.round(5 * f * f * f + f);
            for (int i = -an; i <= an; i++) if (an < 2 || Math.abs(i) == an || (i + j & 1) == 0) { pon(tx + i, hz + 4 - ta + j, noche ? 3.4f : 3); fija(tx + i, hz + 4 - ta + j, 0); }
        }
    }

    private void pavimento(int n, boolean on) {
        boolean moja = e.cielo == LLUVIA || e.cielo == TORMENTA;
        for (int y = py(0, 2.7f); y < h; y++) {
            float z = focoY() / Math.max(1, y - lejos());
            for (int x = 0; x < w; x++) {
                float mx = (x + .5f - w * .5f) * z / (w * .565f), mz = z - CZ, r = (float) Math.sqrt(mx * mx + mz * mz);
                boolean calzada = r < CEBRA0, raya = false;
                for (float[] c : CALLES) {
                    double g = Math.toRadians(c[0]);
                    float al = (float) (mx * Math.cos(g) + mz * Math.sin(g)), tr = (float) (mz * Math.cos(g) - mx * Math.sin(g));     // a lo largo y a través
                    if (al < 0 || Math.abs(tr) > c[1]) continue;
                    calzada = true;
                    if (al > CEBRA0 && al < CEBRA1) raya |= franja(tr, .075f);
                    else if (al > CEBRA1 + .05f && Math.abs(tr) < .012f) raya |= franja(al, .12f);
                }
                // La diagonal
                float a = mx * .80f + mz * .60f, b = mz * .80f - mx * .60f;
                if (Math.abs(b) < .10f && Math.abs(a) < .52f) raya = franja(a, .085f);
                float s = noche ? (calzada ? .75f : 1.5f) : cerrado ? (calzada ? 1.5f : 2.7f) : calzada ? 1.7f : 3.1f;
                if (e.cielo == NIEVE && !calzada) s = 4;
                if (raya) s = noche ? 4 : 4.7f;
                else s += (azar(x, y) - .5f) * .25f;
                if (on && noche) s += .8f * (float) Math.exp(-Math.max(0, y - py(0, 2.36f)) / 9f);     // luz de las pantallas
                de = SUELO;
                pon(x, y, s);
                fija(x, y, 0);
                if (on && (noche || moja) && !raya) {     // y su color, en el suelo
                    float cae = (y - py(0, 2.4f)) / (float) (suelo - py(0, 2.4f));
                    // Rayas verticales bajo cada luz: largas si está mojado, apenas un halo si no
                    float raya2 = azar(x, 212) * (moja ? 1 : .32f);
                    if (cae < raya2 && azar(x, 213) > .55f && azar(x / 2, y / 2 + n * 3) > .35f + cae * .6f) fija(x, y, NEON[(int) (azar(x / 9, 211) * 6)]);
                }
            }
        }
    }
    private static boolean franja(float v, float paso) { float q = v / paso + 50; return q - (int) q < .52f; }

    private void edificio(float[] c, int i, boolean on, int n) {
        float z = c[2], alto = c[4];
        int x0 = px(c[0], z), x1 = px(c[1], z), arriba = py(alto, z), abajo = py(0, z), tipo = (int) c[5];
        float v = noche ? .55f + azar(i, 221) * .6f : (cerrado ? 2.1f : 2.5f) + azar(i, 221) * 1.1f;
        // El lado que da al centro
        float xl = c[0] > 0 ? c[0] : c[1];
        if (c[0] > 0 || c[1] < 0) {
            int a = px(xl, z), b = px(xl, z + c[3]), paso = b > a ? 1 : -1;
            for (int x = a; x != b; x += paso) {
                float f = (x - a) / (float) (b - a), zz = 1 / ((1 - f) / z + f / (z + c[3]));
                int t0 = py(alto, zz), t1 = py(0, zz);
                for (int y = t0; y <= t1; y++) {
                    float fa = (t1 - y) / (float) Math.max(1, t1 - t0) * alto * 17, fq = f * 6;
                    boolean cristal = fa - (int) fa > .45f && fq - (int) fq > .35f && fa > 1.5f;
                    muro(x, y, v - .55f, cristal, i, on);
                    if (fa < 1.3f && on) fija(x, y, NEON[((int) fq + i) % 6]);
                }
            }
        }
        // Tejado, que se ve si es más bajo que nosotros
        if (alto < 1) {
            int fondo = py(alto, z + c[3]);
            for (int y = fondo; y < arriba; y++) {
                float f = (arriba - y) / (float) Math.max(1, arriba - fondo);
                int a = Math.round(mezcla(x0, px(c[0], z + c[3]), f)), b = Math.round(mezcla(x1, px(c[1], z + c[3]), f));
                de = ROCA;
                for (int x = a; x <= b; x++) { boolean aire = azar((x - a) / 4, y / 2 + i * 7) > .72f; pon(x, y, e.cielo == NIEVE ? 4.6f : v + (aire ? -.4f : .5f)); fija(x, y, 0); }
            }
        }
        for (int y = arriba; y <= abajo; y++) for (int x = x0; x < x1; x++) {
            int fy = y - arriba, fx = x - x0;
            muro(x, y, y == arriba ? v + 1 : v, fy > 1 && fy % 3 != 0 && fx % 3 != 0 && y < abajo - 4, i, on);
            if (y > abajo - 4) { if (y == abajo - 3) fija(x, y, on ? NEON[(i + fx / 7) % 6] : PANEL); else if (on && fx % 4 != 0) fija(x, y, azar(fx / 4, i) > .4f ? SOL : NUBE); }
        }
        int an = x1 - x0, al = abajo - arriba;
        if (tipo == 3) pantallaGrande(x0, arriba, an, al, on, n);
        if (tipo == 1) pantalla(x0 + 3, arriba + 3, an - 6, Math.round(al * .42f), i, on, n);
        if (tipo > 0 && tipo < 3) for (int k = 0; k < 3; k++) {
            int ra = Math.max(3, Math.min(7, an / 5)), rl = Math.round(al * (.34f + .2f * azar(k, i + 231)));
            int rx = tipo == 1 ? x0 + 2 + k * (an - ra - 4) / 2 : x0 + 2 + k * (an - ra - 4) / 2, ry = tipo == 1 ? arriba + Math.round(al * .52f) : arriba + 4 + k * 3;
            if (tipo == 1) rl = Math.round(al * .32f);
            rotulo(rx, ry, ra, rl, NEON[(i * 2 + k * 5) % 6], !on || (n + k + i) % 4 == 0 && azar(i, k + 241) > .7f);
        }
    }
    private void muro(int x, int y, float v, boolean cristal, int i, boolean on) {
        if (x < 0 || x >= w || y < 0 || y >= h) return;
        de = ROCA;
        pon(x, y, Math.max(0, v)); fija(x, y, 0);
        if (!cristal) return;
        float r = azar(x / 3 + i * 31, y / 3);
        if (noche && e.luces != 2 && r > .52f) fija(x, y, r > .93f ? CIAN : SOL);
        else { de = AGUA; pon(x, y, noche ? .6f : r > .8f ? 4.3f : 2.1f); }
    }
    private void rotulo(int x, int y, int an, int al, int color, boolean apagado) {
        for (int j = 0; j < al; j++) for (int q = 0; q < an; q++) {
            boolean trazo = q > 0 && q < an - 1 && j > 0 && j < al - 1 && j % 4 != 0 && azar(x + q, y + j) > .45f;
            fija(x + q, y + j, trazo ? (apagado ? NUBE3 : color == SOL || color == CIAN ? PANEL : NUBE) : apagado ? PANEL : color);
        }
    }
    /** Anuncios abstractos: ondas y círculos que se mueven. */
    private void pantalla(int x, int y, int an, int al, int i, boolean on, int n) {
        int a = NEON[(i * 5 + 1) % 6], b = NEON[(i * 5 + 3) % 6];
        for (int j = -1; j <= al; j++) for (int q = -1; q <= an; q++) {
            boolean marco = j < 0 || q < 0 || j == al || q == an;
            float d = i % 2 == 0 ? j - al * .55f - (float) Math.sin(q * .45f + n * 1.57f) * al * .22f : 5 - (float) Math.hypot(q - an * .5f, (j - al * .5f) * 1.1f);
            fija(x + q, y + j, marco || !on ? PANEL : d > 1.2f ? b : d > 0 ? NUBE : a);
        }
    }
    /** La del edificio del centro; con música enseña la portada. */
    private void pantallaGrande(int x0, int y0, int an, int al, boolean on, int n) {
        int m = 2, pa = an - 2 * m, pl = Math.round(al * .66f), x = x0 + m, y = y0 + 3;
        int[] c = e.cancion == null ? null : e.cancion.portada;
        if (c == null || !on) { pantalla(x, y, pa, pl, 3, on, n); return; }
        float mn = 1, mx = 0;
        for (int q : c) { mn = Math.min(mn, luzDe(q)); mx = Math.max(mx, luzDe(q)); }
        de = CIELO;
        for (int j = -1; j <= pl; j++) for (int q = -1; q <= pa; q++) {
            fija(x + q, y + j, 0);
            // Se recorta a lo alto o a lo ancho para no deformarla
            float lado = Math.max(pa, pl);
            int cx = (int) ((q + (lado - pa) / 2) / lado * PORTADA), cy = (int) ((j + (lado - pl) / 2) / lado * PORTADA);
            boolean marco = j < 0 || q < 0 || j == pl || q == pa;
            pon(x + q, y + j, marco ? 0 : 1 + 4 * (luzDe(c[Math.max(0, Math.min(PORTADA - 1, cy)) * PORTADA + Math.max(0, Math.min(PORTADA - 1, cx))]) - mn) / Math.max(.15f, mx - mn));
        }
        if (e.suena()) notas(x + pa - 4, y + 4, n);
    }

    /** Una persona vista desde arriba: cabeza, ropa y, si llueve, el paraguas. */
    private void persona(float x, float z, int i) {
        int a = px(x, z), b = py(0, z), alto = z < 1.5f ? 4 : 3, an = z < 1.35f ? 2 : 1;
        if (b >= suelo) return;
        boolean moja = e.cielo == LLUVIA || e.cielo == TORMENTA || e.cielo == NIEVE;
        int ropa = (int) (azar(i, 251) * 9);
        for (int j = 0; j < alto; j++) for (int q = 0; q < an; q++) {
            de = SUELO;
            fija(a + q, b - j, 0); pon(a + q, b - j, j == alto - 1 ? .2f : noche ? .3f : .5f);
            if (j > 0 && j < alto - 1 && ropa < 6) fija(a + q, b - j, ropa < 2 ? NUBE2 : ropa == 2 ? ROJO2 : ropa == 3 ? GATO2 : ropa == 4 ? NUBE3 : ROSA);
        }
        if (moja) for (int q = -1; q <= an; q++) fija(a + q, b - alto + 1, i % 3 == 0 ? NUBE : NEON[i % 6]);
    }
    /** Filas que cruzan en los dos sentidos: en cuatro fotogramas cada uno llega a donde estaba el de delante. */
    private void gente(int n) {
        int id = 0;
        boolean pasan = e.pez == 0;
        float hueco = .11f;
        for (int c = 0; c <= CALLES.length; c++) {
            boolean diagonal = c == CALLES.length;
            double g = diagonal ? 0 : Math.toRadians(CALLES[c][0]);
            int filas = diagonal ? 4 : 3;
            float medio = diagonal ? .50f : CALLES[c][1] + .06f;
            for (int f = 0; f < filas; f++) {
                float fuera = diagonal ? -.085f + f * .056f : CEBRA0 + .03f + f * .05f, sentido = f % 2 == 0 ? 1 : -1;
                for (float s = -medio + azar(f, c + 261) * hueco; s < medio; s += hueco) {
                    id++;
                    if (azar(id, 271) > (diagonal ? .5f : .42f)) continue;
                    float t = pasan ? s + sentido * hueco * n / 4 : Math.signum(s) * (medio + .03f + azar(id, 281) * .09f);     // con coches, esperan en la acera
                    if (diagonal) persona(t * .80f - fuera * .60f, CZ + t * .60f + fuera * .80f, id);
                    else persona((float) (fuera * Math.cos(g) - t * Math.sin(g)), CZ + (float) (fuera * Math.sin(g) + t * Math.cos(g)), id);
                }
            }
        }
        for (int i = 0; i < 46; i++) {     // y los que van por las aceras
            float x = -1.1f + 2.2f * azar(i, 291), z = 1.2f + 1.05f * azar(i, 292), r = (float) Math.hypot(x, z - CZ);
            if (r > .62f && Math.abs(z - CZ) > .34f) persona(x + (i % 2 == 0 ? 1 : -1) * n * .006f, z, 500 + i);
        }
    }

    /** Al tocar la calle, el semáforo da paso a los coches. */
    private void coches() {
        int[] color = {NUBE, SOL, ROJO, HOJA, CIAN, NUBE2};
        for (int i = 0; i < 6; i++) {
            boolean ida = i % 2 == 0;
            float z = CZ + (ida ? -.13f : .12f), x = (ida ? 1 : -1) * (-2.3f + (e.pez - 1) * .36f + (i / 2) * .62f);
            int a = px(x, z), b = py(0, z), an = Math.round(w * .072f), al = 4;
            for (int j = 0; j <= al; j++) for (int q = 0; q < an; q++) {
                if ((j == 0 || j == al) && (q == 0 || q == an - 1)) continue;
                boolean techo = j < 2 && q > 2 && q < an - 3;
                if (j == 0 && !techo) continue;
                fija(a + q, b - al + j, j == al ? (q % (an - 5) == 2 ? PANEL : color[i]) : j == 1 && techo ? PANEL : color[i]);
            }
            int morro = ida ? a + an : a - 1;
            for (int q = 0; q < (noche ? 7 : 1); q++) if (q == 0 || azar(q, e.pez) > q * .1f) fija(morro + (ida ? q : -q), b - 1, SOL);
            fija(ida ? a : a + an - 1, b - 2, ROJO);
        }
    }

    /** El ventanal: dos montantes finos, el alféizar y, si llueve, gotas en el cristal. */
    private void ventana(int n) {
        for (int y = 0; y < suelo; y++) for (int x = 0; x < w; x++) {     // un brillo en diagonal
            float q = (x + y * .55f) / w;
            if (q > .50f && q < .60f || q > .63f && q < .655f) t[y * w + x] += noche ? .1f : .16f;
        }
        if (e.cielo == LLUVIA || e.cielo == TORMENTA) for (int i = 0; i < w / 5; i++) {
            int x = Math.round(azar(i, 301) * w), y = Math.round(azar(i, 302) * suelo), cae = i % 5 == 0 ? n * 3 : 0;
            de = CIELO;
            for (int j = 0; j < (i % 5 == 0 ? 7 : 2); j++) if (y + cae + j < suelo - 3) { fija(x, y + cae + j, 0); pon(x, y + cae + j, i % 5 == 0 && j < 5 ? 2.6f : 4.4f); }
        }
        de = SUELO;
        for (int k = 0; k < 2; k++) {
            int x = Math.round(w * (k == 0 ? .345f : .64f));
            for (int y = 0; y < suelo; y++) for (int q = 0; q < 3; q++) { fija(x + q, y, 0); pon(x + q, y, q == 0 ? (noche ? 1.4f : 1.9f) : .1f); }
        }
        for (int y = suelo - 3; y < h; y++) for (int x = 0; x < w; x++) { fija(x, y, 0); pon(x, y, y == suelo - 3 ? (noche ? 2 : 3) : y < suelo + 1 ? .9f : 0); }
    }

    // ---------- Osaka: el canal de Dotonbori desde un puente ----------
    /** Cada edificio llega hasta donde el siguiente se ve a esta escala (PASO); FONDO: donde acaban; ORILLA: donde empieza el paseo. */
    private static final float PASO = .68f, FONDO = .11f, ORILLA = .70f;
    private int horizonteCanal() { return Math.round(suelo * .56f); }
    /** Escala de la fachada en una columna: 1 en el borde del dibujo, 0 en el punto de fuga. */
    private float escala(int x) { return Math.abs(x - w * .5f) / (w * .5f); }
    /** Lo que queda el paseo por debajo de los ojos, en el borde. */
    private float ojos() { return (suelo - horizonteCanal()) * .5f; }

    void canal(int n) {
        int hz = horizonteCanal(), v = w / 2;
        float z = suelo / 155f, E = ojos();
        boolean on = e.encendida();
        // Al fondo, edificios y otro puente
        for (int i = -4; i <= 4; i++) {
            int a = Math.round((16 + azar(i, 311) * 17) * z), x = v + i * 7 - 3;
            de = ROCA;
            for (int y = hz - a; y <= hz; y++) for (int q = 0; q < 7; q++) {
                boolean cristal = q % 2 == 1 && (y - hz + a) % 3 == 2 && azar(x + q, y) > .45f;
                pon(x + q, y, noche ? .9f + (i & 1) * .3f : cristal ? 1.7f : 3 - (i & 1) * .4f);
                if (cristal && noche && on) fija(x + q, y, SOL);
            }
        }
        for (int x = 0; x < w; x++) fachada(x, z, E, on, n);
        for (int k = 4; k >= 0; k--) for (int l = 0; l < 2; l++) rotulos(k, l, z, on, n);
        pulpo(on, n, z);
        int medio = Math.round(w * .5f * .24f), py = hz - Math.round(3 * z);
        de = LACA;
        for (int x = -medio; x <= medio; x++) {
            int sube = Math.round(3 * z * (1 - x * x / (float) (medio * medio)));
            for (int j = 0; j < 4; j++) { fija(v + x, py - sube + j, 0); pon(v + x, py - sube + j, j == 0 ? 4 : noche ? 2.3f : 3); }
            if (x % 3 == 0) { fija(v + x, py - sube - 1, on ? SOL : 0); pon(v + x, py - sube - 1, 1); }
        }
        agua(n, E, on);
        farolillos(on, n);
        barcaTuristica(n);
    }

    private void fachada(int x, float z, float E, boolean on, int n) {
        float d = escala(x);
        if (d < FONDO) return;
        int l = x < w / 2 ? 0 : 1, hz = horizonteCanal();
        float prof = (float) (Math.log(Math.min(1, d)) / Math.log(PASO));
        int k = (int) prof;
        float q = prof - k;                                  // por dónde va dentro del edificio, de 0 a 1
        float alto = (31 + azar(k * 2 + l, 321) * 17) * z;
        int cima = Math.round(hz - alto * d), pie = Math.round(hz + E * d);
        float muro = (noche ? .4f + azar(k + 9 * l, 322) * .7f : (cerrado ? 1.8f : 2.2f) + azar(k + 9 * l, 322) * 1.3f) - (l == 1 && !noche ? .5f : 0);
        int tienda = NEON[(k + l * 2 + 1) % 6];
        for (int y = cima; y <= pie; y++) {
            float a = (hz - y) / d + E;                      // altura desde el paseo, igual en toda la fachada
            de = ROCA;
            fija(x, y, 0);
            pon(x, y, y == cima ? muro + 1.1f : q < .04f ? Math.max(0, muro - .7f) : muro);
            if (a < E * .62f) {                              // los restaurantes del paseo
                float hueco = q * 4;
                if (a > E * .50f) fija(x, y, on ? tienda : PANEL);
                else if (a > 1.5f && hueco - (int) hueco > .16f) { if (on) fija(x, y, azar((int) hueco + k * 7, l + 331) > .35f ? SOL : GATO); else pon(x, y, .5f); }
            } else {
                float fa = a / 5.5f, fq = q * 6;
                if (fa - (int) fa > .42f && fq - (int) fq > .3f && y > cima + 1) {
                    boolean luz = azar((int) fa + k * 17, (int) fq + l * 40) > (noche ? .5f : .8f);
                    if (noche && luz && on) fija(x, y, SOL);
                    else { de = AGUA; pon(x, y, noche ? .7f : luz ? 4.2f : 1.7f); }
                }
            }
        }
    }

    /** Los rótulos que salen de las fachadas, de cara a quien mira. */
    private void rotulos(int k, int l, float z, boolean on, int n) {
        for (int i = 0; i < 2; i++) {
            float d = (float) Math.pow(PASO, k + (i == 0 ? .72f : .25f));
            if (d < .16f) return;
            int pared = Math.round(w * .5f + (l == 0 ? -d : d) * w * .5f), an = Math.max(2, Math.round((i == 0 ? 14 : 11) * d)), al = Math.max(4, Math.round((i == 0 ? 26 : 12) * d * z));
            int x = l == 0 ? pared : pared - an, y = horizonteCanal() - Math.round((i == 0 ? 30 : 10 + 10 * azar(k, l + 341)) * d * z);
            rotulo(x, y, an, al, NEON[(k * 5 + l * 2 + i * 3 + 1) % 6], !on || (n + k + i * 2) % 4 == 0 && azar(k + l * 5, i + 342) > .65f);
        }
    }

    /** Un pulpo de cartón piedra en la fachada, que mueve los brazos. */
    private void pulpo(boolean on, int n, float z) {
        int cx = Math.round(w * .835f), cy = horizonteCanal() - Math.round(13 * z), r = Math.max(3, Math.round(7 * z));
        for (int j = -r; j <= r * 2; j++) for (int i = -r * 2; i <= r * 2; i++) {
            boolean cabeza = i * i + j * j * 1.2f <= r * r, brazo = false;
            if (j > 0) for (int b = -3; b <= 3; b += 2) {
                float bx = b * (r * .28f + j * .22f) + (float) Math.sin(j * .8f + n * 1.57f + b) * 1.2f;
                if (Math.abs(i - bx) < 1.05f && j < r * 1.7f - Math.abs(b) * .5f) brazo = true;
            }
            if (cabeza || brazo) fija(cx + i, cy + j, !on ? ROJO2 : cabeza && i * i + (j + 2) * (j + 2) < r * r * .55f || brazo && j % 3 == 0 ? ROJO : ROJO2);
        }
        for (int l = -1; l <= 1; l += 2) { fija(cx + l * 2, cy, NUBE); fija(cx + l * 2, cy + 1, PANEL); }
    }

    /** El agua devuelve lo que tiene encima, en franjas que se mueven, y a los lados el paseo. */
    private void agua(int n, float E, boolean on) {
        int hz = horizonteCanal();
        for (int y = hz + 1; y < h; y++) for (int x = 0; x < w; x++) {
            float d = escala(x);
            int pie = Math.round(hz + E * d);
            if (y <= pie && d >= FONDO) continue;
            float p = (y - hz) / E, lado = d / p;
            fijo[y * w + x] = 0;
            if (lado > ORILLA) {     // el paseo
                de = SUELO;
                float v = noche ? 1.5f : cerrado ? 2.6f : 3;
                if (lado < ORILLA + .035f / p + .02f) v = noche ? 2.8f : 4.4f;
                else if (on && noche && azar(x, y) > .5f) v += .8f;
                pon(x, y, v);
                continue;
            }
            int onda = Math.round((float) Math.sin(y * 1.7f + n * 1.57f) * (.6f + p * .9f)), xx = Math.max(0, Math.min(w - 1, x + onda));
            int src = 2 * Math.round(hz + E * Math.max(0, escala(xx) - .02f)) - y - Math.round(2 * p);
            float s = noche ? .75f : cerrado ? 1.7f : 2.1f, quiebra = ruido(x / 7f + n * .5f, y * 1.9f);
            de = AGUA;
            if (src > 0) {
                int o = src * w + xx;
                boolean llega = quiebra > .22f + .3f * Math.max(0, p - .6f);
                if (llega && fijo[o] > 0 && fijo[o] != PANEL) { pon(x, y, s); fija(x, y, fijo[o]); continue; }
                s = mezcla(s, t[o], llega ? .55f : .2f);
                if (llega && m[o] != CIELO) de = m[o];
            }
            pon(x, y, Math.max(0, s + (quiebra - .5f) * .9f));
        }
        // La barandilla desde la que se mira
        de = SUELO;
        for (int y = suelo - 1; y < h; y++) for (int x = 0; x < w; x++) { fija(x, y, 0); pon(x, y, y == suelo - 1 ? (noche ? 2 : 3) : y < suelo + 2 ? .9f : 0); }
    }

    /** Una fila de farolillos a cada orilla, colgados sobre el borde. */
    private void farolillos(boolean on, int n) {
        for (int l = -1; l <= 1; l += 2) for (float p = 1.62f; p > .3f; p *= .84f) {
            int x = Math.round(w * .5f + l * ORILLA * 1.06f * p * w * .5f), y = horizonteCanal() + Math.round(ojos() * p * .24f);
            int r = p > 1.1f ? 2 : p > .6f ? 1 : 0;
            for (int j = -r; j <= r; j++) for (int i = -Math.min(1, r); i <= Math.min(1, r); i++)
                fija(x + i, y + j, r == 2 && Math.abs(j) == 2 ? (i == 0 ? PANEL : ROJO2) : on && i == 0 ? GATO : ROJO);
        }
    }

    /** El barco de paseo. Espera en medio del canal; al tocar el agua se acerca y pasa por debajo. */
    private void barcaTuristica(int n) {
        float p = e.pez > 0 ? .55f * (float) Math.pow(1.2f, e.pez) : .72f, E = ojos();
        int y = horizonteCanal() + Math.round(E * p * 1.05f) + (e.pez == 0 && n % 4 > 1 ? 1 : 0), an = Math.max(5, Math.round(w * .075f * p)), al = Math.max(3, Math.round(7 * p * suelo / 155f));
        int cx = Math.round(w * .5f);
        boolean luz = noche || cerrado;
        for (int j = 0; j < al; j++) for (int i = -an; i <= an; i++) {
            int yy = y - al + j;
            if (yy >= suelo - 1) continue;
            float f = j / (float) al;
            if (f > .5f && Math.abs(i) > an - (f - .5f) * an * .5f) continue;
            fija(cx + i, yy, f < .2f ? NUBE : f > .72f ? ROJO : f > .5f ? SOL : (i + an) % 4 == 0 ? ROJO2 : luz ? SOL : PANEL);
            if (f >= .2f && f < .5f && Math.abs(i) > an - 1) { fijo[yy * w + cx + i] = ROJO2; }
        }
        de = CIELO;
        for (int l = -1; l <= 1; l += 2) for (int j = 0; j < 5; j++) if (y + j < suelo - 1) { fija(cx + l * (an + j), y + j, 0); pon(cx + l * (an + j), y + j, noche ? 3 : 4.8f); }
        if (e.suena() && e.pez == 0) { pega(Dibujo.guitarrista(n), cx - 5, y - al - 9); notas(cx + 3, y - al - 9, n); }
    }

    // ---------- Reyes ----------
    private static final int[] CAPAS = {ROJO, HOJA, LLUEVE};
    /** Un rey de lado, con corona y capa; mira a la izquierda. (x, y) son los pies. */
    private void rey(int x, int y, int i) {
        for (int j = 0; j < 5; j++) for (int q = 0; q < 3 + j / 3; q++) fija(x + q, y - 4 + j, q == 0 ? NUBE : CAPAS[i]);
        de = CASA;
        for (int q = 0; q < 3; q++) for (int j = 0; j < 2; j++) { fija(x + q, y - 6 + j, 0); pon(x + q, y - 6 + j, i == 2 ? 1 : 4.4f); }
        if (i < 2) fija(x, y - 5, i == 0 ? NUBE : GATO2);
        for (int q = 0; q < 3; q++) fija(x + q, y - 7, SOL);
        fija(x, y - 8, SOL); fija(x + 2, y - 8, SOL);
    }
    /** Tres barcas con farol cruzan el lago. */
    private void barcasReyes(int n) {
        for (int i = 0; i < 3; i++) {
            int x = Math.round(w * (.13f + i * .135f)), y = horizonte + Math.round((suelo - horizonte) * (.40f + .13f * i)) + ((n + i) % 4 < 2 ? 0 : 1);
            rey(x + 7, y - 2, i);
            de = CASA;
            for (int j = 0; j < 3; j++) for (int q = j; q < 17 - j; q++) { fija(x + q, y - 2 + j, 0); pon(x + q, y - 2 + j, j == 0 ? 3.4f : 1.4f); }
            for (int j = 0; j < 7; j++) { fija(x + 1, y - 3 - j, 0); pon(x + 1, y - 3 - j, .8f); }
            for (int j = 0; j < 3; j++) for (int q = 0; q < 2; q++) fija(x + q - 1, y - 9 + j, j == 1 && (n + i) % 4 != 3 ? NUBE : SOL);
            for (int q = 13; q < 16; q++) for (int j = 0; j < 3; j++) fija(x + q, y - 5 + j, q == 14 || j == 1 ? SOL : CAPAS[(i + 1) % 3]);     // un regalo
            for (int j = 2; j < 14 && y + j < suelo; j++) if (azar(j + n * 3, i + 401) > .3f + j * .03f) for (int q = 0; q < 2; q++) fija(x - 1 + q + (int) (azar(j, n + i) * 3) - 1, y + j, SOL);
        }
    }

    // ---------- Caldes de Montbui: la plaza de la Font del Lleó ----------
    void plaza(int n) {
        boolean on = e.encendida();
        float z = Math.min(1.25f, horizonte / 104f);
        turones(z);
        iglesia(z, on);
        int fin = Math.round(w * .745f), i = 0;
        // Anchos, altos, material y tono de cada casa, a partir de las de la plaza
        float[][] casas = {{21, 37, PIEDRA, 4.2f}, {17, 43, CASA, 3.7f}, {24, 48, CASA, 2.75f}, {15, 36, PIEDRA, 4.7f}, {17, 40, CASA, 4.2f}, {21, 31, PIEDRA, 4.5f}, {31, 41, CASA, 2.9f}};     // en la última, de color tierra, se apoya la fuente
        for (int x = 0; x < fin; i++) {
            float[] c = casas[i % casas.length];
            int an = Math.min(Math.round(c[0] * z), fin - x);
            if (fin - x - an < 9) an = fin - x;
            casaPlaza(x, an, Math.round(c[1] * z), (int) c[2], c[3], i, on);
            x += an;
        }
        termas(fin, z, on, n);
        adoquines(n, on);
        if (e.navidad) bombillas(n, z, on);
        fuente(n);
        if (e.navidad) feria(n, z, on);
        paseantes(n);
        if (e.reyes) cabalgata(n);
        if (e.pez > 0) { if (e.navidad) trenecito(n); else palomas(); }
        if (e.suena()) { int x = Math.round(w * .50f), y = pisa(.40f); pega(Dibujo.guitarrista(n), x, y - 9); notas(x + 8, y - 9, n); }
        de = SUELO;
        for (int y = suelo - 2; y < h; y++) for (int x = 0; x < w; x++) { fija(x, y, 0); pon(x, y, y < suelo ? (y == suelo - 2 ? (noche ? 1.6f : 2.4f) : .9f) : 0); }
    }
    /** Fila de la plaza a una profundidad: 0 al pie de las casas, 1 delante. */
    private int pisa(float f) { return horizonte + Math.round((suelo - 3 - horizonte) * f); }

    private void turones(float z) {
        for (int c = 0; c < 2; c++) for (int x = 0; x < w; x++) {
            float q = x / (float) w;
            int a = Math.round(z * (c == 0 ? 37 + 17 * (float) Math.sin(q * 4.2f + 1.1f) + ruido(q * 13, 21) * 9 : 27 + 11 * (float) Math.sin(q * 5.3f + 3.4f) + ruido(q * 24, 22) * 6));
            de = c == 0 ? ROCA : BOSQUE;
            for (int y = horizonte - a; y <= horizonte; y++) {
                float v = c == 0 ? (noche ? 1 : cerrado ? 2.2f : 2.6f) : (noche ? .8f : 1.7f) + (fbm(x / 3f, y / 2f) - .5f) * 1.3f;
                pon(x, y, v);
                // Casas sueltas por la ladera
                if (c == 1 && y > horizonte - a + 3 && azar(x / 2, y / 2) > .9f) { de = PIEDRA; pon(x, y, noche ? 1.6f : 4.6f); if (noche && azar(x, y) > .6f) fija(x, y, SOL); de = BOSQUE; }
            }
        }
    }

    /** Santa Maria: la nave asoma por detrás de las casas y el campanario acaba en una aguja de hierro. */
    private void iglesia(float z, boolean on) {
        int cx = Math.round(w * .475f), b = horizonte, alto = Math.round(66 * z);
        float luz = noche ? (on ? 3.7f : 1.4f) : cerrado ? 3 : 3.6f;     // de noche la iluminan
        int nave = Math.round(47 * z), tx = Math.round(23 * z);
        for (int x = 3; x < tx + 6; x++) {
            int cae = x > tx ? (x - tx) * 2 : 0;
            for (int y = b - nave + cae; y < b; y++) {
                boolean teja = y < b - nave + cae + 6;
                de = teja ? CASA : PIEDRA;
                pon(cx + x, y, teja ? (noche ? 1.4f : 2.5f) + (x % 2 == 0 ? .4f : 0) : luz - .9f - (x % 6 == 0 ? .7f : 0));
            }
        }
        int m = Math.max(4, Math.round(5 * z));
        de = PIEDRA;
        for (int y = b - alto; y < b; y++) for (int x = -m; x <= m; x++) {
            float v = luz - (x > m - 3 ? 1.1f : 0) + (azar(x + 50, y) - .5f) * .7f;
            if ((y - b + alto) % 17 == 16) v += .5f;                                             // cornisas
            int f = y - b + alto;
            if (Math.abs(x) == 2 && f > 4 && f < 15 || Math.abs(x) == 2 && f > 20 && f < 28) v = .5f;     // ventanales
            pon(cx + x, y, v);
        }
        rect(cx - m - 1, b - alto - 1, 2 * m + 3, 2, luz + .5f);
        for (int x = -m - 1; x <= m + 1; x += 2) pon(cx + x, b - alto - 2, luz);
        for (int l = -1; l <= 1; l += 2) rect(cx + l * (m + 1), b - alto - 5, 1, 4, luz - .3f);
        de = ROCA;
        float hierro = noche ? 1.9f : .8f;
        for (int j = 0; j < 14; j++) {
            float an = 3.4f * (float) Math.pow(1 - j / 14f, 1.5);
            for (int l = -1; l <= 1; l += 2) pon(cx + Math.round(l * an), b - alto - 3 - j, hierro);
            if (j % 4 == 2) for (int x = -Math.round(an); x <= an; x++) pon(cx + x, b - alto - 3 - j, hierro);
        }
    }

    private void casaPlaza(int x0, int an, int alto, int materia, float tono, int i, boolean on) {
        int cima = horizonte - alto, col = 5, cols = Math.max(1, (an - 3) / col), sobra = (an - cols * col + 2) / 2;
        boolean porche = i % 8 == 5;     // la de los arcos arriba
        for (int y = cima; y <= horizonte; y++) for (int x = x0; x < x0 + an; x++) {
            int f = y - cima, abajo = horizonte - y;
            float v = noche ? tono * .42f : cerrado ? tono - .7f : tono;
            if (on && noche) v += (e.navidad ? 2.1f : 1.4f) * (float) Math.exp(-abajo / 16f);     // la luz de la plaza sube por las paredes
            if (x == x0 + an - 1) v -= .7f;
            de = materia;
            if (f < 2) { de = CASA; v = noche ? 1.3f : f == 0 ? 2.9f : 1.9f; }
            fija(x, y, 0);
            pon(x, y, v);
        }
        de = CASA;
        pon(x0 - 1, cima + 1, noche ? 1 : 1.6f);
        int pisos = (alto - 13) / 9;
        for (int p = 0; p < pisos; p++) for (int c = 0; c < cols; c++) {
            int x = x0 + sobra + c * col, y = cima + 5 + p * 9;
            boolean luz = on && (noche || cerrado || e.momento == OCASO) && azar(i * 7 + c, p + 411) > (noche ? .42f : .7f), arco = porche && p == 0;
            int ancho = arco ? 3 : 2;
            for (int j = 0; j < 5; j++) for (int q = 0; q < ancho; q++) {
                if (arco && j == 0 && q != 1) continue;
                de = AGUA; pon(x + q, y + j, noche ? .5f : 1.3f);
                if (luz) fija(x + q, y + j, j == 0 ? GATO : SOL);
            }
            if (!arco) {     // balcón
                de = ROCA;
                for (int q = -1; q <= 2; q++) pon(x + q, y + 5, noche ? .4f : 1);
                if (azar(i + c, p + 412) > .5f && !luz) for (int j = 0; j < 4; j++) { de = BOSQUE; pon(x, y + j, noche ? .8f : 1.9f); }     // porticón
            }
        }
        for (int c = 0; c < Math.max(1, an / 9); c++) {     // tiendas y portales
            int x = x0 + 2 + c * 9, ancho = Math.min(6, x0 + an - x - 2);
            for (int j = 0; j < 7; j++) for (int q = 0; q < ancho; q++) {
                de = CASA; pon(x + q, horizonte - j, .5f);
                if (on && azar(i, c + 413) > .35f) fija(x + q, horizonte - j, j == 6 ? NEONS[(i + c) % 4] : q % 3 == 2 ? GATO : SOL);
            }
        }
    }
    private static final int[] NEONS = {ROJO, HOJA, GATO2, LLUEVE};

    /** Las termas romanas: piedra roja, tres arcos y tejado bajo. */
    private void termas(int x0, float z, boolean on, int n) {
        int alto = Math.round(23 * z), teja = Math.max(3, Math.round(6 * z)), hueco = Math.max(9, Math.round((w - x0 - 4) / 3f));
        for (int y = horizonte - alto; y <= horizonte + 1; y++) for (int x = x0; x < w; x++) {
            int f = y - horizonte + alto;
            de = CASA;
            if (f < teja) { if (x < x0 + (teja - f) / 2) continue; pon(x, y, (noche ? 1.3f : 2.7f) + (x % 3 == 0 ? .7f : 0)); fija(x, y, 0); continue; }
            boolean junta = f % 4 == 3 || (x + f / 4 * 3) % 7 == 0;
            de = LACA;
            pon(x, y, (noche ? (on ? 1.7f : .9f) : cerrado ? 1.7f : 2.1f) - (junta ? .55f : 0) + (azar(x / 3, y / 3) - .5f) * .4f);
            fija(x, y, 0);
            float cx = x0 + 4 + ((x - x0 - 4) / hueco + .5f) * hueco - .5f, r = hueco * .36f, dx = x - cx, pie = horizonte + 1 - (alto - teja) * .42f, dy = y - pie;
            if (x > x0 + 3 && Math.abs(dx) <= r && (dy >= 0 || dx * dx + dy * dy <= r * r)) {
                pon(x, y, .3f);
                if (on) fija(x, y, dy > 4 || Math.abs(dx) > r - 1.2f ? GATO2 : azar(x, y) > .5f ? GATO : SOL);
            } else if (dx * dx + dy * dy <= (r + 1.6f) * (r + 1.6f) && dy < 0) pon(x, y, noche ? 2.3f : 3.3f);
        }
        vapor(x0 + (w - x0) / 2, horizonte - alto, n, 4, e.grados < 12 ? 30 : 19);
    }
    /** El agua sale a 74 grados: humea todo el año, y más cuando hace frío. */
    private void vapor(int x, int y, int n, int cuanto, int alto) {
        for (int i = 0; i < cuanto; i++) {     // bocanadas que suben, crecen y se deshacen; cuatro fotogramas y vuelve a empezar
            float q = (i + n / 4f) / cuanto, r = 1.4f + 4.2f * q;
            float cx = x + (float) Math.sin(q * 6 + x) * 3 * q + q * 5, cy = y - q * alto;
            for (int j = -6; j <= 6; j++) for (int k = -6; k <= 6; k++) {
                int xx = Math.round(cx) + k, yy = Math.round(cy) + j;
                float d = (k * k + j * j) / (r * r);
                if (d > 1 || xx < 0 || yy < 0 || xx >= w || azar(xx + n, yy) > (1.35f - q) * (1.2f - d * .6f)) continue;
                de = CIELO; fija(xx, yy, 0); pon(xx, yy, noche ? 3.1f - q : 4.9f - q * .7f);
            }
        }
    }

    private void adoquines(int n, boolean on) {
        for (int y = horizonte + 1; y < h; y++) {
            float f = (y - horizonte) / (float) (suelo - horizonte);
            int alto = f < .35f ? 2 : 3, fila = (y - horizonte) / alto;
            for (int x = 0; x < w; x++) {
                float an = 3 + 5 * f;
                int c = (int) Math.floor((x - w * .5f) / an + (fila % 2) * .5f);
                float v = (noche ? 1.35f : cerrado ? 2.9f : 3.5f) + (azar(c, fila) - .5f) * .8f - ((y - horizonte) % alto == 0 ? .35f : 0);
                if (e.cielo == NIEVE) v = 4.6f - ((y - horizonte) % alto == 0 ? .3f : 0);
                if (noche && on) {
                    float dx = (x / (float) w - (e.navidad ? .24f : .5f)) * 2.6f, dy = f - .42f;
                    if (e.navidad) { float dd = (x / (float) w - .8f) * 3.4f; v += 1.3f * (float) Math.exp(-(dd * dd + f * f * 5)); }
                    v += (e.navidad ? 2.3f : 1.1f) * (float) Math.exp(-(dx * dx + dy * dy) * 1.7f) + (e.navidad ? .9f * (float) Math.exp(-f * 6) : 0);
                }
                // Bajo las luces, los adoquines se doran
                de = noche && on && v > 1.9f + azar(x, y) * 1.1f ? CASA : PIEDRA;
                fija(x, y, 0); pon(x, y, v);
            }
        }
    }

    /**
     * La Font del Lleó: el león tumbado sobre la cornisa, el escudo entre volutas, las dos columnas con el caño
     * en medio, los jarrones a los lados y los muros curvos que bajan hasta la calle.
     */
    private void fuente(int n) {
        int x = Math.round(w * .665f), y = pisa(.32f);
        float v = noche ? 2.6f : cerrado ? 3 : 3.3f;
        de = PIEDRA;
        for (int l = -1; l <= 1; l += 2) {
            for (int k = 0; k < 10; k++) {                                   // muros curvos
                int xx = x + l * (10 + k), cima = y - 13 + Math.round(k * k * .13f);
                liso(xx, cima, 1, y - cima + 1, v - (l > 0 ? .9f : .35f));
                liso(xx, cima, 1, 2, v + .9f);
                if (k % 4 == 3) liso(xx, cima + 5, 1, 1, v - 1.2f);
            }
            int j = x + l * 15 - 2;                                          // jarrones
            liso(j - 1, y - 12, 6, 2, v + .5f);
            liso(j, y - 14, 1, 2, v - .6f); liso(j + 3, y - 14, 1, 2, v - .6f); liso(j + 1, y - 14, 2, 2, v - .2f);
            liso(j, y - 18, 4, 4, v + .2f); liso(j + 3, y - 18, 1, 4, v - .9f); liso(j + 1, y - 20, 2, 2, v); liso(j, y - 21, 4, 1, v + .7f);
        }
        liso(x - 10, y - 21, 21, 22, v);                                     // el cuerpo
        liso(x - 10, y - 21, 21, 1, v + .9f);
        liso(x + 8, y - 20, 3, 20, v - .7f);
        liso(x - 6, y - 28, 13, 7, v - .1f);
        for (int l = -1; l <= 1; l += 2) {                                   // volutas
            liso(x + l * 8 - 2, y - 26, 5, 5, v + .4f);
            liso(x + l * 8 - 1, y - 25, 3, 3, v - 1.1f); liso(x + l * 8, y - 24, 1, 1, v + .9f);
        }
        liso(x - 2, y - 26, 5, 6, v - 1.2f); liso(x - 1, y - 25, 3, 4, v + 1); liso(x, y - 25, 1, 4, v - .4f); liso(x - 1, y - 27, 3, 1, v + 1);     // escudo
        liso(x - 7, y - 17, 15, 17, .3f);                                    // el hueco
        de = CASA; liso(x - 3, y - 16, 7, 9, noche ? 1.3f : 1.9f);
        de = PIEDRA;
        for (int l = -1; l <= 1; l += 2) {                                   // columnas: claras arriba, gastadas abajo
            int c = x + l * 5 - 1;
            liso(c - 1, y - 17, 5, 1, v + .9f);
            liso(c, y - 16, 3, 9, v + .7f); liso(c + 1, y - 16, 1, 9, v - .2f);
            liso(c, y - 7, 3, 6, v - 1); liso(c - 1, y - 1, 5, 1, v - .6f);
        }
        liso(x - 1, y - 8, 3, 2, v - .7f);                                   // el caño y el agua
        for (int j = 0; j < 5; j++) fija(x, y - 6 + j, (j + 3 * n) % 4 == 0 ? NUBE : LLUEVE);
        for (int i = -2; i <= 2; i++) fija(x + i, y - 1, (i + n) % 3 == 0 ? NUBE : LLUEVE);
        liso(x - 8, y - 30, 17, 2, v + 1);                                   // cornisa
        for (int i = -7; i <= 7; i++) liso(x + i, y - 28, 1, 1, i % 2 == 0 ? v - 1.1f : v);
        // El león mira al frente, con el cuerpo hacia la derecha
        String[] leon = {"..2332...........", ".233332..........", ".3355332.........", "23055032.........", "23355332.........", ".23443233443.....", ".2233234444444...", "..32233444444443.", ".4443234443344444", "44442.33443..3444"};
        for (int paso = 0; paso < 2; paso++) for (int j = 0; j < leon.length; j++) for (int i = 0; i < leon[j].length(); i++) {
            char c = leon[j].charAt(i);
            if (c == '.') continue;
            if (paso == 0) liso(x - 9 + i, y - 41 + j, 3, 2, .3f);           // contorno
            else liso(x - 8 + i, y - 40 + j, 1, 1, c == '0' ? .3f : Math.min(5, v + (c - '4') * .95f + .9f));
        }
        vapor(x, y - 2, n, 2, 11);
    }
    /** Un rectángulo que tapa también los colores fijos de debajo. */
    private void liso(int x, int y, int an, int al, float v) {
        for (int j = y; j < y + al; j++) for (int i = x; i < x + an; i++) { fija(i, j, 0); pon(i, j, Math.max(0, v)); }
    }

    /** Una persona de pie en la plaza, con abrigo y, si toca, paraguas. */
    private void paseante(int x, int y, int alto, int i, int n) {
        int an = alto > 7 ? 3 : 2, ropa = (int) (azar(i, 431) * 9);
        int[] telas = {ROJO2, NUBE3, GATO2, PANEL, LLUEVE, MADERA2, NUBE2, ROJO};
        for (int j = 0; j < alto; j++) for (int q = 0; q < an; q++) {
            boolean cabeza = j < 2, piernas = j > alto * .62f;
            if (cabeza && an == 3 && q == 2) continue;
            if (piernas && an == 3 && q == 1) continue;
            int xx = x + q, yy = y - alto + 1 + j;
            fija(xx, yy, 0);
            de = CASA;
            pon(xx, yy, cabeza ? (j == 0 ? (ropa % 3 == 0 ? 2.2f : .3f) : noche ? 3 : 4) : piernas ? .2f : .6f);
            if (!cabeza && !piernas && ropa < 8) fija(xx, yy, telas[ropa]);
        }
        if (e.cielo == LLUVIA || e.cielo == TORMENTA || e.cielo == NIEVE) for (int q = -2; q < an + 2; q++) { fija(x + q, y - alto, LUCES[i & 3]); if (q >= 0 && q < an) fija(x + q, y - alto - 1, LUCES[i & 3]); }
    }
    private void paseantes(int n) {
        int cuantos = Math.round((e.navidad || e.reyes ? 165 : cerrado ? 9 : noche ? 10 : 17) * w / 195f);
        // De atrás adelante, para que se tapen bien
        for (int fila = 0; fila < 14; fila++) for (int i = 0; i < cuantos; i++) {
            float f = .06f + .74f * (float) Math.pow(azar(i, 441), 1.25);
            if ((int) ((f - .06f) / .74f * 14) != fila) continue;
            float q = azar(i, 442);
            if (e.reyes && f > .42f && f < .78f) continue;                                  // dejan paso a la cabalgata
            if (e.navidad && q > .13f && q < .30f && f < .62f) continue;                    // y sitio al árbol
            if (q > .54f && q < .775f && f < .42f) continue;
            int anda = azar(i, 443) > .6f ? ((n + i) % 4 < 2 ? 0 : i % 2 == 0 ? 1 : -1) : 0;
            paseante(Math.round(q * (w - 6)) + 2 + anda, pisa(f), Math.round(5 + 4.5f * f), i, n);
        }
    }

    /** Guirnaldas de fachada a fachada. */
    private void bombillas(int n, float z, boolean on) {
        for (int t = 0; t < 3; t++) {
            int a = Math.round(w * (.02f + t * .25f)), b = Math.round(w * (.27f + t * .25f)), y0 = horizonte - Math.round((t == 1 ? 19 : 23) * z);
            for (int x = a; x <= b; x++) {
                float q = (x - a) / (float) (b - a) * 2 - 1;
                int y = y0 + Math.round(6 * z * (1 - q * q));
                if ((x - a) % 3 == 0) { for (int j = 0; j < 2; j++) fija(x, y + j, on ? ((x / 3 + n) % 4 == 0 ? NUBE : SOL) : NUBE); } else { fija(x, y, 0); de = ROCA; pon(x, y, .5f); }
            }
        }
    }
    private void feria(int n, float z, boolean on) {
        // Las paradas de atrás
        int[] techos = {MADERA, HOJA, NUBE, ROJO};
        for (int i = 0; i < 6; i++) {
            int x = Math.round(w * new float[]{.03f, .31f, .395f, .48f, .79f, .895f}[i]);
            parada(x, pisa(i % 2 == 0 ? .13f : .17f), Math.round(16 * Math.min(1.3f, z)), 10, techos[i % 4], i, on);
        }
        // El árbol
        int ax = Math.round(w * .215f), base = pisa(.5f), alto = Math.round(58 * Math.min(1.1f, z));
        for (int j = 0; j < alto; j++) {
            float an = 1 + 12.5f * z * j / alto;
            for (int q = -(int) an; q <= an; q++) {
                de = BOSQUE;
                fija(ax + q, base - alto + j, 0);
                pon(ax + q, base - alto + j, noche ? 1.3f : 2.1f - (q > an * .4f ? .7f : 0));
                boolean espiral = Math.floorMod(j * 2 + q, 9) < 2;
                float a = azar(q + 40, j);
                if (on) { if (espiral || a > .52f) fija(ax + q, base - alto + j, (int) (a * 40 + n) % 5 == 0 ? NUBE : a > .8f ? GATO : SOL); }
                else if (a > .9f) fija(ax + q, base - alto + j, LUCES[(q + j) & 3]);
            }
        }
        de = CASA; rect(ax - 1, base, 3, 2, .8f);
        for (int j = -4; j <= 4; j++) for (int q = -4; q <= 4; q++) if (Math.abs(q) + Math.abs(j) <= 1 || q == 0 && Math.abs(j) <= 4 || j == 0 && Math.abs(q) <= 3 || Math.abs(q) == Math.abs(j) && Math.abs(q) == 2 && n % 2 == 0)
            fija(ax + q, base - alto - 3 + j, on && Math.abs(q) + Math.abs(j) <= 2 ? NUBE : SOL);
    }
    /** Una parada de la feria: techo, mostrador con género y la luz de dentro. */
    private void parada(int x, int y, int an, int al, int techo, int i, boolean on) {
        for (int j = 0; j < al; j++) for (int q = 0; q < an; q++) {
            int f, xx = x + q, yy = y - al + 1 + j;
            if (j < 3) { if (j == 0 && (q == 0 || q == an - 1)) continue; f = j == 2 && q % 2 == 0 ? NUBE : techo; }
            else if (q == 0 || q == an - 1) f = MADERA2;
            else if (j < al - 4) f = on ? (j == 3 && q % 3 == 0 ? NUBE : SOL) : PANEL;
            else if (j == al - 4) f = new int[]{ROJO, HOJA, GATO, NUBE, ROSA}[(int) (azar(q, i + 451) * 5)];
            else f = q % 4 == 0 ? MADERA2 : MADERA;
            fija(xx, yy, f);
        }
    }

    /** Al tocar la plaza con feria, pasa el trenecito de los niños. */
    private void trenecito(int n) {
        int y = pisa(.62f), x = Math.round(-46 + (e.pez - .5f) / PASOS_PEZ * (w + 62));
        int[] c = {ROJO, SOL, LLUEVE, HOJA};
        for (int i = 3; i >= 0; i--) {
            int xx = x + 34 - i * 12 + (i == 0 ? 1 : 0);
            for (int j = 0; j < 5; j++) for (int q = 0; q < 10; q++) if (j > 0 || q > 0 && q < 9) fija(xx + q, y - 6 + j, c[i]);
            if (i == 0) { for (int j = 0; j < 4; j++) for (int q = 0; q < 4; q++) fija(xx + q, y - 10 + j, j == 0 ? ROJO2 : q == 1 || q == 2 ? PANEL : ROJO); fija(xx + 8, y - 7, PANEL); fija(xx + 8, y - 8, PANEL); fija(xx + 10, y - 4, SOL); fija(xx + 11, y - 4, SOL); }
            else for (int k = 0; k < 2; k++) { de = CASA; fija(xx + 2 + k * 4, y - 8, 0); pon(xx + 2 + k * 4, y - 8, 1); fija(xx + 2 + k * 4, y - 7, 0); pon(xx + 2 + k * 4, y - 7, 4.2f); fija(xx + 3 + k * 4, y - 7, c[(i + k) % 4]); }
            for (int k = 0; k < 2; k++) for (int q = 0; q < 2; q++) { fija(xx + 1 + k * 6 + q, y - 1, PANEL); fija(xx + 1 + k * 6 + q, y, PANEL); }
            if (i < 3) fija(xx - 1, y - 2, PANEL);
        }
        for (int k = 0; k < 4; k++) if (x - k * 5 + 40 > 0) for (int q = 0; q < 3; q++) { de = CIELO; fija(x + 42 - k * 5 + q, y - 11 - k * 2, 0); pon(x + 42 - k * 5 + q, y - 11 - k * 2, 4.6f - k * .5f); }
    }
    /** El resto del año, se echan a volar las palomas. */
    private void palomas() {
        for (int i = 0; i < 11; i++) {
            float f = e.pez / (float) PASOS_PEZ, q = azar(i, 461) - .5f;
            int x = Math.round(w * (.38f + q * .16f) + (q * 1.6f + .35f) * f * w * .8f), y = Math.round(pisa(.5f + azar(i, 462) * .2f) - f * (float) Math.sqrt(f) * (55 + 55 * azar(i, 463))), a = (e.pez + i) % 2 == 0 ? -1 : 1;
            for (int k = -2; k <= 2; k++) { int yy = y + (k == 0 ? 0 : a * (Math.abs(k) == 2 ? 1 : 0)); fija(x + k, yy, k == 0 ? NUBE3 : NUBE); }
        }
    }

    /** La cabalgata: los tres Reyes a camello, con pajes que llevan faroles. */
    private void cabalgata(int n) {
        int y = pisa(.66f);
        String[] camello = {"DD............", "CCD....CC.....", "..CC..CCCC....", "...CCCCCCCCC..", "....CCCCCCCCD.", "....CCCCCCCC.D", "....C.C..C.C..", "....C.C..C.C..", "...D.D...D.D.."};
        String[] otro = {"....C.C..C.C..", ".....CC...CC..", "....D.D..D..D."};
        for (int i = 0; i < 3; i++) {
            int x = Math.round(w * (.36f + i * .19f)) - 7 + (n % 4 < 2 ? 0 : -1), sube = (n + i) % 2;
            for (int j = 0; j < 9; j++) {
                String f = j >= 6 && (n + i) % 2 == 0 ? otro[j - 6] : camello[j];
                for (int q = 0; q < f.length(); q++) { char c = f.charAt(q); if (c != '.') { int yy = y - 8 + j - (j < 6 ? sube : 0); de = CASA; fija(x + q, yy, 0); pon(x + q, yy, c == 'C' ? 3.7f : 2.6f); } }
            }
            for (int q = 5; q < 11; q++) fija(x + q, y - 5 - sube, q % 2 == 0 ? SOL : CAPAS[i]);
            rey(x + 6, y - 7 - sube, i);
            int px = x - 9;     // el paje
            paseante(px, y + 1, 8, 500 + i, n);
            for (int j = 0; j < 9; j++) fija(px - 1, y - j, MADERA2);
            for (int j = 0; j < 3; j++) for (int q = 0; q < 3; q++) if ((q + j) % 2 == 0 || q == 1) fija(px - 2 + q, y - 12 + j, q == 1 && j == 1 ? NUBE : SOL);
        }
    }

    void abetos() {
        for (int i = 0; i < 17; i++) {
            float f = i / 16f;
            int x = Math.round(w * (.83f + .18f * f)) + Math.round((azar(i, 51) - .5f) * 5);
            int a = Math.round((14 + 20 * f + azar(i, 52) * 11) * Math.min(1.15f, horizonte / 100f + .12f));
            abeto(x, horizonte + 1, a, .12f + (i % 3) * .22f);
        }
    }

    void agua(int n) {
        int hondo = suelo + 6;
        for (int y = horizonte + 1; y < Math.min(h, hondo); y++) {
            float p = (y - horizonte) / (float) (hondo - horizonte);
            int espejo = horizonte - Math.round((y - horizonte) * 1.25f);
            for (int x = 0; x < w; x++) {
                float onda = (fbm(x / (12f + 22 * p) + n * .06f, y / 1.7f + n * .13f) - .5f);
                float v = lee(x + Math.round(onda * (3 + 10 * p)), espejo);
                v = mezcla(v * .84f, (noche ? 1.05f : cerrado ? 2.1f : 2.35f) * (1 - .22f * p), .25f + p * .5f);
                v += onda * (noche ? 1.7f : 2.5f) * (.5f + p * .6f);
                pon(x, y, Math.max(0, Math.min(4.2f, v)));
                // Cerca de la orilla el agua devuelve el color de lo que refleja
                int o = Math.max(0, espejo) * w + Math.max(0, Math.min(w - 1, x + Math.round(onda * (3 + 10 * p))));
                if (azar(x / 3, y) > p * 1.6f + (m[o] == CIELO ? .25f : 0)) m[y * w + x] = m[o];
            }
        }
    }

    void estela(int n) {
        float fuerza = noche ? luz() : 1;
        if (fuerza < .12f) return;
        int fin = suelo + 2;
        for (int y = horizonte + 2; y < fin; y++) {
            float p = (y - horizonte) / (float) (fin - horizonte);
            float medio = solR * (.55f + 1.15f * p) * (.7f + .3f * fuerza);
            float corte = azar(y, 90 + n);
            int cx = solX + Math.round((float) Math.sin(y * 1.9f + n * 1.57f) * (1 + 2 * p));
            if (y % 3 == 0 && corte < .55f) medio *= .45f;
            medio *= .72f + .5f * corte;
            for (int x = Math.round(cx - medio); x <= cx + medio; x++) {
                float b = Math.abs(x - cx) / medio;
                if ((y % 3 == 1) && ruido(x / 4f + n * 2.3f, y) > .50f) continue;
                if (b > .75f && azar(x + n, y) > .5f) continue;
                pon(x, y, 5);
            }
        }
    }

    void barca() {
        int x = Math.round(w * .41f), y = horizonte + Math.round((suelo - horizonte) * .27f);
        float v = noche ? 3.2f : 4.8f;
        rect(x, y, 15, 1, v); pon(x - 1, y - 1, v); pon(x + 15, y - 1, v);
        rect(x + 1, y + 1, 13, 1, .5f); rect(x + 3, y + 2, 9, 1, .5f);
    }

    void fija(int x, int y, int color) { if (x >= 0 && y >= 0 && x < w && y < h) fijo[y * w + x] = (byte) color; }
    /** Pega un dibujo con los tonos de la paleta ampliada. */
    void pega(Cuadro c, int x, int y) {
        for (int j = 0; j < c.h; j++) for (int i = 0; i < c.w; i++) {
            int v = c.t[j * c.w + i];
            if (v < 0) continue;
            de = CIELO;
            pon(x + i, y + j, v < 6 ? v : 0);
            fija(x + i, y + j, v < 6 ? 0 : v);
        }
    }

    /** Notas que suben de la guitarra; en cuatro fotogramas cada una llega a donde empezaba la siguiente. */
    void notas(int x, int y, int n) {
        for (int i = 0; i < 3; i++) {
            int edad = i * 4 + n;
            pega(Dibujo.nota(i % 2 == 1), x + edad + Math.round(2 * (float) Math.sin(edad * 1.57f)), y - 7 - edad * 2);
        }
    }

    void guitarra(int n) {
        int x = Math.round(w * .41f) + 3, y = horizonte + Math.round((suelo - horizonte) * .27f) - 9;
        pega(Dibujo.guitarrista(n), x, y);
        notas(x + 8, y, n);
    }

    /** Un salto: sube, da la vuelta y vuelve a entrar, con salpicaduras a los dos lados. */
    void pez() {
        float f = (e.pez - 1) / 6f;
        int x0 = Math.round(w * (.10f + .42f * e.pezX)), largo = 30, agua = horizonte + Math.round((suelo - horizonte) * .62f);
        de = CIELO;
        ondas(x0, agua, e.pez);
        ondas(x0 + largo, agua, e.pez - 6);
        if (f > 1) return;
        float alto = Math.min(26, (suelo - horizonte) * .6f);
        float cx = x0 + largo * f, cy = agua - alto * (float) Math.sin(Math.PI * f);
        double giro = Math.atan2(-alto * Math.PI * Math.cos(Math.PI * f), largo);
        float c = (float) Math.cos(giro), s = (float) Math.sin(giro);
        for (int j = -9; j <= 9; j++) for (int i = -9; i <= 9; i++) {
            int x = Math.round(cx) + i, y = Math.round(cy) + j;
            if (y > agua) continue;     // lo que queda bajo el agua no se ve
            float u = i * c + j * s, v = -i * s + j * c;
            boolean cuerpo = u * u / 25 + v * v / 5.5f <= 1, cola = u < -4 && u > -8 && Math.abs(v) <= -u - 3.4f;
            if (cuerpo || cola) fija(x, y, cola || v < -.8f ? GATO2 : GATO);
            if (cuerpo && Math.abs(u - 3) < .6f && Math.abs(v + .4f) < .6f) { fija(x, y, 0); pon(x, y, 0); }
        }
    }
    private void ondas(int cx, int cy, int edad) {
        if (edad < 1 || edad > 4) return;
        float rx = 2 + edad * 2.4f, ry = rx * .34f;
        for (int g = 0; g < 48; g++) {
            double q = g * Math.PI / 24;
            pon(cx + (int) Math.round(Math.cos(q) * rx), cy + (int) Math.round(Math.sin(q) * ry), edad == 4 ? 3.4f : 5);
        }
        if (edad < 4) for (int i = -2; i <= 2; i++) if (i != 0) pon(cx + i * (1 + edad), cy - (edad == 2 ? 7 : 4) + Math.abs(i), 5);
    }

    // ---------- la franja de la música ----------
    /** Centro de cada botón: 0 anterior, 1 pausa, 2 siguiente. */
    public int centroMando(int i) { return w - margen - 6 - (2 - i) * 23; }
    public int cimaFranja() { return h - franja; }
    /** Donde empiezan el título y el artista. */
    public int inicioCancion() { return margen + PORTADA + 6; }

    private void musica() {
        for (int y = cimaFranja(); y < h; y++) for (int x = 0; x < w; x++) { m[y * w + x] = CIELO; t[y * w + x] = 0; fija(x, y, PANEL); }
        int x0 = margen, y0 = cimaFranja() + (FRANJA - PORTADA) / 2;
        int[] p = e.cancion.portada;
        // La portada, con los tonos del cielo: del más oscuro al más claro que tenga
        float mn = 1, mx = 0;
        if (p != null) for (int c : p) { mn = Math.min(mn, luzDe(c)); mx = Math.max(mx, luzDe(c)); }
        for (int j = 0; j < PORTADA; j++) for (int i = 0; i < PORTADA; i++) {
            if ((i == 0 || i == PORTADA - 1) && (j == 0 || j == PORTADA - 1)) continue;
            fija(x0 + i, y0 + j, 0);
            pon(x0 + i, y0 + j, p == null ? 1 : .3f + 4.7f * (luzDe(p[j * PORTADA + i]) - mn) / Math.max(.15f, mx - mn));
        }
        if (p == null) pega(Dibujo.nota(true), x0 + 7, y0 + 6);
        pega(Dibujo.salta(5, true), centroMando(0) - 4, h - FRANJA / 2 - 4);
        pega(e.cancion.suena ? Dibujo.pausa(5) : Dibujo.play(5), centroMando(1) - 3, h - FRANJA / 2 - 4);
        pega(Dibujo.salta(5, false), centroMando(2) - 4, h - FRANJA / 2 - 4);
    }

    void primerPlano() {
        for (int x = 0; x < w; x++) {
            float f = x / (float) w;
            float a = (float) Math.pow(Math.abs(f - .52f) * 2, 2) * 15 + 2 + fbm(f * 16, 70) * 4;
            float brizna = azar(x, 71) > .45f ? azar(x, 72) * 6 : 0;
            for (int y = suelo - Math.round(a + brizna); y < h; y++) { de = y < suelo + 4 ? SUELO : CIELO; pon(x, y, 0); }
        }
        de = SUELO;
        // juncos
        for (int i = 0; i < 15; i++) {
            boolean der = i >= 11;
            int x = der ? w - 3 - Math.round(azar(i, 81) * w * .09f) : 1 + Math.round(azar(i, 81) * w * .19f);
            float cerca = der ? .55f : 1 - x / (w * .27f);
            int a = Math.round((17 + 19 * azar(i, 82)) * cerca * Math.min(1, (suelo - horizonte) / 48f)) + 9;
            int inclina = azar(i, 83) > .5f ? 1 : -1;
            for (int j = 0; j < a; j++) pon(x + (j > a * .6f ? inclina : 0), suelo - 5 - j, 0);
            if (i % 2 == 0 && a > 17) rect(x + inclina, suelo - 5 - a, 2, 6, 0);
        }
    }

    void bruma() {
        for (int y = horizonte / 3; y < suelo; y++) for (int x = 0; x < w; x++) {
            float d = Math.abs(y - horizonte) / (float) (suelo - horizonte);
            float m = fbm(x / 40f, y / 7f) * 1.5f - d * .55f;
            t[y * w + x] = mezcla(t[y * w + x], 3.6f * k, m * .85f * Math.min(1, (suelo - 4 - y) / 18f));
        }
    }

    void lluvia(int n) {
        int gotas = w * suelo / 260;
        for (int i = 0; i < gotas; i++) {
            int largo = 4 + (int) (azar(i, 101) * 5);
            float y0 = azar(i, 102) * suelo + n * suelo / 4f;
            int y = Math.round(y0) % suelo, x = Math.round(azar(i, 103) * (w + 40)) - Math.round(y * .3f);
            for (int j = 0; j < largo && y + j < suelo - 4; j++) pon(x - j / 3, y + j, i % 3 == 0 ? 5 : 4);
        }
        int alto = suelo - horizonte;
        if (e.tema != Tema.TOKIO) for (int i = 0; i < 16; i++) {       // ondas en el agua
            int edad = (n + i) % 4;
            float p = .15f + .75f * azar(i, 111);
            int cx = Math.round(azar(i, 112) * w), cy = horizonte + Math.round(p * alto);
            float rx = (1.5f + edad * 2.2f) * (.5f + p), ry = rx * .36f;
            for (int g = 0; g < 40; g++) {
                double q = g * Math.PI / 20;
                int y = cy + (int) Math.round(Math.sin(q) * ry);
                if (y < suelo - 5) pon(cx + (int) Math.round(Math.cos(q) * rx), y, edad == 3 ? 3 : 4.3f);
            }
        }
    }

    void nieve(int n) {
        for (int i = 0; i < w * suelo / 210; i++) {
            int y = Math.round(azar(i, 121) * suelo + n * suelo / 4f) % suelo;
            int x = Math.round(azar(i, 122) * w + (float) Math.sin(y / 9f + i) * 3);
            pon(x, y, 5);
            if (i % 4 == 0) { pon(x + 1, y, 5); pon(x, y + 1, 5); pon(x + 1, y + 1, 5); }
        }
    }

    // ---------- temperatura ----------
    // Trazos de cada cifra en una rejilla de 4x10
    static final int[][][] CIFRAS = {
        {{1, 0, 3, 0, 4, 1, 4, 9, 3, 10, 1, 10, 0, 9, 0, 1, 1, 0}},
        {{0, 1, 2, 0, 2, 10}, {0, 10, 4, 10}},
        {{0, 2, 0, 1, 1, 0, 3, 0, 4, 1, 4, 4, 0, 9, 0, 10, 4, 10}},
        {{0, 1, 1, 0, 3, 0, 4, 1, 4, 4, 3, 5, 1, 5}, {3, 5, 4, 6, 4, 9, 3, 10, 1, 10, 0, 9}},
        {{3, 0, 0, 7, 4, 7}, {3, 4, 3, 10}},
        {{4, 0, 0, 0, 0, 4, 3, 4, 4, 5, 4, 9, 3, 10, 1, 10, 0, 9}},
        {{4, 1, 3, 0, 1, 0, 0, 1, 0, 9, 1, 10, 3, 10, 4, 9, 4, 6, 3, 5, 0, 5}},
        {{0, 0, 4, 0, 4, 2, 1, 10}},
        {{1, 0, 3, 0, 4, 1, 4, 4, 3, 5, 1, 5, 0, 4, 0, 1, 1, 0}, {1, 5, 0, 6, 0, 9, 1, 10, 3, 10, 4, 9, 4, 6, 3, 5}},
        {{4, 5, 1, 5, 0, 4, 0, 1, 1, 0, 3, 0, 4, 1, 4, 9, 3, 10, 1, 10, 0, 9}},
    };

    int altoNumero() { return Math.round(Math.min(40, suelo * .27f)); }

    /** Borde izquierdo de los números, para que el texto no los pise. */
    public int inicioNumeros() {
        return e.hayDatos ? w - margen - anchoNumeros() : w - margen;
    }
    int anchoNumeros() {
        int a = altoNumero(), an = Math.round(a * .44f), hueco = Math.round(a * .24f), g = Math.max(3, Math.round(a * .14f));
        String s = "" + e.grados;
        return s.length() * (an + hueco) + Math.round(a * .32f) + g / 2;
    }

    void numeros() {
        int a = altoNumero(), an = Math.round(a * .44f), hueco = Math.round(a * .24f), g = Math.max(3, Math.round(a * .14f));
        String s = "" + e.grados;
        for (int capa = 0; capa < 2; capa++) {
            int d = capa == 0 ? 1 : 0;
            float v = capa == 0 ? 0 : 5;
            int x = inicioNumeros() + g / 2 + d, y = techo + margen + g / 2 - 1 + d;
            for (int i = 0; i < s.length(); i++) {
                char c = s.charAt(i);
                if (c == '-') trazo(x, y + a / 2, x + an - 2, y + a / 2, g, v);
                else for (int[] tr : CIFRAS[c - '0']) for (int q = 0; q + 3 < tr.length; q += 2)
                    trazo(x + tr[q] * an / 4f, y + tr[q + 1] * a / 10f, x + tr[q + 2] * an / 4f, y + tr[q + 3] * a / 10f, g, v);
                x += an + hueco;
            }
            float r = a * .13f, cx = x + r, cy = y + r;
            for (int q = 0; q < 48; q++) {
                double z = q * Math.PI / 24;
                float px = cx + (float) Math.cos(z) * r, py = cy + (float) Math.sin(z) * r;
                trazo(px, py, px, py, Math.max(2, g * 2 / 3), v);
            }
        }
    }

    void trazo(float x0, float y0, float x1, float y1, int g, float v) {
        int pasos = Math.max(1, Math.round(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0)) * 2));
        for (int i = 0; i <= pasos; i++) {
            float x = x0 + (x1 - x0) * i / pasos, y = y0 + (y1 - y0) * i / pasos;
            int ix = Math.round(x) - g / 2, iy = Math.round(y) - g / 2;
            for (int b = 0; b < g; b++) for (int a = 0; a < g; a++) {
                boolean esquina = g > 3 && (a == 0 || a == g - 1) && (b == 0 || b == g - 1);
                if (!esquina) pon(ix + a, iy + b, v);
            }
        }
    }

    // ---------- barras de las 24 horas ----------
    public float centroBarra(int i) { return margen + (w - 2 * margen) * (i + .5f) / 24f; }
    public int baseBarras() { return h - franja - 15; }

    void barras() {
        float mn = 99, mx = -99;
        for (float v : e.temps) { mn = Math.min(mn, v); mx = Math.max(mx, v); }
        float rango = Math.max(6, mx - mn);
        float paso = (w - 2 * margen) / 24f;
        int an = Math.max(2, (int) (paso * .62f));
        int base = baseBarras();
        for (int i = 0; i < 24 && i < e.temps.length; i++) {
            if (Math.abs(i - e.hora) * paso < 7 && i != e.hora) continue;
            int x = Math.round(centroBarra(i) - an / 2f);
            if (i == e.hora) continue;
            int a = 4 + Math.round((e.temps[i] - mn) / rango * 15);
            float v = i < e.hora ? 4 : noche ? 3 : 2;
            for (int y = base - a; y < base; y++) for (int q = 0; q < an; q++)
                if (!e.moja[i] || ((x + q + y) & 1) == 0) {
                    pon(x + q, y, v);
                    if (i < e.hora) fijo[y * w + x + q] = (byte) (e.moja[i] ? LLUEVE : GATO);
                }
        }
        if (e.ahora >= 0 && e.ahora != e.hora) rect(Math.round(centroBarra(e.ahora) - an / 2f), base + 1, an, 1, 5);
        icono(Math.round(centroBarra(e.hora)), base - 9);
    }

    void icono(int cx, int cy) {
        for (int y = -8; y <= 8; y++) for (int x = -8; x <= 8; x++) {
            boolean si;
            float v = 5;
            switch (e.cielo) {
                case LLUVIA: case TORMENTA:
                    if (e.cielo == TORMENTA) {
                        si = y < 0 ? (x >= -1 - (y + 8) / 3 && x <= 4 - (y + 8) / 3) || y > -3 && x > -5 && x < 5
                                   : x >= 1 - y * 5 / 7 && x <= 4 - y;
                        break;
                    }
                    si = y > 0 ? x * x + (y - 2) * (y - 2) <= 32 : Math.abs(x) <= (y + 8) * .68f;
                    break;
                case NIEVE:
                    si = Math.abs(x) + Math.abs(y) <= 8 && (x == 0 || y == 0 || Math.abs(x) == Math.abs(y))
                        || Math.abs(x) + Math.abs(y) == 6 && (Math.abs(x) == 1 || Math.abs(y) == 1);
                    break;
                case CUBIERTO: case NIEBLA:
                    if (e.cielo == NIEBLA) { si = Math.abs(y) <= 5 && (y + 6) % 3 != 0 && Math.abs(x + (y > 0 ? 1 : -1)) <= 6; break; }
                    si = y <= 4 && (crater(x, y, -4, 1, 3.7f) || crater(x, y, 0, -1, 5.2f) || crater(x, y, 5, 1.5f, 3.3f));
                    break;
                default:
                    if (noche) si = x * x + y * y <= 46 && !crater(x, y, 3.5f, -2.5f, 6);
                    else si = x * x + y * y <= 40;
                    break;
            }
            if (si) pon(cx + x, cy + y, v);
        }
    }
}
