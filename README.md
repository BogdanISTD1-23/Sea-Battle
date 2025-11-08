# Stylepad MVC Pattern

---

# Styleguide

## Working with git&gitlab

❗ Please, follow [conventional commits styleguide](https://www.conventionalcommits.org/en/v1.0.0/) when working with git.

**Conventional Commits** is a lightweight convention for writing commit messages that improves readability, automation, and versioning (aligned with **Semantic Versioning**).
<type>[optional scope][!]: <description>

[optional body]

[optional footer(s)]


---

### Commit Types

| Type  | Meaning | SemVer Impact |
|-------|----------|---------------|
| **feat** | Adds a new feature | MINOR |
| **fix** | Fixes a bug | PATCH |
| **BREAKING CHANGE** / `!` | Breaking API change | MAJOR |
| **build** | Build system or dependencies | — |
| **chore** | Maintenance tasks | — |
| **ci** | Continuous integration | — |
| **docs** | Documentation changes | — |
| **style** | Code style (no logic change) | — |
| **refactor** | Code refactoring | — |
| **perf** | Performance improvements | — |
| **test** | Adding or fixing tests | — |

---

### Elements

- **Type** — noun describing purpose (required)  
- **Scope** — context in parentheses (optional)  
  _e.g._ `feat(parser): add array support`  
- **!** — indicates a breaking change  
- **Description** — short summary (required)  
- **Body** — additional context (optional)  
- **Footer** — metadata or references (optional)  
  _e.g._ `BREAKING CHANGE: env vars now take precedence`

---

### Breaking Changes

Can be indicated by:
- Adding `!` before the colon:  
  `feat(api)!: new auth flow`
- Or adding a footer:  
  `BREAKING CHANGE: config file format updated`

---

### Example Commits

```text
feat: allow provided config object to extend other configs

BREAKING CHANGE: `extends` key now used for extending other configs
```
```
docs: correct spelling of CHANGELOG
```
```
fix(parser): handle multiple spaces in string
```
```
chore!: drop support for Node 6

BREAKING CHANGE: uses JS features unavailable in Node 6
```

### Benefits
- Automatic <b>CHANGELOG</b> generation
- Automatic <b>version bumping</b> (SemVer)
- Clear communication of changes
- More <b>structured commit history</b>

### FAQ Highlights
- Use lowercase types consistently (`feat`, not `FEAT`)
- Make multiple commits if changes fit multiple types
- You can clean up commit types via `git rebase -i`
- Non-conforming commits won’t break anything — they’re just ignored by tools
- Use `revert`: type for rollback commits

<i>e.g.</i> `revert: undo feature X`

`Refs: 123abc, 456def`

---

## Codestyle

Google styleguide for Java language - https://google.github.io/styleguide/javaguide.html.
 
---

## Tasks
RecentFilesManagerTextEditorController + View
| Developers       | Tasks                        |
| -----------------| ---------------------------- |
| Bogdan           | Basic interface structure    |
| Nazar            | UIController                 |
| Nurzada          | ClipboardService             |
| Erbol Asangaziev | FileStorageService           |
| Eldos            | TextEditorController + View  |
| Erbol Zhaparov   | RecentFilesManager           |
| Taalay           | PrintController              |
| Ilgiz            | SearchService                |
| Abdurazzak       | UtilityService               |