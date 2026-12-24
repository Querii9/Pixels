package dev.nonit0.orilla;

/** Fiestas y viajes: qué tema toca y los dibujos que añade al paisaje. Java puro, como Escena. */
public final class Tema {
    public static final int NINGUNO = 0, NAVIDAD = 1, JAPON = 2, TOKIO = 3, OSAKA = 4, CALDES = 5;
    public static boolean japones(int t) { return t >= JAPON && t <= OSAKA; }

    /** El que toca solo: en Japón, el de allí; en casa, el de la fecha. Mes de 1 a 12. */
    public static int solo(double lat, double lon, int mes, int dia) {
        int j = japon(lat, lon);
        if (j != NINGUNO) return j;
        if (cerca(lat, lon, 41.63, 2.165, .04)) return CALDES;
        return navidad(mes, dia) ? NAVIDAD : NINGUNO;
    }
    public static boolean navidad(int mes, int dia) { return mes == 12 || mes == 1 && dia <= 6; }
    public static boolean reyes(int mes, int dia) { return mes == 1 && dia == 5; }
    /** A ojo, por cajas; la primera deja fuera Corea. */
    static int japon(double lat, double lon) {
        if (cerca(lat, lon, 35.68, 139.7, .5)) return TOKIO;
        if (cerca(lat, lon, 34.69, 135.5, .2)) return OSAKA;
        boolean dentro = lat > 30 && lat < 34.3 && lon > 129.5 && lon < 142 || lat >= 34.3 && lat < 41.6 && lon > 131 && lon < 142.2
            || lat >= 41.3 && lat < 45.6 && lon > 139.3 && lon < 145.9 || lat > 24 && lat <= 30 && lon > 122.9 && lon < 131.4;
        return dentro ? JAPON : NINGUNO;
    }
    private static boolean cerca(double a, double b, double lat, double lon, double r) { return Math.abs(a - lat) < r && Math.abs(b - lon) < r; }

    // Tonos: 0-5 los del cielo; ; rojo  < rojo oscuro  6 amarillo  8 y 9 naranja  : verde  A rosa  B cian  C madera  D madera oscura
    /** El avión del viaje, 19x8. */
    static Cuadro avion(boolean luz) {
        return new Cuadro(19, 8).filas(0, 0, false,
            ";.....33...........",
            ";;.....33..........",
            ";;;.....55.........",
            "555555555555555555.",
            ".555155155155155115",
            "...55555555555555..",
            ".......4433........",
            ".....4433..........").pon(0, 3, luz ? Escena.ROJO : 5);
    }
}
