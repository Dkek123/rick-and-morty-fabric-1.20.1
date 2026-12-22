# Rick and Morty: Multiverse Rift — Fabric 1.20.1

A fan-made Minecraft Fabric mod for Minecraft 1.20.1. Java 17.

## v0.6.0 — Rift Mutation Update

### Creatures that fight differently
- **Rift Stalker** — a fast ambusher that can blink behind a distant target.
- **Cronenberg Brute** — a heavy mutant with a ground-slam shockwave and knockback.
- **Void Leech** — leaps at prey, poisons it and heals itself after a bite.
- The three creatures now have distinct pixel-art skins and different silhouettes/animations. The boss uses a separate Pickle Rick skin.

### Cronenberg laboratory dungeon
- The Interdimensional Cable can open a three-section laboratory encounter.
- The last room contains a 260-HP prototype boss. At half health it enters a parasite phase and releases Void Leeches.
- The laboratory chest contains diamonds, golden apples, netherite scraps, a Singularity Grenade, Mega Seed and a Cronenberg Mutagen.
- Defeating the boss drops 1–2 **Cronenberg Mutagens**. Use one for a random strong mutation, with nausea and hunger as side effects.

### Meeseeks work
- **Mine ore** now shows block-breaking stages and takes time instead of instantly removing the block.
- A new **Dig a tunnel** order makes a 1×2 tunnel up to ten blocks long. The Meeseeks checks for solid floor and refuses block entities, liquids and unbreakable/hard blocks.

### Butter and robot
- Butter can be used on a living target to apply eight seconds of slippery movement and a small shove.
- Butter Robot uses its own compact robot model, with an antenna and butter tray, instead of a scaled player rig.
- The robot delivers butter sooner; Plumbus, Cable and Singularity Grenade cooldowns are shorter.

### Interdimensional Cable and reality glitches
- The six channels are now short playable scenes: a Citadel hunt, a laboratory dungeon, a Void Leech nursery, a Schwifty dance broadcast, a hidden cache and Patrick with the cabbage.
- The Patrick scene uses a rabbit that ignores the cabbage; the secret-cache scene hides a chest nearby instead of throwing random loot at the player.
- Get Schwifty uses the full 29.5-second supplied track exactly once; the visual dance broadcast lasts 30 seconds, with note particles and temporary movement effects.
- Broadcasts can trigger a local visual signal glitch: shifting scanlines, brief color interference and corrupted channel labels. This imitates a glitched broadcast; it does not switch Minecraft's resource pack.

### Portal safety and sound
- Portal destinations are checked before teleporting. If the stored coordinates hang over the void, the gate searches for a nearby solid landing surface; if none is found, the gate stays open and warns the player.
- Voice and event sounds are positioned on the player or entity rather than left at the block where the action began.
- The supplied Rick and Morty voice clips are mapped to their sound events.

### Removed
- The unused Portal Stabilizer and generic Rift Core have been removed. Boss loot now has a direct use rather than being another crafting token.

## Building
Run `./gradlew build` with Java 17. The resulting remapped mod JAR is in `build/libs`.
