grammar LogicDsl;

program     : problem EOF ;
problem     : 'problem' ID '{' statement* '}' ;

statement
    : paramDecl
    | varDecl
    | givenDecl
    | constraintDecl
    | solveStmt
    ;

paramDecl       : 'param' ID '=' INT ';' ;
varDecl         : 'var' ID arraySpec? 'in' range ';' ;
arraySpec       : '[' range (',' range)* ']' ;
range           : INT '..' INT ;

givenDecl       : 'given' ref '=' expr ';' ;
constraintDecl  : 'constraint' expr ';' ;
solveStmt       : 'solve' ';' ;

ref             : ID '[' expr (',' expr)* ']' ;
expr
    : INT                                          # intExpr
    | ref                                          # refExpr
    | ID                                           # idExpr
    | '(' expr ')'                                 # parenExpr
    | 'allDifferent' '(' ID ')'                    # allDifferentExpr
    | expr op=('*'|'/') expr                       # mulDivExpr
    | expr op=('+'|'-') expr                       # addSubExpr
    | expr op=('=='|'!='|'<'|'<='|'>'|'>=') expr   # compareExpr
    ;

ID  : [a-zA-Z_][a-zA-Z_0-9]* ;
INT : [0-9]+ ;
WS  : [ \t\r\n]+ -> skip ;
LINE_COMMENT : '//' ~[\r\n]* -> skip ;