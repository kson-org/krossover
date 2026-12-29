# Krossover

Krossover generates idiomatic bindings for your Kotlin library in other programming languages.
Currently supported: Python and Rust.

Given a Kotlin API like this:

```kotlin
sealed class MyResult {
    class Success(val value: Int) : MyResult()
    class Failure(val message: String) : MyResult()
}

object Math {
    fun divide(x: Int, y: Int): MyResult {
        return if (y == 0) {
            MyResult.Failure("attempted to divide by zero")
        } else {
            MyResult.Success(x / y)
        }
    }
}
```

Krossover generates the code that lets you call it from Python:

```python
from mylib import Math, MyResult

result = Math.divide(84, 2)
assert isinstance(result, MyResult.Success)
assert result.value() == 42
```

And from Rust, where the sealed class becomes an enum you can `match` on:

```rust
use mylib::{Math, MyResult};

match Math::divide(84, 2) {
    MyResult::Success(success) => assert_eq!(success.value(), 42),
    MyResult::Failure(failure) => panic!("{}", failure.message()),
}
```

This example comes from our [end-to-end tests](./tests-e2e/), which are also the place to play with
Krossover: change the [Kotlin library](tests-e2e/src/main/kotlin/com/example/mylib/MyLib.kt) or the
[Python](tests-e2e/mylib-python/src/tests/smoke_test.py) and
[Rust](tests-e2e/mylib-rust/mylib/src/test.rs) tests, then run `./gradlew checkE2e` to regenerate
the bindings and see the result.

## Status

