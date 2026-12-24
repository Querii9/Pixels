using System.Runtime.InteropServices;

namespace OrillaPlus;

/// <summary>El paisaje en el escritorio: una ventana sin bordes que se queda detrás de las demás.</summary>
sealed class Ventana : Form
{
    enum Zona { Nada, Horas, Pase, Casa, Agua, Lugar, Anterior, Pausa, Siguiente }

    readonly Ajustes a;
    readonly Musica musica;
    readonly System.Windows.Forms.Timer latido = new() { Interval = 420 }, rapido = new() { Interval = 95 };
    Meteo datos;
    Lugar deQuien;
    bool fallo, bajando;
    DateTime proximo = DateTime.MinValue;
    int n, mirada = -1, pase = -1, pez, luces;
    float pezX;
    DateTime lucesEn;
    Escena esc;
    Foto foto;
    readonly Bitmap[] hojas = new Bitmap[Escena.FOTOGRAMAS];
    Bitmap suelta;
    string clave = "";
    Point? agarre;
    bool lista;

    internal Ventana(Ajustes a, Musica musica)
    {
        this.a = a; this.musica = musica;
        Text = "Orilla+"; Icon = Programa.Icono;
        FormBorderStyle = FormBorderStyle.None; ShowInTaskbar = false; StartPosition = FormStartPosition.Manual;
        AutoScaleMode = AutoScaleMode.None; MinimumSize = new Size(220, 150);
        SetStyle(ControlStyles.AllPaintingInWmPaint | ControlStyles.UserPaint | ControlStyles.OptimizedDoubleBuffer | ControlStyles.ResizeRedraw, true);
        Size = new Size(a.Ancho, a.Alto);
        Location = Sitio();
        TopMost = a.Encima;
        latido.Tick += (_, _) => { if (pez == 0 && pase < 0) { n = (n + 1) % Escena.FOTOGRAMAS; Invalidate(); } Refresca(); Coloca(); };
        rapido.Tick += (_, _) => Avanza();
        lista = true;
        latido.Start();
        Refresca();
    }

    /// <summary>Donde se dejó, si aún hay una pantalla ahí; si no, arriba a la derecha.</summary>
    Point Sitio()
    {
        var r = new Rectangle(a.X, a.Y, a.Ancho, a.Alto);
        if (a.X != int.MinValue && Screen.AllScreens.Any(s => { var i = Rectangle.Intersect(s.WorkingArea, r); return i.Width > 60 && i.Height > 60; })) return r.Location;
        var z = Screen.PrimaryScreen.WorkingArea;
        return new Point(z.Right - a.Ancho - 32, z.Top + 32);
    }

    // ---------- datos ----------
    async void Refresca()
    {
        var l = a.Actual;
        if (l != deQuien) { deQuien = l; datos = l == null ? null : Meteo.Anterior(l); fallo = false; proximo = DateTime.MinValue; mirada = -1; Rehace(); }
        if (l == null || bajando || DateTime.Now < proximo) return;
        bajando = true;
        try
        {
            var d = await Meteo.Baja(l);
            if (l == a.Actual) { datos = d; fallo = false; }
            proximo = DateTime.Now.AddMinutes(30);
        }
        catch (Exception) { fallo = true; proximo = DateTime.Now.AddMinutes(2); }
        finally { bajando = false; }
        if (!IsDisposed) Rehace();
    }
    internal void Actualiza() { proximo = DateTime.MinValue; Refresca(); }

    Foto Mira()
    {
        int hora = pase >= 0 ? pase : mirada;
        string lugar = a.Actual?.Nombre ?? "Orilla+";
        var f = a.Actual == null ? Meteo.SinDatos(lugar, false) : datos == null ? Meteo.SinDatos(lugar, fallo) : datos.Mira(lugar, hora, a);
        if (a.Actual == null) f.Texto = Idioma.t("Elige una ciudad", "Choose a city");
        f.Estado.cancion = musica.Cancion;
        f.Estado.luces = DateTime.Now - lucesEn < TimeSpan.FromHours(6) ? luces : 0;
        f.Estado.pez = pez; f.Estado.pezX = pezX;
        return f;
    }
    /// <summary>Algo ha cambiado: se tira lo pintado y se vuelve a pintar según haga falta.</summary>
    internal void Rehace() { clave = ""; if (lista) Invalidate(); }

    static string Clave(Foto f, Size z)
    {
        var e = f.Estado;
        return $"{z.Width}x{z.Height}|{f.Lugar}|{f.Texto}|{f.Reloj}|{e.cielo},{e.momento},{(int)(e.recorrido * 60)},{e.grados},{e.hora},{e.ahora},{e.tema},{e.navidad},{e.reyes},{e.faltan},{e.luces}|{e.cancion?.titulo}|{e.cancion?.artista}|{e.cancion?.suena}|{e.cancion?.portada?.GetHashCode()}";
    }

