Add-Type -AssemblyName System.Drawing
$img = [System.Drawing.Image]::FromFile("src\main\resources\com\example\userprototype\icons\leaflogo.png")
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

$iconHandle = $bitmap.GetHicon()
$icon = [System.Drawing.Icon]::FromHandle($iconHandle)
$fs = [System.IO.File]::Create("leaflogo.ico")
$icon.Save($fs)
$fs.Close()
$brush.Dispose()
$g.Dispose()
$bitmap.Dispose()
$img.Dispose()
