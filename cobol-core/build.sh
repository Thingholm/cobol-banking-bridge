#! /bin/bash
set -e
mkdir -p bin
cobc -x src/interest-calc.cob -o bin/interest-calc
cobc -x src/transaction-engine.cob -o bin/transaction-engine
cobc -x src/account-statement.cob -o bin/account-statement
echo "Build successful."