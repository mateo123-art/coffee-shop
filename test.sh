#!/bin/sh
# Compiles the model and runs the rule tests.   Use:  ./test.sh
cd "$(dirname "$0")"
# Own folder (out-test), so testing does not disturb the app while it is open.
rm -rf out-test
javac -d out-test src/model/*.java src/data/*.java src/test/*.java && java -cp out-test test.ModelTest
