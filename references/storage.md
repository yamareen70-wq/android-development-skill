# Room and DataStore
- Use Room for structured records, history and queries. Define entities, DAO, database, repository, indices and transactions where necessary. Use suspend writes and Flow reads. Export schemas and test migrations; never enable destructive migration without explicit approval.
- Use Preferences DataStore for simple settings, typed DataStore for structured preferences when needed. Maintain one instance per file. Use atomic updates, defaults and appropriate IO error handling.
- Do not store secrets in plain preferences or databases; use Android Keystore-backed protection where required. Minimize collected data.
