package com.chernyshova.logicdsl;

import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public class ParserSmokeTest {

    @Test
    void shouldParseSimpleProgram() {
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

        assertNotNull(parser.program());
    }
}