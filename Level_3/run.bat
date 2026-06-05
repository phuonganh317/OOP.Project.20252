@echo off
echo ==============================================
echo       SHADOW SHOOTER - STARTING GAME...
echo ==============================================
echo.

if not exist "maven\apache-maven-3.9.6\bin\mvn.cmd" goto download
goto run

:download
echo [!] Khong tim thay Maven, dang tien hanh tai xuong...
powershell -Command "Invoke-WebRequest -Uri 'https://archive.apache.org/dist/maven/maven-3/3.9.6/binaries/apache-maven-3.9.6-bin.zip' -OutFile 'maven.zip'"
powershell -Command "Expand-Archive -Path 'maven.zip' -DestinationPath 'maven' -Force"
del maven.zip

:run
echo [i] Dang bien dich va khoi dong game, vui long doi giay lat...
call maven\apache-maven-3.9.6\bin\mvn.cmd clean compile exec:java -Dexec.mainClass="application.DesktopLauncher"

pause
