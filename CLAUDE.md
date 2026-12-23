## Approach
- Read existing files before writing. Don't re-read unless changed.
- Thorough in reasoning, concise in output.
- Skip files over 100KB unless required.
- Do not guess APIs, versions, flags, commit SHAs, or package names. Verify by reading code or docs before asserting.

# Architectural & Modularity Rules

## Core Constraints
- **File Size:** Strictly limit all source files to **250 lines or fewer**. If a file approaches this limit, split it into cohesive sub-modules before adding new code.
- **Function Size:** Keep functions and methods under **40 lines**. Extract complex conditionals or loops into private helper functions.
- **Single Responsibility:** Never mix I/O (network requests, database queries, file reads), business logic, and presentation/UI formatting in the same file.
- **Interfaces First:** Before implementing a new feature, create the type definitions, interfaces, or abstract base classes first.

## Language-Specific Guidelines
- **Python:** Use type hints (`typing` / built-in generics) on all public functions. Keep `__init__.py` clean, exposing only the module's public API via `__all__`.
- **Kotlin:** Favor small, focused `data class` models and `interface` contracts. Keep files to one primary class or a small group of tightly related top-level extension functions.
- **TypeScript / JavaScript:** Prefer named exports over default exports to keep refactoring predictable. Isolate shared types into dedicated `*.types.ts` files to prevent circular imports.

## Claude Code Workflow & Verification
- **Plan Before Coding:** For multi-file changes, outline the proposed file tree and module boundaries first. Wait for approval before writing implementation code.
- **Self-Correction Loop:** After creating or modifying files, always run the project's linter and test suite. If a file fails complexity or line-length checks, refactor it immediately.
- **Windows Environment:** Use forward slashes `/` or cross-platform path utilities (`pathlib` in Python, `path` in Node/TS) rather than hardcoded backslashes `\`.
