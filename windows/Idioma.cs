using System.Globalization;

namespace OrillaPlus;

/// <summary>Los textos van en castellano en el código; el catalán sale de la misma lista que en Android.</summary>
static class Idioma
{
    /// <summary>ca, es, en, o vacío para seguir a Windows.</summary>
    internal static string elegido = "ca";
    static string Usa => elegido.Length > 0 ? elegido : CultureInfo.CurrentUICulture.TwoLetterISOLanguageName;
    internal static bool ca() => Usa == "ca";
    internal static bool es() => Usa is "es" or "gl" or "eu" or "ast";
    internal static string t(string es, string en) => ca() ? (CatalanPC.T.TryGetValue(es, out var pc) ? pc : Catalan.T.GetValueOrDefault(es, es)) : Idioma.es() ? es : en;
}

/// <summary>Textos que solo tiene la app de Windows.</summary>
static class CatalanPC
{
    internal static readonly Dictionary<string, string> T = new()
    {
        ["Elige una ciudad"] = "Tria una ciutat",
        ["Sin conexión"] = "Sense connexió",
        ["Añadir una ciudad…"] = "Afegeix una ciutat…",
        ["Quitar «"] = "Treu «",
        ["Ciudad"] = "Ciutat",
        ["Tema"] = "Tema",
        ["Automático"] = "Automàtic",
        ["Ninguno"] = "Cap",
        ["Japón (Fuji)"] = "Japó (Fuji)",
        ["Tokio (Shibuya)"] = "Tòquio (Shibuya)",
        ["Osaka (Dotonbori)"] = "Osaka (Dotonbori)",
        ["Fecha del viaje a Japón…"] = "Data del viatge al Japó…",
        ["Tamaño"] = "Mida",
        ["Pequeño"] = "Petita",
        ["Mediano"] = "Mitjana",
        ["Grande"] = "Gran",
        ["Panorámico"] = "Panoràmica",
        ["Siempre visible"] = "Sempre visible",
        ["Arrancar con Windows"] = "Engega amb Windows",
        ["Actualizar el tiempo"] = "Actualitza el temps",
        ["Salir"] = "Surt",
        ["Buscar"] = "Busca",
        ["Escribe una ciudad y pulsa Intro"] = "Escriu una ciutat i prem Retorn",
        ["Haz doble clic en la tuya"] = "Fes doble clic a la teva",
        ["No la encuentro"] = "No la trobo",
        ["Buscando…"] = "Buscant…",
        ["Guardar"] = "Desa",
        ["Quitar"] = "Treu",
    };
}
