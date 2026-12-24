using System.Globalization;
using System.Text.Json;

namespace OrillaPlus;

/// <summary>Lo que se enseña en un momento dado.</summary>
sealed class Foto
{
    public readonly Escena.Estado Estado = new();
    public string Lugar = "", Texto = "", Reloj = "";
}

/// <summary>La previsión de Open-Meteo para un sitio. Hace lo mismo que Tiempo.java en Android.</summary>
sealed class Meteo
{
    const long MINUTO = 60_000, HORA = 60 * MINUTO;
    static readonly HttpClient red = new() { Timeout = TimeSpan.FromSeconds(12) };

    readonly double lat, lon, yaGrados;
    readonly long yaCuando;
    readonly int yaCodigo;
    readonly TimeZoneInfo zona;
    readonly long[] th, tdia, sale, pone;
    readonly double[] grados, codigos;
    readonly int[][] pos;
    internal readonly long Bajado;

    static string Num(double g) => g.ToString("0.00", CultureInfo.InvariantCulture);
    static string Guardado(Lugar l) => Path.Combine(Ajustes.Carpeta, $"tiempo_{Num(l.Lat)}_{Num(l.Lon)}.json");
    internal static long Ahora => DateTimeOffset.UtcNow.ToUnixTimeMilliseconds();

    internal static async Task<Meteo> Baja(Lugar l)
    {
        string t = await red.GetStringAsync("https://api.open-meteo.com/v1/forecast?latitude=" + Num(l.Lat) + "&longitude=" + Num(l.Lon)
            + "&current=temperature_2m,weather_code&hourly=temperature_2m,weather_code&daily=sunrise,sunset"
            + "&timezone=auto&timeformat=unixtime&past_days=1&forecast_days=3");
        var m = new Meteo(t, l, Ahora);
        try { Directory.CreateDirectory(Ajustes.Carpeta); await File.WriteAllTextAsync(Guardado(l), t); } catch (IOException) { }
        return m;
    }
    /// <summary>Lo último que se bajó, para enseñar algo mientras no hay red.</summary>
    internal static Meteo Anterior(Lugar l)
    {
        try { string f = Guardado(l); return new Meteo(File.ReadAllText(f), l, new DateTimeOffset(File.GetLastWriteTimeUtc(f)).ToUnixTimeMilliseconds()); }
        catch (Exception) { return null; }
    }
    internal static async Task<List<(string rotulo, Lugar lugar)>> Busca(string q)
    {
        string t = await red.GetStringAsync("https://geocoding-api.open-meteo.com/v1/search?count=8&language=" + (Idioma.ca() || Idioma.es() ? "es" : "en") + "&name=" + Uri.EscapeDataString(q));
        var r = new List<(string, Lugar)>();
        using var d = JsonDocument.Parse(t);
        if (!d.RootElement.TryGetProperty("results", out var lista)) return r;
        foreach (var o in lista.EnumerateArray())
        {
            string S(string k) => o.TryGetProperty(k, out var v) ? v.GetString() ?? "" : "";
            string z = S("admin1"), p = S("country");
            r.Add((S("name") + (z == "" ? "" : ", " + z) + (p == "" ? "" : " (" + p + ")"),
                new Lugar { Nombre = S("name"), Lat = o.GetProperty("latitude").GetDouble(), Lon = o.GetProperty("longitude").GetDouble() }));
        }
        return r;
    }

