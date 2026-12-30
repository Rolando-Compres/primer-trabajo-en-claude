@echo off
chcp 65001 > nul
if exist bin rmdir /s /q bin
mkdir bin
dir /s /b src\*.java > fuentes.txt
javac -encoding UTF-8 -d bin @fuentes.txt
del fuentes.txt
java -cp bin matrix.app.MatrixElegido
pause
