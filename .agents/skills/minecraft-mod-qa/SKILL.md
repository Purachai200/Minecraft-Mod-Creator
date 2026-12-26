---
name: minecraft-mod-qa
description: Pre-release quality assurance, bug-prevention checklist, and automated in-game verification runbook for Minecraft 1.20.1/1.21.1 Forge & NeoForge mods. Use before building or uploading any mod release to CurseForge/Modrinth to catch silent regressions, stat overwrites, friendly-fire bugs, NBT save/load bugs, and visual glitches.
---

# Minecraft Mod Pre-Release QA & Verification Standard

Follow this checklist for **every** mod feature or bugfix before presenting a build or uploading to CurseForge/Modrinth. Never rely solely on `gradlew build` passing.

## 1. Static Code Audit (Before Compiling)
Check these high-frequency Minecraft mod bug classes in every touched file:
- **Periodic Stat Overwrites**: Check every `tick()` / `applyConfigStats()` / attribute sync loop to confirm new HP, Shield, Speed, or Damage buffs are not silently overwritten 1 second later.
- **NBT Save/Load Integrity**: Verify every new synced field (`EntityDataAccessor`) is saved in `addAdditionalSaveData` and restored in `readAdditionalSaveData` without resetting damaged HP to full or clamping away upgraded Max HP.
- **Side Safety (`isClientSide`)**: Ensure client-only classes (`Minecraft`, `GuiGraphics`, `KeyMapping`, `Screen`) are never referenced from common/server paths, and packet handlers validate ownership, distance, and `null` entities on the server thread (`enqueueWork`).
- **Friendly-Fire & Griefing Guards**: Autonomous AI, projectiles, AoE blasts, and melee sweeps must exclude the entity itself, passengers, registered owner (`OwnerUUID`), and allied entities (`isAlliedTo`).
- **Optional Mod Compatibility**: Soft integrations (JEI, Jade, Curios, cross-mod hooks) must use `compileOnly` + annotation/reflection gating so the mod launches cleanly **without** the optional mod installed.

## 2. Build & Automated Tests
1. **Clean Build + Reobf**: Run `./gradlew build --no-daemon` and verify the target `.jar` exists in `build/libs/` with the expected version and no compilation errors.
2. **Unit Tests (when present)**: Run `./gradlew test --no-daemon` and verify 0 failures.
3. **Live In-Game Automated Verification (`runClient`)**:
   - Run a scripted scenario (e.g. `TITAN_AUTOTEST=<name>` or `OBSOLETE_AUTOTEST=<name>`) that boots the real Forge client + integrated server and asserts:
     - Every new mechanic triggers and produces measurable state changes (exact HP/Shield/Attribute values, movement delta, combat damage dealt, recipe count).
     - Periodic loops (`tickCount % 20`) preserve upgraded values after >= 25 ticks.
     - Negative/safety invariants hold (e.g. owner takes 0 friendly-fire damage, STANDBY stays stationary, downgrade clamps HP safely).
   - Inspect `run/logs/latest.log` for **zero** `ERROR` or uncaught `Exception` lines related to the mod.
4. **Regression Check**: Run at least one existing regression scenario (e.g. `TITAN_AUTOTEST=issues`) when touching core entity/physics/input classes.

## 3. Visual Evidence & Human Review Gate
- Capture in-game screenshots of every new HUD element, model/armor toggle, or AI behavior.
- Inspect every captured screenshot directly via `read_file` to verify no overlapping HUD text, broken poses, missing textures, or obstructed camera views.
- **Mandatory Gate**: Present a concise QA report (test PASS/FAIL table + screenshots + known risks) to the user for approval **before** uploading any `.jar` to CurseForge or Modrinth.
