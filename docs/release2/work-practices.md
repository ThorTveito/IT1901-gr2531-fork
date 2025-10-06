# Work practices

## Table of Contents

- [Team Organization](#team-organization)
- [Issue Management System](#issue-management-system)
- [Version Control Strategy](#version-control-strategy)
- [Code Review Process](#code-review-process)
- [Communication Practices](#communication-practices)
- [Quality Assurance](#quality-assurance)
- [AI-Assisted Development](#ai-assisted-development)

## Team Organization

In terms of work practices, our team follows a structured workflow to maintain organization and ensure smooth collaboration.

## Issue Management System

We divide tasks by creating issues in our project management tool, both individual issues and by pairs/trios, which clearly define objectives, deadlines, and responsibilities. For example, we created separate issues for implementing the core PayBack entities (User, Pool, Expense), the JSON persistence layer, and the JavaFX UI controllers.

## Version Control Strategy

Each issue is then implemented in a separate branch in our version control system, allowing us to work independently without interfering with others' code. Once a feature or fix is complete, the branch is reviewed and merged into the dev branch and before the deadline into the main branch. Before we merge into the main branch, we ensure that everything we merge is correct.

## Code Review Process

We use this workflow as it works good for us and because it is considered a good practice in software development because it reduces conflicts, improves traceability, and makes it easier to revert changes if something goes wrong. For instance, when we encountered issues with TestFX configuration, we could easily identify and revert the problematic commit without affecting other development work.

## Communication Practices

In addition to this, we follow other common practices such as writing clear commit messages, documenting code when necessary, and performing regular meetings with the group to ensure that everyone in the group knows their responsibility and upcoming tasks. When it comes to collaboration between meetings we communicate via GitHub and update each other on things that need to be done in addition to discussing and helping each other.

## Quality Assurance

## AI-Assisted Development

By combining these work practices with AI-assisted development, we can maintain a high standard of code quality, ensure smooth collaboration, and efficiently manage both development and testing tasks throughout the project.
