#!/bin/sh
# Compila e executa o DeliveryFacil fora do Eclipse (requer JDK 8 ou superior).
cd "$(dirname "$0")" || exit 1
mkdir -p bin
javac -encoding UTF-8 -d bin $(find src -name "*.java") || exit 1
java -Dfile.encoding=UTF-8 -cp bin deliveryfacil.app.Main
