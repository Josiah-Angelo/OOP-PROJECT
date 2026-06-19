Add-Type -AssemblyName System.Drawing
$img = [System.Drawing.Image]::FromFile("src\main\resources\com\example\userprototype\icons\logo.png")
Write-Host "logo.png dimensions:" $img.Width "x" $img.Height
$img.Dispose()
