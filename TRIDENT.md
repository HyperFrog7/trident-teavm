# Trident TeaVM fork

This repository is the TeaVM fork used by Trident, the browser port of Minecraft
Java Edition 26.4.1. It starts from upstream TeaVM tag `0.13.1` and keeps the
compiler and class library changes Trident needs as reviewed source commits with
tests.

## Changes against upstream 0.13.1

Dependency analysis:

- adaptive pending-type sets for dependency propagation
- cached superclass filter extraction in type-set extraction

Wasm GC generation:

- keep `java.lang.Object` out of interface vtable merges and root unresolved
  structs under Object
- initialize the `java.lang.Class` structure before reading metadata offsets
- repair branch and consumer types before rendering
- split giant wasm init functions into bounded sub-functions
- encode active data segment offsets as signed LEB
- coarsen reference register categories in very large methods
- handle void try expressions in wasm type inference
- report missing exception classes without invalid native casts
- save coroutine locals only while suspending
- fix Fiber suspend state, eager init fibers, stale stacks and array growth
- copy `@JSByRef` values and erase non-`@JSClass` casts under wasm-gc

Class library:

- correct absolute `getLong` and offset buffer copies
- respect buffer bounds and copy heap buffers for JS typed-array views
- grow stream fill arrays when `estimateSize` underestimates
- fix URI domain validation and ZIP local header parsing
- handle empty immutable maps in template collection lookups

## Build

JDK 25 is required by the test toolchain.

```sh
./gradlew :core:test :tests:compileTestJava :core:jar :jso:impl:jar :classlib:jar \
  --no-daemon --console=plain
```

`.github/workflows/trident.yml` runs that build and uploads the fork jars:

- `teavm-core-<version>.jar`
- `teavm-jso-impl-<version>.jar`
- `teavm-classlib-<version>.jar`
- `teavm-fiber-override-<version>.jar`
- `teavm-classlib-override-<version>.jar`

The version is `0.13.1-trident.1`.
