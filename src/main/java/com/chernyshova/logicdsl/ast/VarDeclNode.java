package com.chernyshova.logicdsl.ast;

import java.util.List;

public class VarDeclNode extends StatementNode {
    private final String name;
    private final List<String> dimensions;
    private final String domain;

    public VarDeclNode(String name, List<String> dimensions, String domain) {
        this.name = name;
        this.dimensions = dimensions;
        this.domain = domain;
    }

    public String getName() {
        return name;
    }

    public List<String> getDimensions() {
        return dimensions;
    }

    public String getDomain() {
        return domain;
    }
}