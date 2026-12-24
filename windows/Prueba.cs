using System.Drawing.Imaging;

namespace OrillaPlus;

/// <summary>Pinta unas cuantas ventanas a un fichero, para ver que los textos quedan en su sitio.</summary>
static class Prueba
{
    internal static void Pinta(string carpeta)
    {
        Directory.CreateDirectory(carpeta);
        Foto F(int tema, int cielo, int momento, int hora, int grados, string lugar, string texto, bool suena, int faltan)
        {
            var f = new Foto { Lugar = lugar, Texto = texto, Reloj = hora + ":00" };
            var e = f.Estado;
            e.tema = tema; e.cielo = cielo; e.momento = momento; e.hora = hora; e.ahora = hora; e.grados = grados; e.faltan = faltan; e.recorrido = .4f; e.fase = .45f;
            e.temps = Enumerable.Range(0, 24).Select(h => 10 - 6 * (float)System.Math.Cos((h - 3) * System.Math.PI / 12)).ToArray();
            e.moja = Enumerable.Range(0, 24).Select(h => h is 15 or 16).ToArray();
            if (suena) e.cancion = new Escena.Cancion { titulo = "Cançó de prova amb un títol llarg", artista = "Artista", suena = true };
            return f;
        }
        using var o = new Bitmap(1000, 840);
        using (var g = Graphics.FromImage(o))
        {
            void P(Foto f, int x, int y, int w, int h) { using var b = Pintor.Pinta(Pintor.Monta(f, w, h), f, w, h, 1, false); g.DrawImageUnscaled(b, x, y); }
            P(F(Tema.NAVIDAD, 0, Escena.NOCHE, 21, 4, "Vora el llac", "Nit serena", true, 30), 0, 0, 390, 410);
            P(F(Tema.TOKIO, 0, Escena.OCASO, 17, 9, "Tòquio", "Posta 16:45", false, -1), 400, 0, 600, 410);
            P(F(Tema.OSAKA, 0, Escena.NOCHE, 20, 7, "Osaka", "Nit serena", true, -1), 0, 420, 1000, 420);
        }
        o.Save(Path.Combine(carpeta, "prova.png"), ImageFormat.Png);
    }
}
