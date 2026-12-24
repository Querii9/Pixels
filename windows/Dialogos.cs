namespace OrillaPlus;

static class Dialogos
{
    static Form Marco(string titulo, int w, int h) => new()
    {
        Text = titulo, ClientSize = new Size(w, h), FormBorderStyle = FormBorderStyle.FixedDialog, MaximizeBox = false, MinimizeBox = false,
        StartPosition = FormStartPosition.CenterScreen, TopMost = true, Font = new Font("Segoe UI", 10), BackColor = Color.FromArgb(18, 27, 58), ForeColor = Color.FromArgb(255, 240, 192),
        AutoScaleMode = AutoScaleMode.Dpi, Icon = Programa.Icono
    };
    static Button Boton(string t, Form f) => new() { Text = t, FlatStyle = FlatStyle.Flat, BackColor = Color.FromArgb(51, 57, 127), ForeColor = f.ForeColor, Height = 32 };

    /// <summary>Busca una ciudad. Null si se cierra sin elegir.</summary>
    internal static Lugar Ciudad()
    {
        using var f = Marco("Orilla+ · " + Idioma.t("Ciudad", "City"), 400, 330);
        var caja = new TextBox { Left = 16, Top = 16, Width = 270 };
        var ve = Boton(Idioma.t("Buscar", "Search"), f); ve.SetBounds(296, 14, 88, 30);
        var dice = new Label { Left = 16, Top = 54, Width = 368, Height = 24, Text = Idioma.t("Escribe una ciudad y pulsa Intro", "Type a city and press Enter") };
        var lista = new ListBox { Left = 16, Top = 82, Width = 368, Height = 230, BackColor = Color.FromArgb(27, 34, 87), ForeColor = f.ForeColor, BorderStyle = BorderStyle.None, IntegralHeight = false };
        f.Controls.AddRange([caja, ve, dice, lista]);
        List<(string rotulo, Lugar lugar)> r = [];
        Lugar elegido = null;
        async void Busca()
        {
            string q = caja.Text.Trim();
            if (q.Length < 2) return;
            dice.Text = Idioma.t("Buscando…", "Searching…"); ve.Enabled = false;
            try { r = await Meteo.Busca(q); } catch (Exception) { r = null; }
            if (f.IsDisposed) return;
            ve.Enabled = true; lista.Items.Clear();
            if (r == null) { dice.Text = Idioma.t("No he podido buscar. Mira la conexión.", "Could not search. Check your connection."); return; }
            foreach (var x in r) lista.Items.Add(x.rotulo);
            dice.Text = r.Count == 0 ? Idioma.t("No la encuentro", "Nothing found") : Idioma.t("Haz doble clic en la tuya", "Double-click yours");
            if (r.Count > 0) { lista.SelectedIndex = 0; lista.Focus(); }
        }
        void Elige() { if (lista.SelectedIndex >= 0) { elegido = r[lista.SelectedIndex].lugar; f.Close(); } }
        ve.Click += (_, _) => Busca();
        caja.KeyDown += (_, e) => { if (e.KeyCode == Keys.Enter) { e.SuppressKeyPress = true; Busca(); } };
        lista.DoubleClick += (_, _) => Elige();
        lista.KeyDown += (_, e) => { if (e.KeyCode == Keys.Enter) Elige(); };
        f.ShowDialog();
        return elegido;
    }

    /// <summary>Devuelve false si se cierra sin cambiar nada; fecha null es quitarla.</summary>
    internal static bool Viaje(ref DateTime? fecha)
    {
        using var f = Marco("Orilla+ · " + Idioma.t("Viaje a Japón: ", "Trip to Japan: ").TrimEnd(' ', ':'), 300, 110);
        var dia = new DateTimePicker { Left = 16, Top = 16, Width = 268, Format = DateTimePickerFormat.Long, Value = fecha ?? DateTime.Today };
        var si = Boton(Idioma.t("Guardar", "Save"), f); si.SetBounds(16, 60, 130, 32); si.DialogResult = DialogResult.OK;
        var no = Boton(Idioma.t("Quitar", "Remove"), f); no.SetBounds(154, 60, 130, 32); no.DialogResult = DialogResult.Abort;
        f.Controls.AddRange([dia, si, no]);
        var r = f.ShowDialog();
        if (r == DialogResult.OK) fecha = dia.Value.Date;
        if (r == DialogResult.Abort) fecha = null;
        return r is DialogResult.OK or DialogResult.Abort;
    }
}
