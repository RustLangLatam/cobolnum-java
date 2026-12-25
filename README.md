<h1 align="center">cobolnum-java</h1>

<p align="center">
  <strong>COBOL fixed-point decimal arithmetic for Java. The same digits as the original program, never a float.</strong>
</p>

<p align="center">
  <a href="https://github.com/RustLangLatam/cobolnum-java/actions/workflows/ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/RustLangLatam/cobolnum-java/ci.yml?branch=main&label=build" alt="Build Status" /></a>
  <a href="https://jitpack.io/#RustLangLatam/cobolnum-java"><img src="https://jitpack.io/v/RustLangLatam/cobolnum-java.svg" alt="JitPack" /></a>
  <a href="LICENSE-APACHE"><img src="https://img.shields.io/badge/license-MIT%20OR%20Apache%202.0-blue.svg" alt="License" /></a>
  <img src="https://img.shields.io/badge/Java-17%2B-b07219?logo=openjdk&logoColor=white" alt="Java 17+" />
  <img src="https://img.shields.io/badge/GnuCOBOL%203.1.2-740%2F740-15803d" alt="GnuCOBOL 3.1.2 golden cases: 740 of 740" />
</p>

<p align="center">
  <a href="docs/README.md">Docs</a> ·
  <a href="docs/concepts.md">Concepts</a> ·
  <a href="docs/dialects.md">Dialects</a> ·
  <a href="docs/rounding-and-size-errors.md">Rounding</a> ·
  <a href="docs/migration-from-pic.md">From COBOL PIC</a> ·
  <a href="docs/faq.md">FAQ</a>
</p>

---

`cobolnum` reproduces COBOL fixed-point decimal arithmetic on `BigInteger`:
PIC-typed items, exact intermediates, the intermediate-results rules of
GnuCOBOL, IBM Enterprise COBOL and ILE COBOL, every ROUNDED mode, ON SIZE
ERROR, and the COMP-3, zoned and binary storage formats.

