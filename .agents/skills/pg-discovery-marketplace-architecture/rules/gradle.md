# Gradle Tasks & Build Guidelines

## 1. No Automatic Post-Task Execution
- Do **not** run Gradle commands automatically after editing files, modifying resources, or completing a task.
- Android builds are resource-intensive and require user confirmation modals in the IDE. Unsolicited runs waste significant time and interrupt the user workflow.

## 2. Explicit User Request Only
- Only execute Gradle commands when the user explicitly asks to run a build, compilation, or test check.

## 3. Flavor-Specific Tasks
- This project configures multiple product flavors (`dev`, `prod`, `staging`).
- Generic task names like `compileDebugKotlin` will fail with ambiguity errors.
- Always use the explicit flavor task:
  - Compile: `./gradlew compileDevDebugKotlin`
  - Unit Tests: `./gradlew testDevDebugUnitTest`
  - Lint: `./gradlew lintDevDebug`
- Never chain compilation with unit tests or lint unless specifically asked.