    // ---------- pintado ----------
    protected override void OnPaintBackground(PaintEventArgs e) { }
    protected override void OnPaint(PaintEventArgs e)
    {
        e.Graphics.CompositingMode = System.Drawing.Drawing2D.CompositingMode.SourceCopy;
        e.Graphics.DrawImageUnscaled(Hoja(), 0, 0);
    }
    Bitmap Hoja()
    {
        var z = ClientSize;
        foto = Mira();
        if (pez > 0 || pase >= 0)     // de una en una: no se vuelven a ver
        {
            esc = Pintor.Monta(foto, z.Width, z.Height);
            suelta?.Dispose();
            return suelta = Pintor.Pinta(esc, foto, z.Width, z.Height, n, pase >= 0);
        }
        string k = Clave(foto, z);
        if (k != clave) { clave = k; for (int i = 0; i < hojas.Length; i++) { hojas[i]?.Dispose(); hojas[i] = null; } esc = Pintor.Monta(foto, z.Width, z.Height); }
        return hojas[n] ??= Pintor.Pinta(esc, foto, z.Width, z.Height, n, false);
    }

    void Avanza()
    {
        if (pez > 0 && ++pez > Escena.PASOS_PEZ) pez = 0;
        if (pase >= 0) { if (++paso % 3 == 0 && ++pase > 23) pase = -1; if (paso % 4 == 0) n = (n + 1) % Escena.FOTOGRAMAS; }
        if (pez == 0 && pase < 0) { rapido.Stop(); clave = ""; }
        Invalidate();
    }
    int paso;

    // ---------- ratón ----------
    Zona En(Point p, out int hora)
    {
        hora = -1;
        if (esc == null) return Zona.Nada;
        int s = Pintor.Escala(ClientSize.Width, ClientSize.Height), x = p.X / s, y = p.Y / s;
        if (esc.franja > 0 && y >= esc.cimaFranja())
        {
            for (int i = 0; i < 3; i++) if (System.Math.Abs(x - esc.centroMando(i)) <= 11) return Zona.Anterior + i;
            return Zona.Nada;
        }
        bool barras = esc.conBarras && foto?.Estado.temps != null;
        if (barras && System.Math.Abs(x - (esc.w - esc.margen - 4)) < 10 && System.Math.Abs(y - (esc.suelo - 4)) < 9) return Zona.Pase;
        if (barras && y > esc.suelo + 3 && x >= esc.margen - 3 && x <= esc.w - esc.margen + 3)
        {
            hora = Enumerable.Range(0, 24).MinBy(h => System.Math.Abs(esc.centroBarra(h) - x));
            return Zona.Horas;
        }
        int casa = Math.round(esc.w * .655f);
        bool ciudad = foto?.Estado.tema is Tema.TOKIO or Tema.OSAKA or Tema.CALDES;
        if (ciudad ? x > esc.w * .64f && y > esc.margen + 40 && y < esc.horizonte : x > casa - 6 && x < casa + 36 && y > esc.horizonte - 26 && y < esc.horizonte + 6) return Zona.Casa;
        if (y > esc.horizonte && y < esc.suelo) return Zona.Agua;
        if (y < esc.margen + 14 && x < esc.inicioNumeros()) return Zona.Lugar;
        return Zona.Nada;
    }
    protected override void OnMouseDown(MouseEventArgs e) { if (e.Button == MouseButtons.Left) agarre = e.Location; }
    protected override void OnMouseMove(MouseEventArgs e)
    {
        if (agarre is Point p)
        {
            if (System.Math.Abs(e.X - p.X) + System.Math.Abs(e.Y - p.Y) < 6) return;
            agarre = null;
            ReleaseCapture();
            SendMessage(Handle, 0xA1 /* WM_NCLBUTTONDOWN */, 2 /* HTCAPTION */, 0);     // Windows la mueve
            return;
        }
        var z = En(e.Location, out int hora);
        Cursor = z == Zona.Nada || z == Zona.Lugar && a.Lugares.Count < 2 ? Cursors.Default : Cursors.Hand;
        // Al pasar por las barras se ve esa hora
        if (pase < 0 && pez == 0 && hora != mirada) { mirada = hora; Invalidate(); }
    }
    protected override void OnMouseLeave(EventArgs e) { agarre = null; if (mirada >= 0) { mirada = -1; Invalidate(); } }
    protected override void OnMouseUp(MouseEventArgs e)
    {
        if (e.Button == MouseButtons.Right) { Programa.Menu().Show(this, e.Location); return; }
        if (e.Button != MouseButtons.Left || agarre == null) return;
        agarre = null;
        if (a.Actual == null) { Programa.NuevaCiudad(); return; }
        var z = En(e.Location, out _);
        switch (z)
        {
            case Zona.Agua: Salta(); break;
            case Zona.Casa: luces = foto.Estado.encendida() ? 2 : 1; lucesEn = DateTime.Now; Rehace(); break;
            case Zona.Pase: mirada = -1; paso = 0; pase = pase >= 0 ? -1 : 0; if (pase >= 0) rapido.Start(); Rehace(); break;
            case Zona.Lugar: Otro(1); break;
            case Zona.Anterior: case Zona.Pausa: case Zona.Siguiente: _ = Programa.Manda(z - Zona.Anterior); break;
        }
    }
    protected override void OnMouseWheel(MouseEventArgs e) => Otro(e.Delta < 0 ? 1 : -1);
    internal void Salta() { if (pez > 0 || pase >= 0) return; pez = 1; pezX = Random.Shared.NextSingle(); rapido.Start(); Invalidate(); }
    void Otro(int d)
    {
        if (a.Lugares.Count < 2) return;
        a.Visto = Math.floorMod(a.Visto + d, a.Lugares.Count);
        a.Guarda(); Refresca();
    }

