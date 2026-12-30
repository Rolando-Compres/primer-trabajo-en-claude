@echo off
REM Compila y ejecuta la aplicación en Windows (requiere JDK 11 o superior)
if exist bin rmdir /s /q bin
mkdir bin
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -d bin @fuentes.txt
del fuentes.txt
java -cp bin biblioteca.app.Main
