package com.chernyshova.logicdsl;

import com.chernyshova.logicdsl.ast.ProgramNode;
import com.chernyshova.logicdsl.parser.AstBuilder;
import com.chernyshova.logicdsl.semantic.SemanticAnalyzer;
import com.chernyshova.logicdsl.semantic.SemanticException;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class SemanticAnalyzerTest {

    @Test
    void shouldPassSemanticAnalysisForValidProgram() {
        String source = """
                problem test {
                  param size = 9;
                  var cell[1..9,1..9] in 1..9;
                  given cell[1,1] = 5;
                  solve;
                }
                """;

        LogicDslLexer lexer = new LogicDslLexer(CharStreams.fromString(source));
        LogicDslParser parser = new LogicDslParser(new CommonTokenStream(lexer));

        AstBuilder builder = new AstBuilder();
        ProgramNode program = builder.visitProgram(parser.program());

        SemanticAnalyzer analyzer = new SemanticAnalyzer();

        assertDoesNotThrow(() -> analyzer.analyze(program));
    }

    @Test
    void shouldFailForDuplicateParam() {
        String source = """
                problem test {
                  param size = 9;
                  param size = 10;
                  solve;
                }
                """;

        LogicDslLexer lexer = new LogicDslLexer(CharStreams.fromString(source));
        LogicDslParser parser = new LogicDslParser(new CommonTokenStream(lexer));

        AstBuilder builder = new AstBuilder();
        ProgramNode program = builder.visitProgram(parser.program());

        SemanticAnalyzer analyzer = new SemanticAnalyzer();

        assertThrows(SemanticException.class, () -> analyzer.analyze(program));
    }

    @Test
    void shouldFailForWrongArrayArity() {
        String source = """
                problem test {
                  var cell[1..9,1..9] in 1..9;
                  given cell[1] = 5;
                  solve;
                }
                """;

        LogicDslLexer lexer = new LogicDslLexer(CharStreams.fromString(source));
        LogicDslParser parser = new LogicDslParser(new CommonTokenStream(lexer));

        AstBuilder builder = new AstBuilder();
        ProgramNode program = builder.visitProgram(parser.program());

        SemanticAnalyzer analyzer = new SemanticAnalyzer();

        assertThrows(SemanticException.class, () -> analyzer.analyze(program));
    }
}
