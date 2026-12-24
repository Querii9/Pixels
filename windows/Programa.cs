using System.Diagnostics;

namespace OrillaPlus;

static class Programa
{
    internal static readonly Icon Icono = new(typeof(Programa).Assembly.GetManifestResourceStream("orilla.ico"));
    static Ajustes a;
    static readonly Musica musica = new();
    static Ventana ventana;
    static NotifyIcon bandeja;

    [STAThread]
    static void Main(string[] args)
    {
        ApplicationConfiguration.Initialize();
        if (args is ["--prova", var carpeta]) { Prueba.Pinta(carpeta); return; }
        using var una = new Mutex(true, "OrillaPlus", out bool primera);
        if (!primera) return;
        a = Ajustes.Lee();
        Idioma.elegido = a.Idioma;
        bandeja = new NotifyIcon { Icon = Icono, Text = "Orilla+", Visible = true };
        // Se hace de nuevo al pulsar, antes de que se abra, para que salga al día
        bandeja.MouseDown += (_, e) => { if (e.Button == MouseButtons.Right) bandeja.ContextMenuStrip = Menu(); };
        bandeja.ContextMenuStrip = Menu();
        Abre();
        var vigia = new System.Windows.Forms.Timer { Interval = 1000 };
        vigia.Tick += async (_, _) =>
        {
            // Si el Explorador se reinicia, se lleva las ventanas que cuelgan del escritorio
            if (ventana.IsDisposed || !ventana.IsHandleCreated) Abre();
            if (await musica.Mira()) ventana.Rehace();
        };
        vigia.Start();
        if (a.Lugares.Count == 0) ventana.BeginInvoke(NuevaCiudad);
        Application.Run();
        bandeja.Visible = false;
    }
    static void Abre() { if (ventana is { IsDisposed: false }) ventana.Dispose(); ventana = new Ventana(a, musica); ventana.Show(); }

    internal static async Task Manda(int que) { await musica.Manda(que); await Task.Delay(150); if (await musica.Mira()) ventana.Rehace(); }

    static bool buscando;
    internal static void NuevaCiudad()
    {
        if (buscando) return;
        buscando = true;
        var l = Dialogos.Ciudad();
        buscando = false;
        if (l == null) return;
        int ya = a.Lugares.FindIndex(x => x.Lat == l.Lat && x.Lon == l.Lon);
        if (ya < 0) { a.Lugares.Add(l); ya = a.Lugares.Count - 1; }
        a.Visto = ya; a.Guarda();
        ventana.Actualiza();
    }

    internal static ContextMenuStrip Menu()
    {
        var m = new ContextMenuStrip();
        void Cambia(Action q) { q(); a.Guarda(); ventana.Rehace(); }
        static ToolStripMenuItem Pon(ToolStripItemCollection d, string t, bool marca, Action q) { var i = new ToolStripMenuItem(t) { Checked = marca }; i.Click += (_, _) => q(); d.Add(i); return i; }
        static ToolStripMenuItem Grupo(ContextMenuStrip m, string t) { var i = new ToolStripMenuItem(t); m.Items.Add(i); return i; }

        for (int i = 0; i < a.Lugares.Count; i++) { int k = i; Pon(m.Items, a.Lugares[i].Nombre, a.Lugares[i] == a.Actual, () => { a.Visto = k; a.Guarda(); ventana.Actualiza(); }); }
        Pon(m.Items, Idioma.t("Añadir una ciudad…", "Add a city…"), false, NuevaCiudad);
        if (a.Lugares.Count > 1) Pon(m.Items, Idioma.t("Quitar «", "Remove “") + a.Actual.Nombre + Idioma.t("»", "”"), false, () => { a.Lugares.Remove(a.Actual); a.Visto = 0; a.Guarda(); ventana.Actualiza(); });
        m.Items.Add(new ToolStripSeparator());
        var tema = Grupo(m, Idioma.t("Tema", "Theme"));
        string[] temas = [Idioma.t("Automático", "Automatic"), Idioma.t("Ninguno", "None"), Idioma.t("Navidad", "Christmas"), Idioma.t("Japón (Fuji)", "Japan (Fuji)"), Idioma.t("Tokio (Shibuya)", "Tokyo (Shibuya)"), Idioma.t("Osaka (Dotonbori)", "Osaka (Dotonbori)")];
        for (int i = 0; i < temas.Length; i++) { int k = i; Pon(tema.DropDownItems, temas[i], a.Tema == i, () => Cambia(() => a.Tema = k)); }
        Pon(m.Items, Idioma.t("Fecha del viaje a Japón…", "Date of your trip to Japan…"), a.Viaje != null, () => { var d = a.Viaje; if (Dialogos.Viaje(ref d)) Cambia(() => a.Viaje = d); });
        var mide = Grupo(m, Idioma.t("Tamaño", "Size"));
        foreach (var (t, w, h) in new[] { (Idioma.t("Pequeño", "Small"), 390, 200), (Idioma.t("Mediano", "Medium"), 390, 410), (Idioma.t("Grande", "Large"), 585, 615), (Idioma.t("Panorámico", "Panoramic"), 1000, 420) })
            Pon(mide.DropDownItems, t, a.Ancho == w && a.Alto == h, () => ventana.Mide(w, h));
        var lengua = Grupo(m, Idioma.t("Idioma", "Language"));
        foreach (var (t, k) in new[] { ("Català", "ca"), ("Castellano", "es"), ("English", "en") }) Pon(lengua.DropDownItems, t, a.Idioma == k, () => Cambia(() => Idioma.elegido = a.Idioma = k));
        m.Items.Add(new ToolStripSeparator());
        Pon(m.Items, Idioma.t("Siempre visible", "Always on top"), a.Encima, () => ventana.Encima(!a.Encima));
        Pon(m.Items, Idioma.t("Arrancar con Windows", "Start with Windows"), Ajustes.ConWindows, () => Ajustes.ConWindows = !Ajustes.ConWindows);
        Pon(m.Items, Idioma.t("Actualizar el tiempo", "Refresh the weather"), false, () => ventana.Actualiza());
        Pon(m.Items, "GitHub", false, () => Process.Start(new ProcessStartInfo("https://github.com/Querii9/pixels") { UseShellExecute = true })?.Dispose());
        m.Items.Add(new ToolStripSeparator());
        Pon(m.Items, Idioma.t("Salir", "Quit"), false, Application.Exit);
        return m;
    }
}
