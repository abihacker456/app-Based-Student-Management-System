# Contributing

Thanks for your interest in the Student Management System.

## Workflow

1. Fork the repository (or create a branch if you are a team member).
2. Create a branch with a clear name:
   `feature/user-management`, `fix/grade-average`, `docs/readme`.
3. Make your changes, keeping the existing package layout:
   - `model` - data classes
   - `service` - business logic and managers
   - `data` - the repository and local persistence
   - `ui` - activities, fragments, adapters and dialogs
4. Build before committing:
   ```
   gradlew.bat assembleDebug
   ```
5. Commit with a short, imperative message, e.g.:
   ```
   feat: add role editing for user accounts
   ```
6. Open a pull request describing what changed and why.

## Code style

- Java 17, four-space indentation.
- Keep classes small and give each one a single responsibility.
- Validate input in the model or service layer, not only in the UI.
- Never store plain-text passwords; the app hashes them with SHA-256.
- Use string resources for user-facing Android text.