    // ---------- ventana ----------
    internal void Mide(int w, int h) { Size = new Size(w, h); Recuerda(); }
    void Recuerda()
    {
        if (!lista || WindowState != FormWindowState.Normal) return;
        a.X = Left; a.Y = Top; a.Ancho = Width; a.Alto = Height;
        a.Guarda();
    }
    protected override void OnResizeEnd(EventArgs e) { base.OnResizeEnd(e); Recuerda(); }
    internal void Encima(bool si) { a.Encima = si; a.Guarda(); colocando = true; TopMost = si; colocando = false; Coloca(); }

    protected override CreateParams CreateParams { get { var c = base.CreateParams; c.ExStyle |= 0x80; return c; } }     // fuera de Alt+Tab
    protected override bool ShowWithoutActivation => true;
    protected override void OnHandleCreated(EventArgs e)
    {
        base.OnHandleCreated(e);
        int redondo = 2;
        DwmSetWindowAttribute(Handle, 33 /* esquinas */, ref redondo, 4);
    }
    protected override void OnShown(EventArgs e) { base.OnShown(e); Coloca(); }

    IntPtr escritorio;
    bool colocando;
    /// <summary>
    /// Justo encima del escritorio y debajo de todo lo demás. Se mira en cada latido, porque Windows + D
    /// sube el escritorio y la taparía.
    /// </summary>
    void Coloca()
    {
        if (a.Encima || !IsHandleCreated) return;
        if (!IsWindow(escritorio) || FindWindowEx(escritorio, 0, "SHELLDLL_DefView", null) == 0)
        {
            escritorio = 0;
            EnumWindows((h, _) => { if (FindWindowEx(h, 0, "SHELLDLL_DefView", null) == 0) return true; escritorio = h; return false; }, 0);
            if (escritorio == 0) return;     // el Explorador se está reiniciando
        }
        IntPtr arriba = GetWindow(escritorio, 3 /* la de encima */);
        if (arriba == Handle) return;
        colocando = true;
        SetWindowPos(Handle, arriba, 0, 0, 0, 0, 0x13 /* sin mover, medir ni activar */);
        colocando = false;
    }
    protected override void WndProc(ref Message m)
    {
        if (m.Msg == 0x46 /* WM_WINDOWPOSCHANGING */ && lista && !a.Encima && !colocando)
        {
            var p = Marshal.PtrToStructure<POS>(m.LParam);
            p.flags |= 4;     // que no suba al tocarla
            Marshal.StructureToPtr(p, m.LParam, false);
        }
        base.WndProc(ref m);
        if (m.Msg == 0x84 /* WM_NCHITTEST */ && m.Result == 1)
        {
            // Los bordes estiran la ventana
            var p = PointToClient(new Point((short)(m.LParam.ToInt64() & 0xffff), (short)(m.LParam.ToInt64() >> 16 & 0xffff)));
            int b = 7, x = p.X < b ? -1 : p.X >= Width - b ? 1 : 0, y = p.Y < b ? -1 : p.Y >= Height - b ? 1 : 0;
            if (x != 0 || y != 0) m.Result = y < 0 ? 13 + x : y > 0 ? 16 + x : x < 0 ? 10 : 11;
        }
    }
    protected override void Dispose(bool d)
    {
        lista = false;
        if (d) { latido.Dispose(); rapido.Dispose(); foreach (var h in hojas) h?.Dispose(); suelta?.Dispose(); }
        base.Dispose(d);
    }

    [StructLayout(LayoutKind.Sequential)] struct POS { public IntPtr hwnd, detras; public int x, y, cx, cy; public uint flags; }
    [DllImport("user32.dll")] static extern bool ReleaseCapture();
    [DllImport("user32.dll")] static extern IntPtr SendMessage(IntPtr h, int m, IntPtr w, IntPtr l);
    [DllImport("user32.dll")] static extern bool SetWindowPos(IntPtr h, IntPtr detras, int x, int y, int cx, int cy, uint f);
    delegate bool Mirador(IntPtr h, IntPtr l);
    [DllImport("user32.dll")] static extern bool EnumWindows(Mirador m, IntPtr l);
    [DllImport("user32.dll")] static extern bool IsWindow(IntPtr h);
    [DllImport("user32.dll")] static extern IntPtr GetWindow(IntPtr h, uint cual);
    [DllImport("user32.dll", CharSet = CharSet.Unicode)] static extern IntPtr FindWindowEx(IntPtr padre, IntPtr tras, string clase, string titulo);
    [DllImport("dwmapi.dll")] static extern int DwmSetWindowAttribute(IntPtr h, int a, ref int v, int n);
}
