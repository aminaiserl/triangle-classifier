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

The application has two modes.

### Interactive mode

Start it without arguments. It keeps asking for three side lengths and prints the type of each
triangle. Invalid input is reported and the prompt is shown again. Type `exit` or `quit`, or press
Ctrl+D (Ctrl+Z then Enter on Windows), to stop.

```bash
java -jar target/triangle-classifier-1.0.0.jar
```

```text
Enter 3 side lengths separated by spaces, e.g. 3 4 5 (or 'exit' to quit): 3 3 3
Equilateral
Enter 3 side lengths separated by spaces, e.g. 3 4 5 (or 'exit' to quit): 1 2 3
Error: Sides 1, 2, 3 do not form a triangle: the sum of any two sides must be greater than the third
Enter 3 side lengths separated by spaces, e.g. 3 4 5 (or 'exit' to quit): 3 4
Error: Expected exactly 3 side lengths, but got 2
Enter 3 side lengths separated by spaces, e.g. 3 4 5 (or 'exit' to quit): exit
```

Sides are separated by one or more spaces or tabs. Empty lines are ignored. Interactive mode always
exits with code `0` when the user quits.

Through Maven: `mvn -q compile exec:java`.

### One-shot mode

Pass the three sides as arguments to classify one triangle and exit. This mode suits scripts,
because the exit code tells the outcome (see the table below).

```bash
java -jar target/triangle-classifier-1.0.0.jar <side-a> <side-b> <side-c>
```

Or through Maven, without packaging first:

```bash
mvn -q compile exec:java -Dexec.args="3 4 5"
```

#### Examples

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
Usage: triangle-classifier [<side-a> <side-b> <side-c>]

$ java -jar target/triangle-classifier-1.0.0.jar 0 4 5
Error: Side a must be greater than zero, but was 0
Usage: triangle-classifier [<side-a> <side-b> <side-c>]

$ java -jar target/triangle-classifier-1.0.0.jar 3 4 abc
Error: 'abc' is not a valid number
Usage: triangle-classifier [<side-a> <side-b> <side-c>]

$ java -jar target/triangle-classifier-1.0.0.jar 3 4
Error: Expected exactly 3 side lengths, but got 2
Usage: triangle-classifier [<side-a> <side-b> <side-c>]
```

#### Input and output (one-shot mode)

| Situation                                                          | stdout         | stderr                  | Exit code |
|--------------------------------------------------------------------|----------------|-------------------------|-----------|
| Valid triangle                                                     | classification | (empty)                 | `0`       |
| Unexpected internal error (a bug)                                  | (empty)        | stack trace             | `1`       |
| Wrong number of arguments, or an argument is blank or not a number | (empty)        | error message and usage | `2`       |
| Zero or negative side, or not a valid triangle                     | (empty)        | error message and usage | `3`       |

Exit code `1` is not set by the program: it is what the JVM returns when an exception is not caught.
Keeping it free means a script can tell a bug apart from invalid input.

- Each side must be a separate argument (or a space-separated value in interactive mode) in any format `java.math.BigDecimal` accepts:
  `3`, `4.5`, `.5`, `+7`, `1e3`. Whitespace around a value is ignored.
- The decimal separator is always `.`. Locale-specific forms such as `1,5` are rejected.
- `NaN`, `Infinity` and hexadecimal values are rejected.
- Degenerate triangles, where two sides add up exactly to the third (for example `1 2 3`), are
  rejected because their area is zero.
- Side lengths have no size or precision limit. Extreme input such as `1e50000000` may be slow or
  fail with a JVM error (exit code `1`).
- Side lengths are compared exactly, without rounding: `2 2 2.0000001` is `Isosceles`.

## Tests

```bash
mvn test
```

| Test class             | Covers |
|------------------------|--------|
| `TriangleTest`         | all three types, the unequal side of an isosceles triangle in each position, zero/negative/null sides and which side is named in the error, the triangle inequality in each permutation, degenerate and near-boundary cases, scale (`2.0` vs `2.00`), and exact decimal arithmetic (`0.1 + 0.2 = 0.3`) |
| `SideLengthTest`       | positive values; zero, negative and null rejected; error message shows the value as written; equality across notations (`2` vs `20E-1`, `200` vs `2E+2`) |
| `SideLengthParserTest` | valid number formats, whitespace, blank and malformed input, and missing or extra arguments; zero and negative values pass through to the domain |
| `TriangleCliTest`      | one-shot mode: exact stdout text for each type, error text on stderr with nothing on stdout, and the exit code for each kind of failure; interactive mode: the prompt, one result per line, extra whitespace and empty lines, errors that do not stop the loop, `exit`/`quit` in any case, and end of input |

## Linting

The code is checked with [Checkstyle](https://checkstyle.org/) using the rules in
`config/checkstyle/checkstyle.xml`. The check is part of the Maven build (`validate` phase), so
`mvn verify` and CI fail on any violation. To run only the linter:

```bash
mvn checkstyle:check
```

A pre-commit hook in `.githooks/` runs the same check before each commit that touches Java code or
the lint configuration. Git does not enable hooks from a repository automatically, so turn it on once
per clone:

```bash
git config core.hooksPath .githooks
```

## Architecture

```text
com.bms.triangle
├── Main                             entry point: interactive mode without arguments, one-shot with them; exits with the CLI's code
├── domain/
│   ├── Triangle                     immutable domain model; owns the rules about three sides together
│   ├── SideLength                   value object (package-private); a single positive length
│   ├── InvalidTriangleException     the only error the domain reports to its callers
│   └── InvalidSideLengthException   (package-private) raised by SideLength; Triangle wraps it and names the side
├── application/ClassifyTriangle     use-case entry point called by the CLI
└── cli/
    ├── TriangleCli                  runs parse → classify → print once (arguments) or in a prompt loop (stdin)
    ├── SideLengthParser             turns String[] into BigDecimal values (syntax only)
    └── InvalidArgumentsException    the command line was used wrongly
