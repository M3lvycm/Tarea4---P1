#!/bin/bash
# Compila y ejecuta la Tarea 4 (Mac/Linux). Uso:  ./ejecutar.sh
cd "$(dirname "$0")"
mkdir -p bin
javac -encoding UTF-8 -d bin -cp lib/mysql-connector-j-9.0.0.jar $(find src -name "*.java") || exit 1
cp -R src/imagenes src/sonidos bin/
java -cp "bin:lib/mysql-connector-j-9.0.0.jar" principal.Main
