Add-Type -AssemblyName System.Drawing
$img = [System.Drawing.Image]::FromFile("src\main\resources\com\example\userprototype\icons\IMAGEDASH.png")
Write-Host "IMAGEDASH dimensions:" $img.Width "x" $img.Height
$img.Dispose()
