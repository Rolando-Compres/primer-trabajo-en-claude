#!/bin/sh
# Compila y ejecuta la aplicación en Linux/macOS (requiere JDK 11 o superior)
rm -rf bin && mkdir bin
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin biblioteca.app.Main
