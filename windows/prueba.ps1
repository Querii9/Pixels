# Arranca la app con una ciudad puesta, le hace una foto a la pantalla y deja las imágenes en el registro, en base64
$ErrorActionPreference = "Stop"
Add-Type -AssemblyName System.Drawing, System.Windows.Forms
function Muestra($n, $f) { Write-Host "INICIO $n"; [Convert]::ToBase64String([IO.File]::ReadAllBytes($f)) -split '(.{4000})' | Where-Object { $_ } | ForEach-Object { Write-Host $_ }; Write-Host "FIN $n" }
Get-Item salida/OrillaPlus.exe | Select-Object Length
Start-Process salida/OrillaPlus.exe -ArgumentList "--prova", "$pwd\foto" -Wait
Muestra "prova" foto/prova.png
New-Item -Force -ItemType Directory "$env:APPDATA\OrillaPlus" | Out-Null
'{"Lugares":[{"Nombre":"Tokio","Lat":35.69,"Lon":139.69}],"X":40,"Y":40,"Ancho":390,"Alto":410}' | Set-Content "$env:APPDATA\OrillaPlus\ajustes.json"
$p = Start-Process salida/OrillaPlus.exe -PassThru
Start-Sleep 15
$p.Refresh()
if ($p.HasExited) { Get-WinEvent -LogName Application -MaxEvents 8 | Format-List TimeCreated, ProviderName, Message; throw "La app se ha cerrado: $($p.ExitCode)" }
$c0 = $p.TotalProcessorTime.TotalMilliseconds; Start-Sleep 10; $p.Refresh()
"CPU en reposo: {0:N2} % de un nucleo; memoria: {1:N0} MB" -f (($p.TotalProcessorTime.TotalMilliseconds - $c0) / 100), ($p.WorkingSet64 / 1MB)
# Con Windows + D tiene que seguir a la vista; luego, el ratón
Add-Type @"
using System; using System.Runtime.InteropServices;
public static class Raton {
  [DllImport("user32.dll")] public static extern bool SetCursorPos(int x, int y);
  [DllImport("user32.dll")] public static extern void mouse_event(uint f, int x, int y, uint d, IntPtr e);
  public static void Toca(int x, int y, bool dcha) { SetCursorPos(x, y); System.Threading.Thread.Sleep(150); mouse_event(dcha ? 8u : 2u, 0, 0, 0, IntPtr.Zero); System.Threading.Thread.Sleep(60); mouse_event(dcha ? 16u : 4u, 0, 0, 0, IntPtr.Zero); }
  public static void Arrastra(int x, int y, int a, int b) { SetCursorPos(x, y); System.Threading.Thread.Sleep(150); mouse_event(2, 0, 0, 0, IntPtr.Zero); for (int i = 1; i <= 20; i++) { SetCursorPos(x + (a - x) * i / 20, y + (b - y) * i / 20); System.Threading.Thread.Sleep(25); } mouse_event(4, 0, 0, 0, IntPtr.Zero); }
}
"@
$todo = New-Object Drawing.Bitmap 1400, 960
$g = [Drawing.Graphics]::FromImage($todo)
function Foto($x, $y) { $g.CopyFromScreen(0, 0, $x, $y, (New-Object Drawing.Size 700, 480)) }
(New-Object -ComObject Shell.Application).ToggleDesktop(); Start-Sleep 3
Foto 0 0
[Raton]::Toca(200, 310, $false); Start-Sleep -Milliseconds 350; Foto 700 0     # el cruce: pasan los coches
Start-Sleep 2
[Raton]::Arrastra(150, 130, 290, 150); Start-Sleep 1                             # se mueve cogiéndola por el cielo
[Raton]::SetCursorPos(260, 420) | Out-Null; Start-Sleep 1; Foto 0 480            # encima de una hora
[Raton]::Toca(300, 200, $true); Start-Sleep 1; Foto 700 480                      # menú
$todo.Save("$pwd\pantalla.png")
Muestra "pantalla" pantalla.png
Get-ChildItem "$env:APPDATA\OrillaPlus" | ForEach-Object { "fichero $($_.Name) $($_.Length)" }
Get-Content "$env:APPDATA\OrillaPlus\ajustes.json" | Select-String '"[XY]"' | ForEach-Object { "ajustes $_" }
$p.Refresh(); if ($p.HasExited) { throw "Se ha cerrado al usarla" }
$p.Kill()
