#!/bin/bash
# One command (RNFS-01): regenerate lexer and parser from spec/ (fails on any CUP conflict), compile, run unit and integration tests.
cd "$(dirname "$0")" || exit 1
set -e
./generate.sh
./mvnw -B verify
