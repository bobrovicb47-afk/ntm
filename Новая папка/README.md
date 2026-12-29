# NTM Progression (Minecraft 1.12.2 Forge)

A progression, quest tree, and skill tree addon mod inspired by **Hbm's Nuclear Tech Mod - Extended Edition**.

## Features
- **Interactive Quest Tree & Skill Tree GUI** (press `G` or craft and right-click the **Nuclear Progression Codex**).
- **Step-by-step progression** with prerequisites, visual connection lines, task tracking, and claimable rewards (Skill Points, XP levels, items).
- **Passive Skill Tree** spending earned Skill Points on permanent perks (`MAX_HEALTH`, `MOVE_SPEED`, `ATTACK_DAMAGE`, `HASTE_AURA`, `REGEN_AURA`, `ORE_BONUS_XP`, `APEX_AURA`).
- **Safe NTM Compatibility**: uses Forge OreDictionary names (`ore:ingotSteel`, `ore:ingotCopper`, `ore:ingotLead`, `ore:ingotTitanium`, `ore:ingotUranium`) and safe `ForgeRegistries.ITEMS` lookups so it never crashes if a specific registry ID differs in `_NTM-Extended-1.12.2-3.0.3.jar`.
- **External JSON Configuration**: on first launch, default files are copied to `config/ntmprogression/quests.json` and `config/ntmprogression/skills.json`. You can add exact `hbm:<item_name>` IDs from your NTM-Extended JAR and run `/ntmprog reload`.

## Commands
- `/ntmprog status` — shows your Skill Points, claimed quests, and unlocked skills.
- `/ntmprog reload` *(OP)* — reloads `quests.json` and `skills.json`.
- `/ntmprog addsp <amount> [player]` *(OP)* — grants Skill Points.
- `/ntmprog complete <questId> [player]` *(OP)* — completes a quest.
- `/ntmprog reset [player]` *(OP)* — resets progression.

## Building the JAR
Requirements: **JDK 8** (required for Minecraft 1.12.2 / ForgeGradle 5.1) and Gradle wrapper or Gradle installed locally.

1. Extract this archive.
2. (Optional) Place `_NTM-Extended-1.12.2-3.0.3.jar` into `libs/` and uncomment the `compileOnly` line in `build.gradle` if you want to reference NTM classes directly.
3. Run:
   ```bash
   gradle build
   ```
   (Or run `gradle wrapper` once if you want `./gradlew` scripts.)
4. The compiled mod JAR will appear in `build/libs/NTMProgression-1.12.2-1.0.0.jar`. Drop it into your `mods/` folder alongside `_NTM-Extended-1.12.2-3.0.3.jar`.

## Supported Task Types in `quests.json`
- `ITEM_HAVE` (`target`: `"modid:item"` or `"ore:ingotSteel"`, optional `"consume": true`)
- `ITEM_CRAFT` (`target`: `"modid:item"` or `"ore:..."`)
- `BLOCK_MINE` (`target`: `"modid:block"`)
- `ENTITY_KILL` (`target`: `"modid:entity"`)
- `EXPERIENCE_LEVEL` (`amount`: target XP level)
- `DIMENSION_VISIT` (`target`: `"-1"` for Nether, `"1"` for End, etc.)
