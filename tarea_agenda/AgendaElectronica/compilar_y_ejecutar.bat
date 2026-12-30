@echo off
REM Compila y ejecuta la Agenda Electronica en Windows (requiere JDK 11 o superior)
if exist bin rmdir /s /q bin
mkdir bin
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -cp lib\sqlite-jdbc-3.41.2.2.jar -d bin @fuentes.txt
del fuentes.txt
java -cp "bin;lib\sqlite-jdbc-3.41.2.2.jar" agenda.app.Main
pause
