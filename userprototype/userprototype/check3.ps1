Add-Type -AssemblyName System.Drawing
$img = [System.Drawing.Image]::FromFile("src\main\resources\com\example\userprototype\icons\LOADINGLOGO_transparent.png")
Write-Host "LOADINGLOGO dimensions:" $img.Width "x" $img.Height
$img.Dispose()