It is the Java implementation of [cobolnum-go](https://github.com/RustLangLatam/cobolnum-go).
The two have the same scope, the same rules and the same names where the
languages allow, and both replay the same GnuCOBOL golden files. Minor
versions follow the Go module: `v0.2.x` here has the scope of `v0.2.x` there,
and patch releases fix each implementation on its own.

> An independent project. It is not affiliated with or endorsed by IBM or by
> the GnuCOBOL project.

## Installation

Java 17 or later. Until the Maven Central release, JitPack builds the module
from a GitHub tag.

Maven:

```xml
<repositories>
  <repository>
    <id>jitpack.io</id>
    <url>https://jitpack.io</url>
  </repository>
</repositories>

<dependency>
  <groupId>com.github.RustLangLatam</groupId>
  <artifactId>cobolnum-java</artifactId>
  <version>v0.2.1</version>
</dependency>
```

Gradle:

```groovy
repositories { maven { url 'https://jitpack.io' } }
dependencies { implementation 'com.github.RustLangLatam:cobolnum-java:v0.2.1' }
```

Once released to Maven Central, the coordinates are
`io.github.rustlanglatam:cobolnum` with no extra repository. The module name
is `io.github.rustlanglatam.cobolnum`.

## Quick start

COMPUTE TOTAL ROUNDED = PRICE * QTY, with TOTAL PIC S9(7)V99.

```java
Pic price = new Pic(7, 3, true);
Pic qty = new Pic(5, 0, false);
Dec total = new Pic(9, 2, true).zero();

Dec p = price.parseDec("19.995", Rounding.TRUNCATION).value();
Dec q = qty.parseDec("3", Rounding.TRUNCATION).value();

// COMPUTE TOTAL ROUNDED = PRICE * QTY
StoreResult r = total.set(Ctx.GNU_EXTEND.mul(p.num(), q.num()), Rounding.ROUNDED, false);
// r.value().plain() is "59.99", r.sizeError() is false
```

This snippet is `NumericExamplesTest.computeRounded`.

## Why

Code migrated from COBOL has to give the same digits as the program it
replaces. `BigDecimal` alone is not enough for that:

- **Each COBOL item has a fixed picture.** `PIC S9(7)V99` holds 9 digits with
  2 implied decimals. A store truncates (or rounds, with ROUNDED) to the
  picture's scale and drops high-order digits that do not fit.
- **Intermediates follow compiler rules.** GnuCOBOL keeps a quotient to the
  full digit limit. IBM Enterprise COBOL and ILE COBOL carry a fixed number of
  integer and decimal places per operation, so `A / B * C` can differ in the
  last cents between the two compilers.
- **Failures have COBOL meaning.** A size error leaves the receiver unchanged
  under ON SIZE ERROR and stores the truncated value without it. A zero
  divisor never stores.
- **Data arrives in COBOL formats.** Packed decimal (COMP-3), zoned decimal
  with overpunched signs, and binary items with TRUNC semantics.

This library does those things once, with tests that replay real GnuCOBOL
output. Floats are never used: values are `BigInteger` coefficients with a
decimal scale.

## Features

| Feature | Java type or call |
|---|---|
| PIC items, store with high-order truncation, P scaling | `Pic`, `Dec`, `Pic.parse` |
| Exact intermediates, sticky failure flags | `Num` |
| Dialect per statement | `Ctx` |
| Every ROUNDED MODE | `Rounding` |
| ON SIZE ERROR, zero divisors never store | `Dec.set`, `StoreResult` |
| DIVIDE ... REMAINDER, exact beyond 31 digits | `Pic.divide`, `DivideResult` |
| COMP-3, zoned, COMP, COMP-5, TRUNC(STD) and TRUNC(BIN) | `packed`, `zoned`, `binary` |
| COMP-1 and COMP-2, exact decode | `FloatFormat.decode` |
| Power, intrinsics, NUMVAL, class tests | `Ctx.pow`, `Intrinsics`, `Numval` |
| Edited pictures and category MOVE | `edit` |
| EBCDIC code pages | `ebcdic` |
| Copybooks, REDEFINES, ODO, SYNCHRONIZED, COPY REPLACING | `copybook` |
| Records, MOVE, INITIALIZE, F, FB, V, VB and line files | `record` |
| Invalid pictures never crash | invalid `Dec`, exception |
| Dependencies | JDK only |

- **Three dialects, chosen per statement**, never through global state:

  | Context | Dialect | Digit limit | Source |
  |---|---|---|---|
  | `Ctx.GNU_EXTEND`, `Ctx.GNU_COMPAT` | `EXACT` (GnuCOBOL) | 31, 30 | GnuCOBOL 3.1.2 output |
  | `Ctx.IBM_EXTEND`, `Ctx.IBM_COMPAT` | `IBM` (Enterprise COBOL for z/OS) | 31 ARITH(EXTEND), 30 ARITH(COMPAT) | SC27-8714-03, Appendix A |
  | `Ctx.ILE`, `Ctx.of(31 or 63, Dialect.IBM_ILE)` | `IBM_ILE` (ILE COBOL for IBM i) | 30 default, 31, 63 | SC09-2539-05, Appendix B |

- **Every ROUNDED MODE**: TRUNCATION (the default), NEAREST-AWAY-FROM-ZERO
  (plain ROUNDED), NEAREST-EVEN, NEAREST-TOWARD-ZERO, AWAY-FROM-ZERO,
  TOWARD-GREATER, TOWARD-LESSER and PROHIBITED. The table is in
  [Rounding and size errors](docs/rounding-and-size-errors.md).
- **COBOL failure semantics**: sticky size-error and zero-divisor flags, so
  one check at the store covers a whole COMPUTE. A zero divisor never stores.
  An IBM-family context used without `stmt` makes every result invalid
  instead of a silent dmax of 0.
- **Codecs**: COMP-3 (packed), USAGE DISPLAY (zoned) in EBCDIC, ASCII and
  translated ASCII with leading, trailing or separate signs, COMP/BINARY
  under TRUNC(STD) and TRUNC(BIN), and plain decimal text.
- **EBCDIC code pages**: exact tables for CCSIDs 37, 273, 277, 278, 280, 284,
  285, 297, 500, 871, 1047 and 1140 to 1149, to and from text, for `PIC X`
  data.
- **Copybooks and records**: parse a copybook into a layout with offsets,
  REDEFINES, OCCURS DEPENDING ON and SYNCHRONIZED, then decode, validate,
  MOVE, INITIALIZE and encode records and read and write F, FB, V, VB and
  line sequential files.
- **Bounded input**: `Num.parse` is bounded to 80 characters, `Num.of` refuses
  scales and digit counts past 4096, `Ctx.of` refuses more than 63 digits,
  and bad text throws `FormatException`.

## Architecture

One Java package per Go package. Each has a `package-info.java` with its
purpose, the COBOL concepts it covers, and an example.

| Java package | Go package | Holds |
|---|---|---|
| `io.github.rustlanglatam.cobolnum` | root | `Pic`, `Dec`, `Num`, `Ctx`, codecs, intrinsics |
| `...cobolnum.edit` | `edit` | `Picture`, `EditOptions` |
| `...cobolnum.ebcdic` | `ebcdic` | `CodePage`, `EbcdicReader`, `EbcdicWriter` |
| `...cobolnum.copybook` | `copybook` | `Copybooks`, `Layout`, `Item` |
| `...cobolnum.record` | `record` | `Schema`, `CobolRecord`, `Field`, stream readers and writers |

Every Go identifier and its Java name, and where the two differ, is in
[Go to Java names](docs/names.md).

## Examples

Runnable examples live in `src/test/java/io/github/rustlanglatam/cobolnum/examples`
and run under `mvn verify`. Each snippet in this README and in `docs/` is
copied from one of them.

| Class | Shows |
|---|---|
| `NumericExamplesTest` | COMPUTE with ROUNDED, every ROUNDED mode, size errors, dialects, DIVIDE REMAINDER, COMP-3, zoned, binary, floats, intrinsics, class tests |
| `EditEbcdicExamplesTest` | edited pictures, de-editing, code pages, strict and substitute encoding |
| `CopybookRecordExamplesTest` | layouts, COPY REPLACING, fields and subscripts, conditions, REDEFINES views, validation, VB and line files |

```sh
mvn -B test -Dtest='*ExamplesTest'
```

## Testing

The JUnit tests replay the golden files of cobolnum-go, copied under
`golden/` from the tag named in [golden/SOURCE](golden/SOURCE). A CI job
checks that every copy is byte-identical to that tag, so the two libraries
cannot drift apart silently.

| Golden file | Cases | Java test |
|---|---|---|
| `golden/testdata/golden.jsonl` (GnuCOBOL 3.1.2 output) | 740 | `GoldenArithmeticTest` |
| `golden/testdata/golden_ibm.jsonl` (IBM rules) | 589 | `GoldenArithmeticTest` |
| `golden/edit/testdata/golden_edit.jsonl` | 4668 | `GoldenEditTest` |
| `golden/record/testdata/golden_record.jsonl` | 575 | `GoldenRecordTest` |

The numeric golden files for P scaling, binary, power, intrinsics, NUMVAL,
class tests and floats are replayed by `GoldenNumericTest`. JaCoCo fails the
build below 90 percent line and instruction coverage, and `javadoc` runs with
`-Xdoclint:all` and `failOnWarnings`.

```sh
mvn -B verify
```

How the golden files were made:
[Golden files](https://github.com/RustLangLatam/cobolnum-go/blob/main/docs/book/src/golden-files.md)
in the cobolnum-go book.

## Compatibility

- Java 17 or later. CI runs Temurin 17 and 21.
- A JPMS module with no runtime dependency. Reproducible build.
- Which rules are verified against GnuCOBOL, which are documented by IBM,
  and which are choices of the library:
  [Fidelity](https://github.com/RustLangLatam/cobolnum-go/blob/main/docs/book/src/fidelity.md).

## Documentation

- The API: `mvn javadoc:javadoc`, then `target/reports/apidocs`.
- [Concepts](docs/concepts.md), [dialects](docs/dialects.md),
  [rounding and size errors](docs/rounding-and-size-errors.md),
  [from COBOL PIC to cobolnum](docs/migration-from-pic.md),
  [Go to Java names](docs/names.md) and the [FAQ](docs/faq.md).
- The rules themselves (dialects, codecs, fidelity, decision records) are
  written once, in the
  [cobolnum-go book](https://github.com/RustLangLatam/cobolnum-go/tree/main/docs/book/src).

## License

Licensed under either of [Apache License, Version 2.0](LICENSE-APACHE) or
[MIT license](LICENSE-MIT), at your option.

Third-party material (ICU mapping data, CardDemo test copybooks, GnuCOBOL
golden outputs) is listed in [THIRD_PARTY_NOTICES](THIRD_PARTY_NOTICES).
