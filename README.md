# LogicDSL

LogicDSL is a Java-based diploma prototype of a domain-specific language and translator for compact modeling of logic-combinatorial tasks.

## Implemented pipeline

- ANTLR4 grammar and parser
- AST builder
- semantic analysis with symbol validation and arity checks
- intermediate representation (IR)
- translation to OR-Tools CP-SAT backend
- CLI commands for parsing, AST/IR inspection, solving, and metrics
- comparative code-volume metrics for DSL vs direct Java API modeling

## Build and run

```bash
mvn clean test package
```

### CLI commands

```bash
java -jar target/logicdsl-1.0-SNAPSHOT.jar parse src/main/resources/examples/binary_assignment.dsl
java -jar target/logicdsl-1.0-SNAPSHOT.jar validate src/main/resources/examples/binary_assignment.dsl
java -jar target/logicdsl-1.0-SNAPSHOT.jar ast src/main/resources/examples/binary_assignment.dsl
java -jar target/logicdsl-1.0-SNAPSHOT.jar symbols src/main/resources/examples/binary_assignment.dsl
java -jar target/logicdsl-1.0-SNAPSHOT.jar ir src/main/resources/examples/binary_assignment.dsl
java -jar target/logicdsl-1.0-SNAPSHOT.jar stats src/main/resources/examples/binary_assignment.dsl
java -jar target/logicdsl-1.0-SNAPSHOT.jar solve src/main/resources/examples/binary_assignment.dsl
java -jar target/logicdsl-1.0-SNAPSHOT.jar metrics \
  src/main/resources/examples/binary_assignment.dsl \
  src/main/resources/examples/binary_assignment_reference.java
```

## Architecture

```text
DSL source
  -> ANTLR lexer/parser
  -> AST
  -> semantic analyzer
  -> IR model
  -> OR-Tools backend
  -> solution + metrics
```

## Benchmark-style examples

- `binary_assignment.dsl` — binary one-to-one assignment
- `courier_assignment.dsl` — lightweight logistics assignment scenario
- `shift_scheduling.dsl` — compact slot scheduling model
- `latin_square.dsl` — constraint-satisfaction demonstration

## Available metrics

- total lines
- non-empty lines
- effective lines
- payload lines
- boilerplate lines
- payload ratio
- compression ratio against direct Java API model

## Current backend limits

- comparison constraints over linear expressions
- `allDifferent(variable)` for a whole variable or array
- arithmetic `+`, `-`, `*const`, `/const`
- constant indices in array references
- satisfaction tasks (no optimization objective yet)

These limits are acceptable for a diploma prototype and can be used as future work items.
