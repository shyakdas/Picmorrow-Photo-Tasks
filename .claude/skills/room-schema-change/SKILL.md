---
name: room-schema-change
description: Change the Picmorrow Room database safely (add/rename a column or table, change a query) with version bump, auto-migration, exported schema JSON and tests. Use whenever PhotoTaskEntity, PhotoTaskDao or AppDatabase changes.
---

# Change the Room schema

Files: `feature/phototasks/data/local/PhotoTaskEntity.kt`, `PhotoTaskDao.kt`,
`core/data/local/AppDatabase.kt`, schemas in `androidApp/schemas/com.picmorrow.core.data.local.AppDatabase/`.
Current version: check `version =` in `AppDatabase.kt` (4 when this skill was written).

## Steps

1. Edit the entity. A new non-null column needs `@ColumnInfo(defaultValue = "...")` so the
   auto-migration can fill existing rows (see `capturedAtMillis`, `isSavedToGallery`).
2. Bump `version` by one and append `AutoMigration(from = N, to = N + 1)`.
   Renames or deletes need a spec: `AutoMigration(from, to, spec = XSpec::class)` with
   `@RenameColumn` / `@DeleteColumn` on a class implementing `AutoMigrationSpec`.
3. Build once (`./gradlew :androidApp:compileDebugKotlin`) so KSP writes `androidApp/schemas/.../<N+1>.json`.
   Commit that file; never edit or delete old schema files.
4. Map the new field in `PhotoTaskRepositoryImpl.toDomain()` and in `PhotoTask` / `PhotoTaskDraft`.
5. DAO rules: functions are `suspend` or return `Flow` (keeps the DAO ready for Room KMP).
6. Tests: update `AppDatabaseTest` (unit) and `PhotoTaskDatabaseTest` (androidTest); add a migration
   test with `MigrationTestHelper` if data is transformed. Update repository fakes used by ViewModel tests.
7. Run `./gradlew testDebugUnitTest --tests '*Database*' --tests '*PhotoTaskRepositoryImplTest'`
   and `:androidApp:compileDebugAndroidTestKotlin`.

Never use `fallbackToDestructiveMigration()`: users would lose their tasks.
