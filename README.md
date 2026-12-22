# Rick and Morty — Fabric 1.20.1 (v0.3.0)

Fan-made Minecraft mod for Fabric 1.20.1 / Java 17. Adds interdimensional gadgets, Mr. Meeseeks and small chaotic events.

## Build

Requires JDK 17 and Gradle 8.7 (Fabric Loom 1.6).

```bash
gradle build prepareModArtifact --no-daemon
```

The remapped, game-ready JAR is written to `build/libs/`; GitHub Actions copies it to `build/artifacts/` and uploads it as an Actions Artifact. The workflow runs on push, pull requests and manual dispatch.

## Portal Gun

- **Shift + right-click:** opens the destination console.
- The console is pre-filled with your current position, but X/Y/Z and the dimension ID are editable. Example IDs: `minecraft:overworld`, `minecraft:the_nether`, `minecraft:the_end`.
- Save a named coordinate, select an existing route or delete one. Up to 12 destinations are stored per player in world data.
- **Right-click:** spends one charge and opens a vertical, animated portal aperture in front of you. Walk through it to travel to the selected coordinates, including between dimensions.
- The portal remains for 10 seconds and has a visible animated vertical rift texture, a particle rim, synthesized portal SFX and an original spoken cue confirming the destination.
- The Portal Gun now has a layered 3D in-hand model and a pulsing animated item sprite.

## Mr. Meeseeks

Right-click the Meeseeks Box to summon your helper, then right-click your Meeseeks to open its command panel:

1. Chop nearby logs and bring the drops to you.
2. Harvest mature crops and replant them.
3. Guard you and attack nearby hostile mobs.
4. Collect nearby dropped items.
5. Mine nearby common ores and bring the drops to you.
6. Follow you.
7. Collect dropped food.
8. Heal you with regeneration and absorption.
9. Dance and celebrate.

The worker searches for a reachable standing position beside blocks instead of pathing into the block it wants to break. It abandons unreachable targets and selects a new reachable target rather than endlessly pushing into tree trunks. Tasks expire after two minutes; completed tasks end with particles and a voiced synthetic line. Wood/crop/ore drops are collected into the Meeseeks' cargo before it returns them, and unreachable targets are abandoned rather than endlessly retried.

## More gadgets

- **Mega Seed:** its original strong-buff / after-effect sequence is retained.
- **Cryo Emitter:** fires a direct 24-block hitscan beam with a continuous icy particle line; a living target hit receives Slowness V and 10 seconds of freezing, while nearby water at the impact point turns to ice.
- **Plumbus:** grants Haste II, Speed I and short regeneration.
- **Interdimensional Cable Remote:** triggers one of five safe random events: a small buff, a random gift, two rabbits, a short levitation glitch, or a glowing effect on nearby living entities.
- **Butter Robot:** a small robot follows you for two minutes and drops three edible butter items. It asks its own existential question, then does exactly what it was built for.
- **Butter:** a simple food item delivered by the robot.
- **Portal Fluid:** remains the refill item for the Portal Gun.
- The mod now adds a dedicated creative tab containing every custom item and the Meeseeks Box.

## Assets and audio

The item and block sprites are original hand-built pixel art at 32×32. Mr. Meeseeks and the Butter Robot use custom 64×64 Minecraft skin textures. The portal uses an 8-frame animated texture and the Portal Gun item uses a three-frame pulse animation. The Portal Gun also has a layered 3D item model. `tools/generate_textures.py` regenerates the PNG textures.

Sound files are original synthesized effects and eSpeak-generated voice cues, including Meeseeks and Butter Robot lines. They are not recordings from the television series and do not imitate the original cast; copyrighted actor recordings are not bundled. `tools/generate_sounds.py` regenerates the sound files (requires Python `numpy`, `ffmpeg` and `espeak`).

## Project layout

Java is separated into `item`, `block`, `entity`, `screen`, `network`, `world`, `registry`, `client` and `sound` packages. Textures, models, recipes and sound definitions live under `src/main/resources`.

## Publish an update to GitHub

On Windows, run `push-to-github.ps1` from this project folder. The script clones the latest remote before copying the update. If the repository already contains commits, it pushes to `upgrade/v0.3.0` so the existing default branch is not overwritten; review that branch and open a Pull Request. If the remote repository is empty, it initializes `main` directly. Git Credential Manager may ask you to sign in.
