#!/bin/sh
# Compila y ejecuta la Agenda Electronica en Linux/macOS (requiere JDK 11 o superior)
rm -rf bin && mkdir bin
javac -encoding UTF-8 -cp lib/sqlite-jdbc-3.41.2.2.jar -d bin $(find src -name "*.java")
java -cp "bin:lib/sqlite-jdbc-3.41.2.2.jar" agenda.app.Main
