# Optional Room template
Copy RecordStore.kt only if structured storage is needed. Configure compatible KSP, Room runtime/compiler and the Room Gradle plugin or KSP room.schemaLocation argument. Commit generated schema JSON and test migrations. Never add a second database without a domain reason. The sample record is neutral and must be adapted to real requirements. Do not enable destructive migrations.

Use a compatible Room Gradle plugin and configure `room { schemaDirectory("$projectDir/schemas") }` in the app module; alternatively configure the KSP `room.schemaLocation` processor argument. See https://developer.android.com/training/data-storage/room/migrating-db-versions#export-schemas. This optional template has not been compiled with Room in the baseline CI.
