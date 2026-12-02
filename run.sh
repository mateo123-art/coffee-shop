#!/bin/sh
# Compiles the app and starts it.   Use:  ./run.sh
cd "$(dirname "$0")"
rm -rf out
javac -d out src/model/*.java src/data/*.java src/ui/*.java && java -cp out ui.CoffeeShopApp
