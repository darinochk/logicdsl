package com.chernyshova.logicdsl;

import com.chernyshova.logicdsl.ast.ProgramNode;
import com.chernyshova.logicdsl.ir.ModelIR;
import com.chernyshova.logicdsl.parser.AstBuilder;
import com.chernyshova.logicdsl.semantic.SemanticAnalyzer;
import com.chernyshova.logicdsl.translator.AstToIrTranslator;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TranslatorSmokeTest {

    @Test
    void shouldTranslateSimpleProgramToIr() {
        String source = """
                problem assignment {
                  param n = 3;
                  var x[1..3,1..3] in 0..1;
                  given x[1,1] = 1;
                  constraint x[1,1] + x[1,2] + x[1,3] == 1;
                  solve;
                }
                """;

        LogicDslLexer lexer = new LogicDslLexer(CharStreams.fromString(source));
        LogicDslParser parser = new LogicDslParser(new CommonTokenStream(lexer));

        AstBuilder builder = new AstBuilder();
        ProgramNode program = builder.visitProgram(parser.program());
        new SemanticAnalyzer().analyze(program);

        ModelIR model = new AstToIrTranslator().translate(program);

        assertEquals("assignment", model.getName());
        assertEquals(1, model.getParameters().size());
        assertEquals(1, model.getVariables().size());
        assertEquals(1, model.getGivens().size());
        assertEquals(1, model.getConstraints().size());
        assertEquals(9, model.totalVariableInstances());
    }
}
