# Optional capabilities
Select only what the actual app needs.
| Need | Capability | Guidance |
|---|---|---|
| Structured offline data | Room | Entities, DAO, migrations, repository |
| Preferences | DataStore | Single instance per file; typed or preferences |
| Complex dependencies | Hilt | Application annotation, modules, scopes |
| HTTP API | Retrofit or Ktor | Verify version, TLS, cancellation, errors, auth |
| Persistent deferred tasks | WorkManager | Constraints, unique work, retry/backoff |
| Documents | Storage Access Framework | Persist URI grants only when needed |
| Camera/media | CameraX or Media3 | Lifecycle, permissions, resource cleanup |
| Drawing/charts | Compose Canvas | Coordinate transforms, accessibility, gesture handling |
| Precision arithmetic | BigDecimal | Explicit rounding and scale |
| Expressions | Optional math engine | Bounded parser, structured errors, documented precision |
| Notifications | Android notification APIs | Channels and runtime permission when applicable |
Never add all capabilities automatically. Check API level and permission requirements against official Android documentation. No real credentials, unnecessary analytics or placeholder network endpoints.
