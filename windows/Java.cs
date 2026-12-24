namespace OrillaPlus;

/// <summary>Las cuentas de Java que usa el dibujo, con sus nombres y su manera de redondear.</summary>
static class Math
{
    public const double PI = System.Math.PI;
    public static int max(int a, int b) => a > b ? a : b;
    public static float max(float a, float b) => a > b ? a : b;
    public static double max(double a, double b) => a > b ? a : b;
    public static int min(int a, int b) => a < b ? a : b;
    public static float min(float a, float b) => a < b ? a : b;
    public static double min(double a, double b) => a < b ? a : b;
    public static int abs(int a) => a < 0 ? -a : a;
    public static float abs(float a) => System.Math.Abs(a);
    public static double abs(double a) => System.Math.Abs(a);
    public static int round(float a) => (int)System.Math.Floor(a + .5);
    public static long round(double a) => (long)System.Math.Floor(a + .5);
    public static double floor(double a) => System.Math.Floor(a);
    public static double sqrt(double a) => System.Math.Sqrt(a);
    public static double pow(double a, double b) => System.Math.Pow(a, b);
    public static double exp(double a) => System.Math.Exp(a);
    public static double log(double a) => System.Math.Log(a);
    public static double sin(double a) => System.Math.Sin(a);
    public static double cos(double a) => System.Math.Cos(a);
    public static double tan(double a) => System.Math.Tan(a);
    public static double asin(double a) => System.Math.Asin(a);
    public static double atan2(double a, double b) => System.Math.Atan2(a, b);
    public static double hypot(double a, double b) => System.Math.Sqrt(a * a + b * b);
    public static double toRadians(double a) => a / 180 * System.Math.PI;
    public static double toDegrees(double a) => a * 180 / System.Math.PI;
    public static float signum(float a) => System.Math.Sign(a);
    public static int floorMod(int a, int b) => (a % b + b) % b;
}

static class Arrays
{
    public static void fill(int[] a, int v) => Array.Fill(a, v);
    public static void fill(float[] a, float v) => Array.Fill(a, v);
    public static void fill(sbyte[] a, sbyte v) => Array.Fill(a, v);
    public static int[] copyOf(int[] a, int n) { var r = new int[n]; Array.Copy(a, r, System.Math.Min(n, a.Length)); return r; }
}
