@echo off
set "JAVA_HOME=C:\Users\Gelosan\.jdks\openjdk-26.0.1"
cd /d "%~dp0"
call mvnw.cmd javafx:run
