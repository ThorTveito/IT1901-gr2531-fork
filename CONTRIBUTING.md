# Commit Message Template

## Format
<type>: <Short, capitalized subject line (≤50 chars)>

[Optional body explaining what and why, wrapped at 72 chars]

---

## Rules
- Separate **subject** from **body** with a blank line
- Limit the subject line to **50 characters**
- **Capitalize** the subject line
- **Do not end** the subject line with a period
- Use the **imperative mood** in the subject line (e.g., "Add", "Fix", "Refactor")
- Wrap the body at **72 characters**
- Use the body to explain **what** and **why**, not **how**

---

## Types
- **feat:** new feature  
- **fix:** bug fix  
- **docs:** documentation  
- **style:** formatting, whitespace, etc.  
- **refactor:** code changes that don’t affect behavior  
- **test:** adding or fixing tests  
- **chore:** build or maintenance tasks  

---

## Examples

**Adding a User class**

```
feat: add User.java class to represent a participant

This class holds the user's id, name, and optional email. It will be
used by the Pool and Settlement logic to track participants in shared
expenses.
```


**Renaming a module**
```
refactor: rename module payback.core to core

Renamed the module to better reflect its purpose. Updates references
in ui/module-info.java to match the new module nam
```


**Removing a template file**
```
chore: remove payback.java template file

This template was no longer needed after implementing the User class.
```
