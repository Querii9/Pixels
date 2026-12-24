using System.Text.Json;
using Microsoft.Win32;

namespace OrillaPlus;

sealed class Lugar
{
    public string Nombre { get; set; }
    public double Lat { get; set; }
    public double Lon { get; set; }
}

/// <summary>Lo que se recuerda entre arranques, en %APPDATA%\OrillaPlus.</summary>
sealed class Ajustes
{
    public const int TEMA_SOLO = 0, TEMA_NO = 1, TEMA_NAVIDAD = 2, TEMA_JAPON = 3, TEMA_TOKIO = 4, TEMA_OSAKA = 5, TEMA_CALDES = 6;

    public List<Lugar> Lugares { get; set; } = new();
    public int Visto { get; set; }
    public int X { get; set; } = int.MinValue;
    public int Y { get; set; }
    public int Ancho { get; set; } = 390;
    public int Alto { get; set; } = 410;
    public bool Encima { get; set; }
    public string Idioma { get; set; } = "ca";
    public int Tema { get; set; }
    public DateTime? Viaje { get; set; }

    internal static readonly string Carpeta = Path.Combine(Environment.GetFolderPath(Environment.SpecialFolder.ApplicationData), "OrillaPlus");
    static string Fichero => Path.Combine(Carpeta, "ajustes.json");

    internal static Ajustes Lee()
    {
        try { return JsonSerializer.Deserialize<Ajustes>(File.ReadAllText(Fichero)) ?? new(); }
        catch (Exception e) when (e is IOException or JsonException or UnauthorizedAccessException) { return new(); }
    }
    internal void Guarda()
    {
        try
        {
            Directory.CreateDirectory(Carpeta);
            // Primero a un lado: si se va la luz a medias, se conserva lo anterior
            File.WriteAllText(Fichero + ".nuevo", JsonSerializer.Serialize(this, new JsonSerializerOptions { WriteIndented = true }));
            File.Move(Fichero + ".nuevo", Fichero, true);
        }
        catch (Exception e) when (e is IOException or UnauthorizedAccessException) { }
    }

    internal Lugar Actual => Lugares.Count == 0 ? null : Lugares[System.Math.Clamp(Visto, 0, Lugares.Count - 1)];

    const string RUN = @"Software\Microsoft\Windows\CurrentVersion\Run";
    internal static bool ConWindows
    {
        get { using var k = Registry.CurrentUser.OpenSubKey(RUN); return k?.GetValue("OrillaPlus") != null; }
        set
        {
            using var k = Registry.CurrentUser.CreateSubKey(RUN);
            if (value) k.SetValue("OrillaPlus", "\"" + Environment.ProcessPath + "\""); else k.DeleteValue("OrillaPlus", false);
        }
    }
}
