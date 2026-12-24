using System.Drawing.Drawing2D;
using Windows.Media.Control;

namespace OrillaPlus;

/// <summary>La música que suena en Windows, sea del programa que sea: los mismos controles que salen junto al volumen.</summary>
sealed class Musica
{
    GlobalSystemMediaTransportControlsSessionManager manager;
    GlobalSystemMediaTransportControlsSession sesion;
    string clave = "";
    int intentos;
    DateTime parada = DateTime.MinValue;
    bool mirando;

    /// <summary>Lo que suena, o null.</summary>
    internal Escena.Cancion Cancion { get; private set; }

    /// <summary>Se llama cada segundo. Devuelve true si ha cambiado algo que se ve.</summary>
    internal async Task<bool> Mira()
    {
        if (mirando) return false;
        mirando = true;
        try
        {
            manager ??= await GlobalSystemMediaTransportControlsSessionManager.RequestAsync();
            var s = manager.GetCurrentSession();
            var p = s == null ? null : await s.TryGetMediaPropertiesAsync();
            sesion = s;
            if (p == null || string.IsNullOrEmpty(p.Title)) return Pon(null, "");
            bool suena = s.GetPlaybackInfo().PlaybackStatus == GlobalSystemMediaTransportControlsSessionPlaybackStatus.Playing;
            // En pausa se queda media hora
            if (suena) parada = DateTime.MinValue; else if (parada == DateTime.MinValue) parada = DateTime.Now;
            if (!suena && DateTime.Now - parada > TimeSpan.FromMinutes(30)) return Pon(null, "");
            string tema = p.Title + "\n" + p.Artist, nueva = tema + "\n" + suena;
            bool otra = !clave.StartsWith(tema + "\n");
            if (otra) intentos = 0;
            // La portada suele llegar un poco después que el título
            bool falta = Cancion?.portada == null && intentos < 6;
            if (nueva == clave && !falta) return false;
            var c = new Escena.Cancion { titulo = p.Title, artista = p.Artist ?? "", suena = suena, portada = otra ? null : Cancion?.portada };
            if (c.portada == null) { intentos++; c.portada = await Portada(p.Thumbnail); }
            if (nueva == clave && c.portada == null) return false;
            return Pon(c, nueva);
        }
        catch (Exception) { sesion = null; manager = null; return Pon(null, ""); }     // el reproductor se ha cerrado a medias
        finally { mirando = false; }
    }
    bool Pon(Escena.Cancion c, string k)
    {
        bool cambia = k != clave || c?.portada != Cancion?.portada;
        Cancion = c; clave = k;
        return cambia;
    }

    static async Task<int[]> Portada(Windows.Storage.Streams.IRandomAccessStreamReference r)
    {
        if (r == null) return null;
        try
        {
            using var s = await r.OpenReadAsync();
            using var mem = new MemoryStream();
            await s.AsStreamForRead().CopyToAsync(mem);
            using var foto = new Bitmap(mem);
            return Reduce(foto);
        }
        catch (Exception) { return null; }
    }
    static int[] Reduce(Bitmap foto)
    {
        int n = Escena.PORTADA, lado = System.Math.Min(foto.Width, foto.Height);
        using var b = new Bitmap(n, n);
        using (var g = Graphics.FromImage(b))
        {
            g.InterpolationMode = InterpolationMode.HighQualityBicubic;
            g.PixelOffsetMode = PixelOffsetMode.HighQuality;
            g.DrawImage(foto, new Rectangle(0, 0, n, n), new Rectangle((foto.Width - lado) / 2, (foto.Height - lado) / 2, lado, lado), GraphicsUnit.Pixel);
        }
        var px = new int[n * n];
        for (int y = 0; y < n; y++) for (int x = 0; x < n; x++) px[y * n + x] = b.GetPixel(x, y).ToArgb();
        return px;
    }

    /// <summary>0 anterior, 1 pausa o seguir, 2 siguiente.</summary>
    internal async Task Manda(int que)
    {
        if (sesion == null) return;
        try
        {
            if (que == 0) await sesion.TrySkipPreviousAsync();
            else if (que == 2) await sesion.TrySkipNextAsync();
            else await sesion.TryTogglePlayPauseAsync();
        }
        catch (Exception) { }
    }
}