    internal Meteo(string json, Lugar l, long bajado)
    {
        Bajado = bajado; lat = l.Lat; lon = l.Lon;
        using var d = JsonDocument.Parse(json);
        var o = d.RootElement;
        static double N(JsonElement x) => x.ValueKind == JsonValueKind.Number ? x.GetDouble() : double.NaN;
        static double[] Ns(JsonElement x) => x.EnumerateArray().Select(N).ToArray();
        static long[] Ms(JsonElement x) => x.EnumerateArray().Select(v => v.ValueKind == JsonValueKind.Number ? v.GetInt64() * 1000 : 0).ToArray();
        zona = TimeZoneInfo.FindSystemTimeZoneById(o.GetProperty("timezone").GetString());
        var h = o.GetProperty("hourly"); var s = o.GetProperty("daily");
        th = Ms(h.GetProperty("time")); grados = Ns(h.GetProperty("temperature_2m")); codigos = Ns(h.GetProperty("weather_code"));
        tdia = Ms(s.GetProperty("time")); sale = Ms(s.GetProperty("sunrise")); pone = Ms(s.GetProperty("sunset"));
        yaGrados = double.NaN;
        if (o.TryGetProperty("current", out var ya))
        {
            yaCuando = ya.GetProperty("time").GetInt64() * 1000;
            yaGrados = N(ya.GetProperty("temperature_2m"));
            double c = N(ya.GetProperty("weather_code"));
            if (double.IsNaN(c)) yaGrados = double.NaN; else yaCodigo = (int)c;
        }
        pos = new int[tdia.Length][];
        for (int i = 0; i < pos.Length; i++)
        {
            // Por su hora de reloj, así el cambio de hora no descoloca las barras
            var r = Enumerable.Repeat(-1, 24).ToArray();
            for (int k = 0; k < th.Length; k++)
                if (th[k] >= Inicio(i) && th[k] < Inicio(i + 1) && !double.IsNaN(grados[k]) && !double.IsNaN(codigos[k])) r[Local(th[k]).Hour] = k;
            for (int k = 1; k < 24; k++) if (r[k] < 0) r[k] = r[k - 1];
            for (int k = 22; k >= 0; k--) if (r[k] < 0) r[k] = r[k + 1];
            pos[i] = r[0] < 0 ? null : r;
        }
    }
    DateTimeOffset Local(long ms) => TimeZoneInfo.ConvertTime(DateTimeOffset.FromUnixTimeMilliseconds(ms), zona);
    long Inicio(int d) => d < tdia.Length ? tdia[d] : tdia[^1] + 24 * HORA;
    int Dia(long ms)
    {
        for (int d = 0; d < tdia.Length; d++) if (ms >= Inicio(d) && ms < Inicio(d + 1)) return pos[d] != null ? d : -1;
        return -1;
    }
    string Reloj(long ms) { var c = Local(ms); return $"{c.Hour}:{c.Minute:00}"; }

    internal static Foto SinDatos(string lugar, bool fallo)
    {
        var f = new Foto { Lugar = lugar };
        int h = DateTime.Now.Hour;
        f.Estado.hayDatos = false; f.Estado.hora = h;
        f.Estado.momento = h < 7 || h > 20 ? Escena.NOCHE : h < 12 ? Escena.MANANA : Escena.DIA;
        f.Texto = fallo ? Idioma.t("Sin conexión", "Offline") : Idioma.t("Buscando el tiempo…", "Getting the weather…");
        return f;
    }

    /// <summary>El paisaje de ahora o, con hora de 0 a 23, el de esa hora de hoy.</summary>
    internal Foto Mira(string lugar, int hora, Ajustes a)
    {
        long ahora = Ahora;
        int dia = Dia(ahora);
        if (dia < 0) return SinDatos(lugar, true);
        var f = new Foto { Lugar = lugar };
        var e = f.Estado;
        var reloj = Local(ahora);
        int min = hora < 0 ? reloj.Hour * 60 + reloj.Minute : hora * 60, h = min / 60, i = pos[dia][h];
        e.temps = new float[24]; e.moja = new bool[24];
        for (int k = 0; k < 24; k++) { e.temps[k] = (float)grados[pos[dia][k]]; e.moja[k] = codigos[pos[dia][k]] >= 51; }
        e.hora = h; e.ahora = reloj.Hour;
        f.Reloj = h + ":00";
        long momento = hora < 0 ? ahora : th[i];
        int codigo = (int)codigos[i];
        double g = grados[i];
        if (i + 1 < grados.Length && !double.IsNaN(grados[i + 1])) g += (grados[i + 1] - g) * (min % 60) / 60.0;
        if (hora < 0 && !double.IsNaN(yaGrados) && System.Math.Abs(ahora - yaCuando) < HORA) { g = yaGrados; codigo = yaCodigo; }
        e.grados = (int)Math.round(g);
        e.cielo = Escena.cieloDe(codigo);
        e.fase = Astro.fase(momento);
        Tematiza(e, a, reloj.Date);
        long s = sale[dia], q = pone[dia];
        MomentoDelDia(e, momento, s, q, dia > 0 ? pone[dia - 1] : q - 24 * HORA, dia + 1 < sale.Length ? sale[dia + 1] : s + 24 * HORA);
        f.Texto = Nombre(codigo, e.momento == Escena.NOCHE);
        if (e.cielo < Escena.CUBIERTO)
        {
            if (e.momento == Escena.ALBA) f.Texto = Idioma.t("Amanece ", "Sunrise ") + Reloj(s);
            if (e.momento == Escena.OCASO) f.Texto = Idioma.t("Puesta ", "Sunset ") + Reloj(q);
        }
        if (ahora - Bajado > 3 * HORA) f.Texto += Idioma.t(" · datos de hace ", " · data age: ") + (ahora - Bajado) / HORA + " h";
        return f;
    }

