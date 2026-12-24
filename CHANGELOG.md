# Changelog

All notable changes to this library are recorded here. The format follows
[Keep a Changelog](https://keepachangelog.com/en/1.1.0/) and the library uses
[Semantic Versioning](https://semver.org/). Versions follow cobolnum-go.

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

[0.2.0]: https://github.com/RustLangLatam/cobolnum-java/releases/tag/v0.2.0
