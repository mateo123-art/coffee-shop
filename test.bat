@echo off
rem Compiles the model and runs the rule tests (Windows).   Use:  test.bat
rem Does the same as test.sh.
cd /d "%~dp0"
if exist out-test rmdir /s /q out-test
javac -encoding UTF-8 -d out-test src\model\*.java src\data\*.java src\test\*.java
if errorlevel 1 goto end
java -cp out-test test.ModelTest
:end
