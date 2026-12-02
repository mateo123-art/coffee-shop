#!/bin/sh
# Compiles the model and runs the rule tests.   Use:  ./test.sh
cd "$(dirname "$0")"
rm -rf out
javac -d out src/model/*.java src/data/*.java src/test/*.java && java -cp out test.ModelTest
