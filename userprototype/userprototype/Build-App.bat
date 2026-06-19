@echo off
echo ========================================================
echo Building Sprout Executable Application...
echo ========================================================

REM Set JAVA_HOME explicitly
set JAVA_HOME=C:\Program Files\Java\jdk-24

echo [1/3] Cleaning previous builds...
call .\mvnw.cmd clean

echo [2/3] Compiling and packaging Application...
call .\mvnw.cmd package

echo [3/3] Generating Standalone Portable App...
if exist "out\Sprout" rmdir /s /q "out\Sprout"
"%JAVA_HOME%\bin\jpackage" --type app-image --input target --name Sprout --main-jar prototype1-1.0-SNAPSHOT-shaded.jar --main-class com.example.userprototype.Launcher --dest out --icon leaflogo.ico

echo ========================================================
echo SUCCESS! Your app is ready in the "out\Sprout" folder.
echo ========================================================
echo To share your app:
echo 1. Right-click the "out\Sprout" folder.
echo 2. Click "Compress to ZIP file".
echo 3. Send that ZIP file to your friends!
echo.
echo They just need to extract the ZIP and double-click Sprout.exe.
echo No Java installation required!
echo ========================================================
pause
