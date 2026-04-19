# 🛡️ module-guard

> A Gradle plugin that enforces Clean Architecture module boundaries in multi-module projects — failing the build the moment a boundary is crossed.

![Gradle Plugin Portal](https://img.shields.io/gradle-plugin-portal/v/io.github.droidmaxi.module-guard?label=Gradle%20Plugin%20Portal)
![License](https://img.shields.io/github/license/droidmaxi/module-guard)

---

## The Problem

In a multi-module project, nothing stops a developer from accidentally adding a dependency that violates your architecture. For example, in a Clean Architecture setup:

```
domain   ← should never depend on data or app
data     ← should never depend on app
app      ← can depend on data and domain
```

Gradle itself does not enforce these boundaries. Without a guardrail, a single `implementation(project(":data"))` added to `domain/build.gradle.kts` silently compiles and ships — breaking your architecture.

**`module-guard` catches this at build time, before it reaches code review or production.**

---

## Installation

Add the plugin to your `settings.gradle.kts`:

```kotlin
pluginManagement {
    repositories {
        gradlePluginPortal()
    }
}
```

Apply it in the module you want to enforce rules on:

```kotlin
// domain/build.gradle.kts
plugins {
    id("io.github.droidmaxi.module-guard") version "1.0.0"
}
```

---

## Configuration

Use the `moduleGuard {}` extension block to declare which modules the current module is forbidden from depending on:

```kotlin
// domain/build.gradle.kts
plugins {
    id("io.github.droidmaxi.module-guard") version "1.0.0"
}

moduleGuard {
    module(
        name = "domain",
        cannotDependOn = listOf("data", "app")
    )
}
```

```kotlin
// data/build.gradle.kts
plugins {
    id("io.github.droidmaxi.module-guard") version "1.0.0"
}

moduleGuard {
    module(
        name = "data",
        cannotDependOn = listOf("app")
    )
}
```

```kotlin
// app/build.gradle.kts
// app can depend on anyone — no moduleGuard block needed
plugins {
    id("io.github.droidmaxi.module-guard") version "1.0.0"
}
```

---

## Usage

Run the check for a specific module:

```bash
./gradlew :domain:checkModuleGuard
```

Run checks across all modules at once:

```bash
./gradlew checkModuleGuard
```

Or run as part of the standard Gradle verification lifecycle — `checkModuleGuard` is automatically wired into Gradle's `check` task, so it runs alongside your unit tests and lint checks without any extra configuration:

```bash
./gradlew check
```

---

## Build Output

**✅ No violations:**

```
> Task :domain:checkModuleGuard
BUILD SUCCESSFUL
```

**❌ Violation detected:**

```
> Task :domain:checkModuleGuard FAILED

Dependency rule violation in module: 'domain'
  [domain] -> [data] via configuration 'implementation'

See full report at: /your/project/domain/build/reports/module-guard/report.txt
```

---

## Report File

Every run writes a full report to:

```
<module>/build/reports/module-guard/report.txt
```

The report is written on every run — whether violations are found or not — giving you a reliable paper trail for CI.

**Clean run:**
```
Dependency rule check for module: domain
Checked at: 2024-01-15T10:30:00

No violations found.
```

**Run with violations:**
```
Dependency rule check for module: domain
Checked at: 2024-01-15T10:30:00

VIOLATIONS FOUND:
  [domain] -> [data] via configuration 'implementation'
  [domain] -> [app] via configuration 'compileOnly'
```

---

## How It Works

`module-guard` inspects all dependency declaration configurations for each module and checks declared project dependencies against the configured forbidden list. It leverages Gradle's incremental build system — the task only re-runs when the module's declared dependencies actually change, keeping your build fast.

The following configurations are checked for violations:

| Configuration | Checked |
|---|---|
| `implementation` | ✅ |
| `api` | ✅ |
| `compileOnly` | ✅ |
| `runtimeOnly` | ✅ |
| `compileOnlyApi` | ✅ |

---

## Requirements

| | Minimum version |
|---|---|
| Gradle | 7.0+ |
| Java | 11+ |

---

## License

MIT License. See [LICENSE](LICENSE) for details.