[KSON](https://github.com/kson-org/kson/)'s [Python](https://pypi.org/project/kson-lang/) and
[Rust](https://crates.io/crates/kson-rs) libraries are built with Krossover.

Krossover can be used in other projects too. It is still rough around the edges and its
documentation is thin, so tell us what your project needs: open an
[issue](https://github.com/kson-org/krossover/issues) or come talk to us in the
[#krossover](https://kson-org.zulipchat.com/#narrow/channel/540263-krossover) channel on the KSON
Zulip. Pull requests are welcome; please discuss larger changes with us first so we can agree on
the direction.

## Usage

### Gradle setup

Add the plugin to your Gradle build (`build.gradle.kts`):

```kotlin
plugins {
    id("org.kson.krossover") version "<desired-version>"
}
```

Up to 1.0.8 the plugin id was `nl.ochagavia.krossover`, and packages were `nl.ochagavia.krossover.*`.

Ensure Gradle can find plugins from Maven Central (`settings.gradle.kts`):

```kotlin
pluginManagement {
    repositories {
        mavenCentral()
    }
}
```

Configure the plugin:

```kotlin
krossover {
    // The name of the library artifact (e.g. `awesome` maps to `libawesome.so`
    // on Linux).
    libName = "awesome"

    // The root classes that act as entrypoints for the public API. Krossover
    // will expose them and all classes that are publicly referenced by them.
    rootClasses = listOf("org.awesome.Awesome")

    // Classes will only be exposed if they are defined inside the specified
    // packages.
    exposedPackages = listOf("org.awesome")

    // A platform-specific JNI header file is used by the wrapper libraries.
    // The right header file for the current platform will be automatically
    // copied to the provided path.
    jniHeaderOutputFile = project.projectDir
        .resolve("build/jni/jni_simplified.h")
        .toPath()

    python {
        // Python-related files are generated under the provided directory.
        outputDir = Path("${rootProject.projectDir}/lib-python/src/awesome")
    }

    rust {
        // Rust-related files are generated under the provided directory.
        outputDir = Path("${rootProject.projectDir}/lib-rust/awesome/src/generated")

        // The generated Rust source code will attempt to use JNI symbols from
        // the `awesome_sys` Rust module.
        jniSysModule = "awesome_sys"
    }
}
```

### Creating and using wrapper libraries

Krossover does not scaffold a full library for each supported language. You create those libraries
yourself, which gives you control over the API they expose (a wrapper library can even provide
functions that are not present in the original Kotlin source). Krossover leaves your library code
alone and only generates the source files that wrap your Kotlin library.

The generated code assumes your Kotlin library has been compiled to a native shared library. In
practice this means [GraalVM Native
Image](https://www.graalvm.org/jdk25/reference-manual/native-image/). To help with that, Krossover
generates a `jni-config.json` file to feed into GraalVM, so it knows which classes to include in
the native binary.

Scaffolding the wrapper libraries and compiling Kotlin with GraalVM Native Image both take some
care to get right. Two working setups to learn from:

- Krossover's [end-to-end tests](./tests-e2e/) are a minimal one
- [KSON](https://github.com/kson-org/kson/) is a real-world one: see its
  [lib-python/](https://github.com/kson-org/kson/tree/main/lib-python) and
  [lib-rust/](https://github.com/kson-org/kson/tree/main/lib-rust)

## Limitations

The following are not supported, and not currently planned:

- Exposing `suspend` functions.
- Catching exceptions from outside Kotlin (uncaught exceptions are forbidden).
- Exposing bare functions (that is, functions defined at the top-level instead of inside a class or object).
- Running JVM shutdown hooks or waiting for non-daemon JVM threads when the process exits (the JVM is never destroyed).

## Developer setup

We welcome you to dive into this project to explore, experiment, or contribute. Documentation of
the internals is still sparse, so please ask questions in
[#krossover](https://kson-org.zulipchat.com/#narrow/channel/540263-krossover) on Zulip if you want
any support finding your way around the code.

* Clone this repo, then run `./gradlew check` in its root dir to validate everything builds and
  runs correctly.
  * Gradle needs a JDK (17 or newer) to start. The GraalVM toolchain the build compiles with is
    [downloaded automatically](build-plugin/src/main/kotlin/kotlin-conventions.gradle.kts)
  * The [end-to-end tests](./tests-e2e/readme.md) also need `uv`, a Rust toolchain, and a C
    compiler with zlib headers for GraalVM Native Image. With [pixi](https://pixi.sh) on x86-64
    Linux, `pixi run ./gradlew check` provisions them for you; this is what
    [CI](.github/workflows/main.yaml) runs

### Project structure

Krossover has the following components, each living in its own subproject:

- [ksp-processor/](ksp-processor) is a compiler plugin that gathers metadata about the public API
  of your library
- [plugin/](plugin) generates wrapper code in the supported languages from that metadata, and
  provides the Gradle plugin you use Krossover through
- [shared-internals/](shared-internals) holds the data types used by both `ksp-processor` and
  `plugin`
- [tests-e2e/](tests-e2e) is a standalone project that generates bindings for a sample library and
  tests them

### Testing

`./gradlew check` runs three categories of tests, each of which can also be run on its own:

```sh
# unit tests
./gradlew unitTest

# integration tests: the plugin can be installed and works properly on test projects
./gradlew functionalTest

# end-to-end tests: generate bindings for a sample library, then test the bindings themselves
./gradlew checkE2e
```

If you need to debug Krossover, the integration tests are the best place to start: the IntelliJ
debugger just works there.

### Ideas for the future

- Support third-party language providers. Currently, the only way to add support for a new language
  is to implement it in this repository. It should be possible to design a system that enables
  independent implementations of target languages.
- Automatically support all JVM-based languages by obtaining metadata from Java bytecode (e.g. a JAR
  file) instead of from the Kotlin compiler. The Kotlin compiler provides detailed metadata about a
  library's class hierarchy, which is what allows Krossover to produce highly idiomatic wrapper
  code, so we would first need to verify that all necessary metadata is present in JAR files.
- Provide a CLI application next to (or instead of) the Gradle plugin, for easier integration with
  non-Gradle projects.

## Releases

See the [Release Process Documentation](docs/release_process.md) for details on performing
releases.

## Notes

Krossover was created by [Adolfo Ochagavía](https://github.com/aochagavia).
