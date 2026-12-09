@echo off
rem Compiles the app and starts it (Windows).   Use:  run.bat
rem Does the same as run.sh. -encoding UTF-8 keeps letters like e with an accent correct.
cd /d "%~dp0"
javac -encoding UTF-8 -d out src\model\*.java src\data\*.java src\ui\*.java
if errorlevel 1 goto failed
java -cp out ui.CoffeeShopApp
goto end
:failed
echo Compiling failed. Is Java 17 or newer installed? Try: java -version
pause
:end
