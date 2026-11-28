#!/bin/bash
# Regenerates the lexer, parser and symbol class in src/main/java from spec/. Needs `jflex` and `cup` (Fedora: dnf install jflex java_cup).
# CUP aborts on any conflict (-expect 0), which enforces RNFS-02.
cd "$(dirname "$0")" || exit 1
J=src/main/java/logrules
set -e
cup -expect 0 -package logrules.parser -destdir $J/parser -parser RulesParser -symbols RulesSym spec/rules.cup
jflex --nobak -d $J/lexer spec/rules.flex