    void Tematiza(Escena.Estado e, Ajustes a, DateTime hoy)
    {
        int aqui = Tema.japon(lat, lon);
        e.tema = a.Tema switch
        {
            Ajustes.TEMA_NO => Tema.NINGUNO, Ajustes.TEMA_NAVIDAD => Tema.NAVIDAD, Ajustes.TEMA_JAPON => Tema.JAPON,
            Ajustes.TEMA_TOKIO => Tema.TOKIO, Ajustes.TEMA_OSAKA => Tema.OSAKA, Ajustes.TEMA_CALDES => Tema.CALDES, _ => Tema.solo(lat, lon, hoy.Month, hoy.Day)
        };
        e.navidad = a.Tema != Ajustes.TEMA_NO && Tema.navidad(hoy.Month, hoy.Day);
        e.reyes = a.Tema != Ajustes.TEMA_NO && Tema.reyes(hoy.Month, hoy.Day);
        if (a.Viaje is DateTime v && aqui == Tema.NINGUNO && a.Tema != Ajustes.TEMA_NO)
        {
            int faltan = (v.Date - hoy).Days;
            if (faltan is >= 0 and <= 99) e.faltan = faltan;
        }
    }
    internal static string Cuenta(int faltan) => faltan == 0 ? Idioma.t("¡Hoy, a Japón!", "Off to Japan today!")
        : Idioma.t("Japón: ", "Japan: ") + faltan + (faltan == 1 ? Idioma.t(" día", " day") : Idioma.t(" días", " days"));

    static void MomentoDelDia(Escena.Estado e, long m, long sale, long pone, long poneAyer, long saleManana)
    {
        if (pone <= sale) { e.momento = Escena.DIA; e.recorrido = .5f; return; }
        static float Parte(long m, long a, long b) => Math.max(0f, Math.min(1f, (m - a) / (float)System.Math.Max(1, b - a)));
        long margen = 40 * MINUTO;
        if (m < sale - margen) { e.momento = Escena.NOCHE; e.recorrido = Parte(m, poneAyer, sale); }
        else if (m > pone + margen) { e.momento = Escena.NOCHE; e.recorrido = Parte(m, pone, saleManana); }
        else
        {
            e.recorrido = Parte(m, sale, pone);
            e.momento = m < sale + margen ? Escena.ALBA : m > pone - margen ? Escena.OCASO : e.recorrido < .33f ? Escena.MANANA : Escena.DIA;
        }
    }

    static string Nombre(int c, bool noche) => c switch
    {
        0 => noche ? Idioma.t("Noche despejada", "Clear night") : Idioma.t("Despejado", "Clear"),
        1 => Idioma.t("Casi despejado", "Mostly clear"),
        2 => Idioma.t("Nubes y claros", "Partly cloudy"),
        3 => Idioma.t("Nublado", "Cloudy"),
        45 => Idioma.t("Niebla", "Fog"),
        48 => Idioma.t("Niebla helada", "Freezing fog"),
        51 or 53 or 55 => Idioma.t("Llovizna", "Drizzle"),
        56 or 57 or 66 or 67 => Idioma.t("Lluvia helada", "Freezing rain"),
        61 => Idioma.t("Lluvia débil", "Light rain"),
        63 => Idioma.t("Lluvia", "Rain"),
        65 => Idioma.t("Lluvia fuerte", "Heavy rain"),
        71 => Idioma.t("Nieve débil", "Light snow"),
        73 or 77 => Idioma.t("Nieve", "Snow"),
        75 => Idioma.t("Nieve fuerte", "Heavy snow"),
        80 or 81 => Idioma.t("Chubascos", "Showers"),
        82 => Idioma.t("Chubascos fuertes", "Heavy showers"),
        85 or 86 => Idioma.t("Chubascos de nieve", "Snow showers"),
        95 => Idioma.t("Tormenta", "Storm"),
        96 or 99 => Idioma.t("Tormenta con granizo", "Storm with hail"),
        _ => ""
    };
}
