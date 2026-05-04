# Goroutine Leak Detector

Плагин для GoLand, который статически анализирует Go-код и предупреждает о горутинах, которые могут привести к утечке памяти.

## Что находит

Плагин помечает вызов `go func()`, если в области видимости нет ни одного из следующих механизмов остановки:

- `context.Context` в параметрах родительской функции
- `sync.WaitGroup` с вызовом `.Add()` перед горутиной
- канал завершения (`done`, `stop`, `quit`, `doneCh`, `stopCh`)

### Найдёт (предупреждение):

```go
// Горутина без какого-либо stop-сигнала
func processRequests() {
    go func() {
        for {
            doWork()
        }
    }()
}
```

```go
// Горутина внутри функции без контекста
func startWorker() {
    go func() {
        heavyTask()
    }()
}
```

### Не найдёт (всё ок):

```go
// Есть context.Context — горутину можно остановить
func run(ctx context.Context) {
    go func() {
        select {
        case <-ctx.Done():
            return
        }
    }()
}
```

```go
// Есть WaitGroup
func process() {
    var wg sync.WaitGroup
    wg.Add(1)
    go func() {
        defer wg.Done()
        doWork()
    }()
    wg.Wait()
}
```

```go
// Есть done-канал
func listen() {
    doneCh := make(chan struct{})
    go func() {
        <-doneCh
    }()
}
```

## Установка

1. Скачай последний релиз `.zip` из [Releases](../../releases)
2. В GoLand: **Settings → Plugins → ⚙️ → Install Plugin from Disk**
3. Выбери скачанный `.zip` и перезапусти GoLand

## Сборка из исходников

Требования: JDK 17+, GoLand 2024.3+

```bash
git clone https://github.com/RSODA/gorutine-leak-detector.git
cd gorutine-leak-detector
./gradlew buildPlugin
```

Плагин появится в `build/distributions/`.

## Стек

Kotlin · IntelliJ Platform SDK · Go PSI API
