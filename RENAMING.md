# Renaming the mod

The working name is still open, so the mod uses the placeholder id `arcanamod` and name "Arcana Mod (working title)". To rename it, say to `newid`:

1. `gradle.properties`: change `mod_id`, `mod_name` and `mod_group_id`.
2. `settings.gradle`: change `rootProject.name`.
3. `ArcanaMod.java`: change `MOD_ID`.
4. Move the Java package `com.eclipsebkb.arcanamod` to match the new group id (an IDE's package rename does this in one step).
5. Rename the resource folders `assets/arcanamod` and `data/arcanamod` to `assets/newid` and `data/newid`.
6. Replace `arcanamod:` with `newid:` in every JSON file under `src/main/resources`, and the `arcanamod.` prefix in `lang/en_us.json`.
7. Regenerate `assets/<id>/ponder/arcana_network.nbt` and `data/<id>/structure/plate.nbt` (they store block ids), or open them in an NBT editor and replace `arcanamod:`.

Changing the id after release breaks existing worlds, so do it before the first public build. Avoid "Occultism", which is an existing mod.
