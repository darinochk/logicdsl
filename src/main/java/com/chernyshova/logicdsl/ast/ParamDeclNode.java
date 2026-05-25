package com.chernyshova.logicdsl.ast;

public class ParamDeclNode extends StatementNode {
    private final String name;
    private final int value;

    public ParamDeclNode(String name, int value) {
        this.name = name;
        this.value = value;
    }

    public String getName() {
        return name;
    }

    public int getValue() {
        return value;
    }
}