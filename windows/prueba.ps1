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
$b = New-Object Drawing.Bitmap 640, 480
[Drawing.Graphics]::FromImage($b).CopyFromScreen(0, 0, 0, 0, $b.Size)
$b.Save("$pwd\pantalla.png")
Muestra "pantalla" pantalla.png
Get-ChildItem "$env:APPDATA\OrillaPlus" | Select-Object Name, Length
$p.Kill()
