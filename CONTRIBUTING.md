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
- **Feat:** new feature  
- **Fix:** bug fix  
- **Docs:** documentation  
- **Style:** formatting, whitespace, etc.  
- **Refactor:** code changes that don’t affect behavior  
- **Test:** adding or fixing tests  
- **Chore:** build or maintenance tasks  
- **Wip:** work in progress
---

## Examples

**Adding a User class**

```
Feat: add User.java class to represent a participant

This class holds the user's id, name, and optional email. It will be
used by the Pool and Settlement logic to track participants in shared
expenses.
```
