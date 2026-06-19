Add-Type -AssemblyName System.Drawing
$img = [System.Drawing.Image]::FromFile("src\main\resources\com\example\userprototype\icons\APP LOGO (1).png")
$bitmap = New-Object System.Drawing.Bitmap(256, 256)
$g = [System.Drawing.Graphics]::FromImage($bitmap)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$g.Clear([System.Drawing.Color]::Transparent)

# Draw image filling the 256x256 canvas
$g.DrawImage($img, 0, 0, 256, 256)

$bitmap.Save("temp_icon.png", [System.Drawing.Imaging.ImageFormat]::Png)

$g.Dispose()
$bitmap.Dispose()
$img.Dispose()

# Create ICO from PNG
$pngBytes = [System.IO.File]::ReadAllBytes("temp_icon.png")
$pngSize = $pngBytes.Length

$fs = [System.IO.File]::OpenWrite("leaflogo.ico")
$bw = New-Object System.IO.BinaryWriter($fs)

# ICO header
$bw.Write([Int16]0) # Reserved
$bw.Write([Int16]1) # Type (1=ICO)
$bw.Write([Int16]1) # Number of images

# Image directory
$bw.Write([byte]0)  # Width (0=256)
$bw.Write([byte]0)  # Height (0=256)
$bw.Write([byte]0)  # Colors
$bw.Write([byte]0)  # Reserved
$bw.Write([Int16]1) # Color planes
$bw.Write([Int16]32) # BPP
$bw.Write([int]$pngSize) # Size of PNG
$bw.Write([int]22) # Offset

$bw.Write($pngBytes)

$bw.Close()
$fs.Close()
Remove-Item "temp_icon.png"
