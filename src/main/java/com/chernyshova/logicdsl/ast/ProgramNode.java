package com.chernyshova.logicdsl.ast;

import java.util.List;

public class ProgramNode {
    private final String name;
    private final List<StatementNode> statements;

    public ProgramNode(String name, List<StatementNode> statements) {
        this.name = name;
        this.statements = statements;
    }

    public String getName() {
        return name;
    }

    public List<StatementNode> getStatements() {
        return statements;
    }
}