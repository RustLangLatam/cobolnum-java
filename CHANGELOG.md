# Changelog

All notable changes to this library are recorded here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the library uses
[Semantic Versioning](https://semver.org/). Minor versions follow cobolnum-go.

## [0.2.1] - 2026-12-25

### Fixed

- The sources failed to compile without `module-info.java` (for example when
  copied into another project's source tree): javac rejects a sealed class in
  the unnamed module that permits subclasses in other packages, and
  `CobolNumException` permitted `EditException`, `EbcdicException`,
  `CopybookException` and `RecordException` from the sub-packages. The root
  `CobolNumException` is now a plain abstract class. Every family below it
  stays sealed within its package and every leaf stays final, so no public
  type, package or method changes. The published jar already loaded on the
  plain classpath; that case is now covered by a test as well.

### Changed

- A `switch` over `CobolNumException` itself is no longer exhaustive and needs
  a `default` branch; a `switch` over one family (`EditException`,
  `RecordException` and so on) still is.
- CI runs the test suite on the module path and on the classpath, and loads
  the exception classes from the built jar in the unnamed module, on JDK 17
  and 21.

## [0.2.0] - 2026-12-25

### Added

- The Java implementation of cobolnum, moved out of the cobolnum-go
  repository (where it lived under `java/` for its `v0.2.0` tag) into its own
  repository, with its history. Same scope as the Go module, in the packages
  `io.github.rustlanglatam.cobolnum` (numeric types, codecs, intrinsics),
  `.edit`, `.ebcdic`, `.copybook` and `.record`. Java 17 or later, a JPMS
  module, no runtime dependency.
- `golden/`: byte copies of the cobolnum-go golden files at the commit named
  in `golden/SOURCE`, with a CI job that compares them.
- JitPack coordinates `com.github.RustLangLatam:cobolnum-java:<tag>`. The
  former `com.github.RustLangLatam:cobolnum-go:v0.2.0` artifact is the same
  code and stays available.

[0.2.1]: https://github.com/RustLangLatam/cobolnum-java/releases/tag/v0.2.1
[0.2.0]: https://github.com/RustLangLatam/cobolnum-java/releases/tag/v0.2.0
