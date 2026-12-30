# xsc-parser

Kotlin/JVM library that **parses XSC files and EQS equipment logs** into the XSC data model from the sibling module [`xsc`](../xsc).

- `XSCReader` reads an XSC configuration (sections such as `DATAVARIABLES:` or `DR_INIT: S2F33 W * ...`) into an `XscData`.
- `EqsParser` provides stream readers that extract SECS transactions from EQS log files.
- It is built on the `logs-processing` stream framework and on the SML parser from `sml-parser`.

## Coordinates and version

| Item      | Value                                          |
|-----------|------------------------------------------------|
| Group     | `com.systema.kotlin`                           |
| Artifact  | `xsc-parser`                                   |
| Version   | `1.0.3-SNAPSHOT` (from `build.gradle.kts`)     |
| Root name | `xsc-parser` (`settings.gradle.kts`)           |

```kotlin
dependencies {
    implementation("com.systema.kotlin:xsc-parser:1.0.3-SNAPSHOT")
}
```

The module publishes a `maven` publication (`from(components["java"])`) with javadoc and sources jars. It has no remote repository configured, so it publishes to `mavenLocal()` (see [Build, test, publish](#build-test-publish)).

## Requirements

| Tool          | Version                                                                       |
|---------------|-------------------------------------------------------------------------------|
| JDK toolchain | 11 (`kotlin { jvmToolchain(11) }`)                                            |
| Kotlin plugin | `2.3.20` (`kotlin("jvm")`)                                                    |
| Gradle        | `8.14.5` (wrapper, `validateDistributionUrl=true`)                            |

Dependencies (`build.gradle.kts`, all `implementation`):

| Dependency                                | Version          |
|-------------------------------------------|------------------|
| `org.vib:logs-processing`                 | `1.3.1-SNAPSHOT` |
| `org.vib:sml-parser`                      | `1.3.0-SNAPSHOT` |
| `org.vib:sml`                             | `2.0.0-SNAPSHOT` |
| `org.vib:toolbox`                         | `1.4-SNAPSHOT`   |
| `com.systema.kotlin:xsc`                  | `1.3.1-SNAPSHOT` |
| `org.slf4j:slf4j-api`                     | `2.0.13`         |
| `com.google.code.gson:gson`               | `2.10.1`         |
| `kotlin("stdlib-jdk8")`                   | Kotlin plugin version |

Repositories: `mavenCentral()`, `mavenLocal()` and `gradlePluginPortal()`. The SNAPSHOT dependencies must be present in `mavenLocal()` (publish the sibling modules first) or be resolved by composite-build substitution.

## Place in the composite build

`xsc-parser` belongs to the `parser` composite build (`toolbox`, `sml`, `logs-processing`, `sml-parser`, `xsc`, `xsc-parser`, `xml-parser`, `logs-toolbox`). It is a leaf of the dependency graph in `parser/AGENTS.md`:

| Module        | Depends on                                               |
|---------------|----------------------------------------------------------|
| `xsc`         | `toolbox`, `sml`                                         |
| `sml-parser`  | `toolbox`, `logs-processing`, `sml`                      |
| `xsc-parser`  | `toolbox`, `logs-processing`, `sml`, `sml-parser`, `xsc` |

Build order when publishing everything: `toolbox`, `sml`, `logs-processing`, `sml-parser`, `xsc`, then `xsc-parser`.

**Version and coordinates caveat:** `xsc-parser` asks for `com.systema.kotlin:xsc:1.3.1-SNAPSHOT`, but the `xsc` module in this workspace declares version `1.2.1-SNAPSHOT`. The `xsc` module also depends on `com.systema.kotlin:sml` and `com.systema.kotlin:toolbox`, while this module uses `org.vib:sml` and `org.vib:toolbox`. Check which versions are in `mavenLocal()` or Nexus before building.

## Project structure

```text
xsc-parser
├── build.gradle.kts            # kotlin("jvm") 2.3.20, java-library, maven-publish, JDK 11
├── gradle.properties           # kotlin.code.style, nexus_repository_url
└── src
    ├── main/kotlin/com/systema/kotlin/xsc/parser
    │   ├── XSCReader.kt              # reads XSC text/file/stream into XscData
    │   ├── XscTransactionParser.kt   # parses one "NAME: SxFx * comment" section with its SML body
    │   ├── eqs/EqsParser.kt          # regex transaction parsers + stream reader for EQS logs
    │   ├── helpers/SmlUtils.kt       # ReplaceItems parser, transaction time setter
    │   └── jtester/                  # JTesterSmlParser.kt, JTesterTools.kt - currently fully commented out
    └── test
        ├── kotlin/com/systema/kotlin/xsc/...    # XSCReaderTest, parser/models/*, parser/jtester/*, ...
        └── resources/                           # sample .xsc files, EQS logs, scenario files
```

## Key classes and APIs

### `XSCReader`

`XSCReader(smlParser: ISmlDeserializer = ISmlDeserializer.default)` implements `IParser<XscData>`.

| Method                                  | Behavior                                                                        |
|-----------------------------------------|---------------------------------------------------------------------------------|
| `XSCReader.read(file)` (companion)      | Shortcut for `XSCReader().read(file)`.                                          |
| `read(file: File)`, `readString(xsc: String)`, `read(input: InputStream)` | Read the whole text, drop lines that start with `//` and parse the sections.   |
| `read(reader: Reader)`                  | Reads the whole text and drops lines that start with `//`.                      |
| `parse(String)`, `parse(Reader)`, `parse(InputStream)` | Apply the same comment filtering and parsing.                   |

Supplied readers and streams remain open; the caller owns them.

The reader scans for lines that look like `NAME :` (see `XscTransactionParser.isHeaderStarted`) and parses each section as an `XscTransaction`. Invalid sections raise a parsing exception instead of being silently skipped. The result is `XscData.from(...)` built from the header-to-body pairs.

The default SML deserializer rejects binary values such as `0x80` and numeric fields with `$`-prefixed names. Such sections now fail explicitly. A custom `ISmlDeserializer` can be supplied to `XSCReader` for formats that require additional syntax; the JTester fixture test demonstrates support for `$`-prefixed names.

Usage from `XSCReaderTest`:

```kotlin
// read a typed EQS configuration from a string
val data = XSCReader().readString(COLLECTIONEVENT_VARIABLES).asEqsXscData

// read a file and use the typed view
val eqs = XSCReader().read(file).asEqsXscData
val ceids = eqs.collectionEventDefinitions
```

The test resources contain several equipment configurations (for example `eqs-disco-dfg8540.xsc`, `eqs-lam-sp223.xsc`, `eqs-scia-scan200.xsc`) that are read in parameterized tests.

### `XscTransactionParser`

`XscTransactionParser(parser: ISmlDeserializer = ISmlDeserializer.default)` extends `ATransactionStreamDeserializer<XscTransaction<ISmlElement>>` with a one-line header.

- `isHeaderStarted(line)` (companion) is `false` for lines that start with `#` or `<`, and `true` when the second token is `:`.
- `parseHeader(header, element)` produces an `XscTransaction`. Headers that end with `:` become plain sections. Otherwise the text between `:` and `*` is parsed as `SxFx` and the text after `*` becomes the comment.

### `EqsParser`

`EqsParser` is an `object` with ready-to-use parsers for EQS logs:

- `eqsTransactionParser` is a `RegexTransactionDeserializer` for log entries with `PID:... (transaction ID:<id>)` followed by `: <SxFx> * <name>`.
- `eqsTransactionParserSendingToEqp` handles entries with `PID:` followed by `: <SxFx>`.
- `eqsFileParser: IStreamReader<IDefaultSmlTransaction<*>>` combines both. The first parser is used for lines that contain `(transaction ID` and `VfeiEventHandler`. The second is used for lines that contain `GemServiceHelper` and `sending to equipment` or `receiving from equipment`.

Sample logs are in `src/test/resources/eqs/` and `src/test/resources/eqs-1864_001.log`.

### `SmlUtils`

- `SmlUtils.parseReplaceItems(str): Map<String, Any>` parses a `ReplaceItems="EVENT_ID/A=\"...\" ..."` attribute into a map. Only type `A` items are supported, and other types are logged as warnings.
- `SmlUtils.setTime(formatter)` returns a function that sets the `time` of an `IDefaultSmlTransaction` from its `dateTime` text if the time is not yet set.

### JTester parsing

`jtester/JTesterSmlParser.kt` and `jtester/JTesterTools.kt` (the JTester scenario file parser and helpers such as `readConfigFile` / `applyScenarios`) are **currently commented out** in `src/main`. The JTester model and writer (`JTesterScenarioSml`, `JTesterScenario`, `JTesterTools.writeScenario`, ...) is in [`xsc`](../xsc).

## Build, test, publish

Run the commands from the `xsc-parser` directory (use `./gradlew` outside Windows).

```bat
gradlew.bat build                  REM compile + test + javadoc/sources jars
gradlew.bat test                   REM tests only
gradlew.bat publishToMavenLocal    REM install 1.0.3-SNAPSHOT (jar, sources, javadoc) into ~/.m2
```

To refresh sibling artifacts from the workspace root, use the helper scripts `publishToMavenLocal.bat` or `buildJars.bat` (they run each module's own wrapper in dependency order).

## Testing notes

- Framework: JUnit 5 (`useJUnitPlatform()`) with `kotlin("test")`, Kotest matchers and property testing (`5.8.0`), and `junit-jupiter-params`.
- Logging in tests: Log4j2 (`log4j-core` `2.25.4`, `log4j-slf4j2-impl` `2.23.1`).
- Active tests:
  - `XSCReaderTest` (typed reading of `COLLECTIONEVENT_VARIABLES`, parameterized reading of the sample `.xsc` files).
  - `parser/models/*` (`CollectionEventDefinition`, `RemoteCommand`, `VariableDefinition`, event transactions).
  - `parser/jtester/JTesterSmlParserTest`.
  - `bonder/FileParserTest`.
- Fully commented-out test files: `EqsLogsHelperTest`, `LogWriterTest`, `ScenarioBuilderTest`.
- Some active tests, such as `XSCReaderTest` and `JTesterSmlParserTest`, still reference `JTesterSmlParser` and `JTesterTools.jtesterFileReader`, which are commented out in `src/main`. They may not compile until those references are restored or removed.
- Tests read their input with relative paths such as `src/test/resources/jtester/jtester-850lt.xsc`, so run them from the module directory.
- Test resources are real-world samples: `.xsc` configurations (`src/test/resources/xsc`, `jtester`), EQS logs (`eqs`), and scenario/event files (`scenario`, `out-scenario`).
