# Goroutine Leak Detector

<!-- Plugin description -->
**Goroutine Leak Detector** is a GoLand inspection that highlights `go` statements that may start goroutines without an obvious cancellation or shutdown path.

The inspection warns when a goroutine is started without an enclosing `context.Context` parameter, a preceding `WaitGroup.Add(...)`, or a nearby `done` / `stop` / `quit` channel declaration.
<!-- Plugin description end -->

## What It Checks

The plugin registers a local Go inspection named `Possible goroutine leak`.

It reports a warning for code like this:

```go
func run() {
	go worker()
}
```

The warning is suppressed when the surrounding code shows one of the supported lifecycle signals:

```go
func run(ctx context.Context) {
	go worker(ctx)
}

func run(wg *sync.WaitGroup) {
	wg.Add(1)
	go worker(wg)
}

func run() {
	done := make(chan struct{})
	go worker(done)
}
```

## Requirements

- GoLand 2024.3 or a compatible JetBrains IDE with the Go plugin installed
- JDK 21 for local development

## Development

Build the plugin:

```shell
./gradlew buildPlugin
```

Run GoLand with the plugin loaded:

```shell
./gradlew runIde
```

Run checks:

```shell
./gradlew check
```

Verify the plugin package:

```shell
./gradlew verifyPlugin
```

## Project Structure

```text
src/main/kotlin/com/github/rsoda/leakdetector/
├── GoRoutineLeakInspection.kt
└── LeakVisitor.kt
```

`GoRoutineLeakInspection` registers the IntelliJ inspection entry point.
`LeakVisitor` walks Go PSI and applies the leak heuristics.

## Publishing

The Gradle build reads the plugin description from the marked section in this README and uses `CHANGELOG.md` entries when release notes are available.

Marketplace publishing expects these environment variables:

- `PRIVATE_KEY`
- `PRIVATE_KEY_PASSWORD`
- `CERTIFICATE_CHAIN`
- `PUBLISH_TOKEN`

## License

This project is distributed under the Apache License 2.0.