```

Dependencies point inwards: `cli` → `application` → `domain`. The domain knows nothing about the
command line.

### Key design decisions

- **An always-valid domain object.** `Triangle` checks every invariant in its constructor:
  no null sides, every side a valid `SideLength`, and the strict triangle inequality. If a `Triangle`
  exists, it is valid. The type is worked out once during construction and stored in a `final` field.
- **A `SideLength` value object.** Rules about a single length (greater than zero) live in
  `SideLength`, separate from rules about three sides together. Because
  `Triangle` builds its own `SideLength`s, every caller goes through these checks, not only the CLI.
  `SideLength` and its exception are package-private: outside the domain, `Triangle` and
  `InvalidTriangleException` are the whole API. Error messages show each value as written
  (`BigDecimal.toString`).
- **`BigDecimal`, compared with `compareTo`.** Binary floating point gets `0.1 + 0.2 > 0.3` wrong
  and would accept a degenerate triangle. `BigDecimal` arithmetic is exact. `SideLength` implements
  `equals` and `hashCode` by numeric value, so `2.0` and `2.00` count as the same length, while the
  value is kept exactly as entered.
- **No rounding or tolerance.** The requirements define no precision, so any rounding rule (decimal
  places, significant digits, or an epsilon in comparisons) would invent one. Each option also
  changes results: with two decimal places `2 2 2.004` becomes `Equilateral`, `1 2 2.996` becomes
  a degenerate triangle, and `0.001` rounds to zero; an epsilon makes "equal" non-transitive
  (`2.000 ≈ 2.004 ≈ 2.008`, but `2.000 ≉ 2.008`). If a precision is ever required, it belongs in
  `SideLength`, applied once before the positive check. Adapters that
  receive binary floating-point numbers should convert them with `BigDecimal.valueOf(double)`, not
  `new BigDecimal(double)`.
- **One triangle-inequality check.** With positive sides, it is enough to check that the two shorter
  sides together are longer than the longest side. The longest side is found with `max`, and the sum
  of the other two is the total minus the longest.
- **The type is a nested `enum`.** The type is just a label, so separate classes or a sealed hierarchy
  would add code without adding meaning. Turning the enum into the text `Equilateral`, `Isosceles` or
  `Scalene` is a presentation concern. That mapping lives in the CLI, in a `switch` the compiler
  checks for completeness.
- **Each rule is checked in one place.** The parser checks only syntax: argument count and number
  format. It accepts `-1` and `0`, because rejecting them is the domain's job.
- **One exception type per kind of failure.** Command-line misuse raises `InvalidArgumentsException`
  (in `cli`, since it only exists for a command line). Broken domain rules raise
  `InvalidTriangleException`. `SideLength` raises its own `InvalidSideLengthException`, which
  `Triangle` wraps and adds the side name to (`Side a must be greater than zero`), so callers only
  need to catch one domain type. The CLI catches exactly these two types; anything else, including a
  stray `IllegalArgumentException` or a `NullPointerException`, is a bug and is not reported as user
  error. The exceptions are unchecked, as is usual in modern Java; a sealed result type was
  considered but would replace the always-valid constructor with more code for the same outcome.
- **A distinct exit code for each outcome.** `2` for command-line misuse follows the usual CLI
  convention, `3` is used for an invalid triangle, and `1` is left to the JVM for uncaught
  exceptions, so `Main` needs no catch-all.
- **A deliberately thin application layer.** `ClassifyTriangle` is a single static method that builds
  a `Triangle` and returns its type. It keeps the CLI from depending on how the domain is
  constructed. It contains no logic of its own, and it is not an interface with one implementation.
- **A CLI you can test.** `TriangleCli` receives its input and output streams and returns an exit
  code instead of calling `System.exit`. Only `Main` touches process-level state.
- **Interactive by default, one-shot on request.** Without arguments the app runs a prompt loop,
  which is friendlier for a person. With arguments it classifies once and exits with a meaningful
  code, which keeps it usable from scripts. Both modes share the same parsing, domain rules and
  messages; the interactive loop leaves out the usage line, because the prompt already shows the
  expected format.
- **No frameworks.** For a program this size, a CLI library, dependency injection or Lombok would cost
  more than it saves.
