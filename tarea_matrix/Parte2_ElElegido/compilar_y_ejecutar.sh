#!/bin/sh
rm -rf bin && mkdir bin
javac -encoding UTF-8 -d bin $(find src -name "*.java")
java -cp bin matrix.app.MatrixElegido
