# Triangle Classifier

A small Java command-line application that classifies a triangle from its three side lengths as
`Equilateral`, `Isosceles` or `Scalene`, and rejects input that does not describe a valid triangle.

## Requirements

- Java 21 (JDK)
- Maven 3.8+

The application itself uses only the Java standard library. JUnit 5 is the only dependency, used for tests.

## Build

```bash
mvn clean package
```

This compiles the code, runs the test suite and produces an executable jar at
`target/triangle-classifier-1.0.0.jar`.

## Run

Using the jar:

```bash
java -jar target/triangle-classifier-1.0.0.jar <side-a> <side-b> <side-c>
```

Or through Maven, without packaging first:

```bash
mvn -q compile exec:java -Dexec.args="3 4 5"
```

### Examples

```text
$ java -jar target/triangle-classifier-1.0.0.jar 3 3 3
Equilateral

$ java -jar target/triangle-classifier-1.0.0.jar 5 5 8
Isosceles

$ java -jar target/triangle-classifier-1.0.0.jar 3 4 5
Scalene

$ java -jar target/triangle-classifier-1.0.0.jar 2.0 2.00 2
Equilateral

$ java -jar target/triangle-classifier-1.0.0.jar 1 2 3
Error: Sides 1, 2, 3 do not form a triangle: the sum of any two sides must be greater than the third
Usage: triangle-classifier <side-a> <side-b> <side-c>

$ java -jar target/triangle-classifier-1.0.0.jar 0 4 5
Error: Side a must be greater than zero, but was 0
Usage: triangle-classifier <side-a> <side-b> <side-c>

$ java -jar target/triangle-classifier-1.0.0.jar 3 4 abc
Error: 'abc' is not a valid number
Usage: triangle-classifier <side-a> <side-b> <side-c>

$ java -jar target/triangle-classifier-1.0.0.jar 3 4
Error: Expected exactly 3 side lengths, but got 2
Usage: triangle-classifier <side-a> <side-b> <side-c>
```

### Input and output

| Situation                                        | stdout          | stderr                  | Exit code |
|--------------------------------------------------|-----------------|-------------------------|-----------|
| Valid triangle                                   | classification  | (empty)                 | `0`       |
| Wrong number of arguments                        | (empty)         | error message and usage | `1`       |
| Argument is blank or not a number                | (empty)         | error message and usage | `1`       |
| Zero or negative side, or not a valid triangle   | (empty)         | error message and usage | `1`       |

- Each side must be a separate argument in any format `java.math.BigDecimal` accepts:
  `3`, `4.5`, `.5`, `+7`, `1e3`. Whitespace around a value is ignored.
- The decimal separator is always `.`. Locale-specific forms such as `1,5` are rejected.
- `NaN`, `Infinity` and hexadecimal values are rejected.
- Degenerate triangles, where two sides add up exactly to the third (for example `1 2 3`), are
  rejected because their area is zero.
- The exponent of a number is limited to ±1000. This stops input like `1e50000000` from making
  exact decimal arithmetic take an extremely long time. Real input is nowhere near this limit.

## Tests

```bash
mvn test
```

| Test class        | Covers                                                                                                                                                                                       |
|-------------------|----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `TriangleTest`    | all three types, the unequal side of an isosceles triangle in each position, zero/negative/null sides, the triangle inequality in each permutation, degenerate and near-boundary cases, scale (`2.0` vs `2.00`), and exact decimal arithmetic (`0.1 + 0.2 = 0.3`) |
| `SideLengthParserTest` | valid number formats, whitespace, blank and malformed input, the exponent limit, and missing or extra arguments                                                                              |
| `TriangleCliTest` | exact stdout text for each type, error text on stderr with nothing on stdout, and exit codes                                                                                                |

## Architecture

```text
com.bms.triangle
├── Main                      entry point: wires System.out/err and exits with the CLI's code
├── domain/Triangle           immutable domain model; owns every rule about triangles
├── application/ClassifyTriangle   use-case entry point called by the CLI
└── cli/
    ├── TriangleCli           runs parse → classify → print, maps failures to stderr and an exit code
    └── SideLengthParser      turns String[] into BigDecimal values (syntax only)
```

Dependencies point inwards: `cli` → `application` → `domain`. The domain knows nothing about the
command line.

### Key design decisions

- **An always-valid domain object.** `Triangle` checks every invariant in its constructor:
  no null sides, every side greater than zero, and the strict triangle inequality. If a `Triangle`
  exists, it is valid. The type is worked out once during construction and stored in a `final` field.
- **`BigDecimal`, compared with `compareTo`.** Binary floating point gets `0.1 + 0.2 > 0.3` wrong
  and would accept a degenerate triangle. `BigDecimal` arithmetic is exact. All equality checks use
  `compareTo` instead of `equals`, so `2.0` and `2.00` count as the same length.
- **One triangle-inequality check.** With positive sides, it is enough to check that the two shorter
  sides together are longer than the longest side. The longest side is found with `max`, and the sum
  of the other two is the total minus the longest.
- **The type is a nested `enum`.** The type is just a label, so separate classes or a sealed hierarchy
  would add code without adding meaning. Turning the enum into the text `Equilateral`, `Isosceles` or
  `Scalene` is a presentation concern. That mapping lives in the CLI, in a `switch` the compiler
  checks for completeness.
- **Each rule is checked in one place.** The parser checks only syntax: argument count and number
  format. It accepts `-1` and `0`, because rejecting them is the domain's job. Both layers report
  invalid input with `IllegalArgumentException`. The CLI catches that one type and reports it.
- **A deliberately thin application layer.** `ClassifyTriangle` is a single static method that builds
  a `Triangle` and returns its type. It keeps the CLI from depending on how the domain is
  constructed. It contains no logic of its own, and it is not an interface with one implementation.
- **A CLI you can test.** `TriangleCli` receives its output streams and returns an exit code instead
  of calling `System.exit`. Only `Main` touches process-level state.
- **No frameworks.** For a program this size, a CLI library, dependency injection or Lombok would cost
  more than it saves.
