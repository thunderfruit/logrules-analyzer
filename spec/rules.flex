/*
 * rules.flex - lexer for the LogRules rule language (RFS-01).
 *
 * Example input:
 *   rule R1: uri contains "union select" nocase msg "Textual match";
 *
 * Symbols carry line (left) and column (right), both 1-based. Illegal characters do not stop the lexer:
 * they are collected in {@code errors} with their position and skipped.
 */
package logrules.lexer;

import java.util.ArrayList;
import java.util.List;
import java_cup.runtime.Symbol;
import logrules.ast.Diagnostic;
import logrules.parser.RulesSym;

%%

%class RulesLexer
%public
%unicode
%cupsym RulesSym
%cup
%line
%column

%{
  public final List<Diagnostic> errors = new ArrayList<>();

  private Symbol symbol(int type) {
    return new Symbol(type, yyline + 1, yycolumn + 1);
  }

  private Symbol symbol(int type, Object value) {
    return new Symbol(type, yyline + 1, yycolumn + 1, value);
  }

  private static String unescape(String quoted) {
    String body = quoted.substring(1, quoted.length() - 1);
    StringBuilder sb = new StringBuilder();
    for (int i = 0; i < body.length(); i++) {
      char c = body.charAt(i);
      if (c == '\\' && i + 1 < body.length()) {
        sb.append(body.charAt(++i));
      } else {
        sb.append(c);
      }
    }
    return sb.toString();
  }
%}

NUMBER  = [0-9]+
IDENT   = [a-zA-Z_][a-zA-Z0-9_]*
STRING  = \" ( [^\"\\\r\n] | \\ [^\r\n] )* \"

%%

"rule"     { return symbol(RulesSym.RULE); }
"nocase"   { return symbol(RulesSym.NOCASE); }
"msg"      { return symbol(RulesSym.MSG); }
":"        { return symbol(RulesSym.COLON); }
";"        { return symbol(RulesSym.SEMI); }

{NUMBER}  { return symbol(RulesSym.NUMBER, yytext()); }
{STRING}  { return symbol(RulesSym.STRING, unescape(yytext())); }
{IDENT}   { return symbol(RulesSym.IDENT, yytext()); }

"#" [^\r\n]*   { /* comment */ }
[ \t\r\n\f]+   { }

\"         { errors.add(new Diagnostic(yyline + 1, yycolumn + 1, "unterminated string")); }
[^]        { errors.add(new Diagnostic(yyline + 1, yycolumn + 1, "illegal character '" + yytext() + "'")); }
