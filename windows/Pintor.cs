using System.Drawing.Drawing2D;
using System.Drawing.Imaging;
using System.Drawing.Text;
using System.Runtime.InteropServices;

namespace OrillaPlus;

/// <summary>Convierte la escena en imágenes del tamaño de la ventana y escribe los textos encima.</summary>
static class Pintor
{
    static readonly PrivateFontCollection letras = new();
    static readonly FontFamily letra = Carga();
    static readonly StringFormat formato = new(StringFormat.GenericTypographic) { FormatFlags = StringFormat.GenericTypographic.FormatFlags | StringFormatFlags.MeasureTrailingSpaces | StringFormatFlags.NoWrap };

    static FontFamily Carga()
    {
        using var s = typeof(Pintor).Assembly.GetManifestResourceStream("pixel.ttf");
        var b = new byte[s.Length];
        s.ReadExactly(b);
        IntPtr p = Marshal.AllocCoTaskMem(b.Length);     // GDI+ la sigue leyendo de aquí: no se libera
        Marshal.Copy(b, 0, p, b.Length);
        letras.AddMemoryFont(p, b.Length);
        return letras.Families[0];
    }

    /// <summary>Píxeles de pantalla por píxel del dibujo.</summary>
    internal static int Escala(int w, int h)
    {
        double s = System.Math.Min(w / 195.0, h / 130.0);
        if (s > 2) s = System.Math.Max(2, System.Math.Min(s, h / 205.0));     // en grande, más paisaje en vez de píxeles enormes
        return System.Math.Max(1, (int)System.Math.Round(s));
    }

    internal static Escena Monta(Foto f, int w, int h)
    {
        int s = Escala(w, h);
        return new Escena((w + s - 1) / s, (h + s - 1) / s, f.Estado);
    }

    internal static Bitmap Pinta(Escena esc, Foto f, int w, int h, int n, bool corriendo)
    {
        int s = Escala(w, h);
        int[] px = esc.pinta(n);
        var b = new Bitmap(w, h, PixelFormat.Format32bppPArgb);
        var d = b.LockBits(new Rectangle(0, 0, w, h), ImageLockMode.WriteOnly, PixelFormat.Format32bppPArgb);
        var fila = new int[w];
        for (int y = 0; y < h; y++)
        {
            if (y % s == 0) for (int x = 0, o = y / s * esc.w; x < w; x++) fila[x] = px[o + x / s];
            Marshal.Copy(fila, 0, d.Scan0 + y * d.Stride, w);
        }
        b.UnlockBits(d);
        using var g = Graphics.FromImage(b);
        g.TextRenderingHint = TextRenderingHint.AntiAlias;
        g.SmoothingMode = SmoothingMode.None;
        Textos(g, esc, f, s);
        if (esc.conBarras && f.Estado.temps != null) Pega(g, corriendo ? Dibujo.pausa(4) : Dibujo.play(4), esc, esc.w - esc.margen - 7, esc.suelo - 8, s);
        return b;
    }

    static Color Tono(Escena e, int v) => Color.FromArgb(unchecked((int)0xff000000) | e.pal[v]);

    static void Pega(Graphics g, Cuadro q, Escena e, int x, int y, int s)
    {
        for (int j = 0; j < q.h; j++) for (int i = 0; i < q.w; i++)
        {
            int v = q.t[j * q.w + i];
            if (v < 0) continue;
            using var b = new SolidBrush(Tono(e, v));
            g.FillRectangle(b, (x + i) * s, (y + j) * s, s, s);
        }
    }

    static float Mide(Graphics g, string t, Font f) => g.MeasureString(t, f, int.MaxValue, formato).Width;
    static string Corta(Graphics g, string t, Font f, float cabe)
    {
        if (Mide(g, t, f) <= cabe) return t;
        while (t.Length > 1 && Mide(g, t.TrimEnd() + "…", f) > cabe) t = t[..^1];
        return t.TrimEnd() + "…";
    }
    /// <summary>Escribe con la línea de base en y. lado: 0 desde x, 1 centrado en x.</summary>
    static void Escribe(Graphics g, string t, Font f, float x, float y, Color c, Color? sombra, int lado, int s)
    {
        if (lado == 1) x -= Mide(g, t, f) / 2;
        float sube = f.Size * letra.GetCellAscent(FontStyle.Regular) / letra.GetEmHeight(FontStyle.Regular);
        if (sombra is Color o) { using var b = new SolidBrush(o); g.DrawString(t, f, b, x + s * .6f, y - sube + s * .6f, formato); }
        using var p = new SolidBrush(c);
        g.DrawString(t, f, p, x, y - sube, formato);
    }

    static void Textos(Graphics g, Escena esc, Foto f, int s)
    {
        Color claro = Tono(esc, 5), medio = Tono(esc, 4), sombra = Tono(esc, 0);
        Font L(float t) => new(letra, t * s, FontStyle.Regular, GraphicsUnit.Pixel);
        using Font f14 = L(14), f105 = L(10.5f), f11 = L(11), f9 = L(9);
        float m = esc.margen * s, sitio = esc.inicioNumeros() * s - m - 6 * s, y = (esc.margen + 8) * s;
        Escribe(g, Corta(g, f.Lugar, f14, sitio), f14, m, y, claro, sombra, 0, s);
        // La segunda línea se parte por palabras si no cabe
        string linea = "";
        y += 12 * s;
        foreach (string palabra in f.Texto.Split(' '))
        {
            string prueba = linea == "" ? palabra : linea + " " + palabra;
            if (linea != "" && Mide(g, prueba, f105) > sitio) { Escribe(g, linea, f105, m, y, claro, sombra, 0, s); y += 10 * s; linea = palabra; }
            else linea = prueba;
        }
        Escribe(g, linea, f105, m, y, claro, sombra, 0, s);
        if (f.Estado.faltan >= 0) Escribe(g, Meteo.Cuenta(f.Estado.faltan), f105, m, y + 11 * s, claro, sombra, 0, s);
        if (esc.franja > 0)
        {
            var k = f.Estado.cancion;
            float x = esc.inicioCancion() * s, cabe = (esc.centroMando(0) - 9) * s - x;
            bool solo = k.artista == "";
            Escribe(g, Corta(g, k.titulo, f11, cabe), f11, x, (esc.cimaFranja() + (solo ? 17 : 12)) * s, claro, null, 0, s);
            if (!solo) Escribe(g, Corta(g, k.artista, f9, cabe), f9, x, (esc.cimaFranja() + 22) * s, medio, null, 0, s);
        }
        if (!esc.conBarras || f.Estado.temps == null) return;
        for (int h = 0; h < 24; h += 6) Escribe(g, h + ":00", f9, Math.max(esc.centroBarra(h), esc.margen + 8) * s, (esc.baseBarras() + 10) * s, medio, null, 1, s);
        Escribe(g, f.Reloj, f11, Math.max(esc.margen + 8, Math.min(esc.w - esc.margen - 8, esc.centroBarra(f.Estado.hora))) * s, (esc.baseBarras() - 21) * s, claro, null, 1, s);
    }
}
