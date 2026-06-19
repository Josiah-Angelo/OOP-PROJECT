Add-Type -AssemblyName System.Drawing
$img = [System.Drawing.Image]::FromFile("src\main\resources\com\example\userprototype\icons\logo.png")
$bitmap = New-Object System.Drawing.Bitmap(256, 256)
$g = [System.Drawing.Graphics]::FromImage($bitmap)
$g.SmoothingMode = [System.Drawing.Drawing2D.SmoothingMode]::AntiAlias
$g.Clear([System.Drawing.Color]::Transparent)

$path = New-Object System.Drawing.Drawing2D.GraphicsPath
$radius = 60
$rect = New-Object System.Drawing.Rectangle(0, 0, 256, 256)
$path.AddArc($rect.X, $rect.Y, $radius, $radius, 180, 90)
$path.AddArc($rect.Right - $radius, $rect.Y, $radius, $radius, 270, 90)
$path.AddArc($rect.Right - $radius, $rect.Bottom - $radius, $radius, $radius, 0, 90)
$path.AddArc($rect.X, $rect.Bottom - $radius, $radius, $radius, 90, 90)
$path.CloseFigure()

$brush = New-Object System.Drawing.SolidBrush([System.Drawing.Color]::White)
$g.FillPath($brush, $path)

$g.DrawImage($img, 32, 32, 192, 192)

$bitmap.Save("temp_icon.png", [System.Drawing.Imaging.ImageFormat]::Png)

$brush.Dispose()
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
