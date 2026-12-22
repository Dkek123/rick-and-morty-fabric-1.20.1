# Rick and Morty — Fabric 1.20.1 (v0.4.0)
Minecraft Fabric mod for Java 17. A fan-made multiverse adventure with portal travel, Mr. Meeseeks, gadgets and opt-in world events.

## Build
Requires JDK 17 and Gradle 8.7 (Fabric Loom 1.6).
```bash
gradle build prepareModArtifact --no-daemon
```
The remapped, game-ready JAR is uploaded by GitHub Actions as an Artifact.

## Portal Gun
- Shift + right-click opens the navigation panel.
- Enter X/Y/Z manually or keep the current coordinates.
- Choose one of three built-in destinations using the dimension selector: Overworld, Nether, End.
- Right-click opens a vertical animated portal. Only one portal per player can exist at a time; opening another closes the previous one.
- The gun has no ammunition, charges or refill items. Walk through the portal to travel to the saved destination.

## Mr. Meeseeks
The Meeseeks Box summons a helper. Right-click the helper to choose from nine jobs: chop logs, harvest crops, guard, collect items, mine ores, follow, collect food, heal or dance. The worker searches for a reachable standing spot beside its target and saves its cargo while unloaded.

## Gadgets
- **Mega Seed:** Speed IV, Strength IV, Haste IV and Jump Boost IV for 90 seconds; Nausea, Slowness II and Weakness I for 15 seconds afterwards.
- **Cryo Emitter:** hold right-click for a continuous beam for up to 10 seconds. It freezes the target (Slowness V and freeze ticks) and directly freezes a water block it strikes. Then it overheats for 5 seconds. No ammunition.
- **Plumbus:** utility gadget.
- **Interdimensional Cable Remote:** random small events and surprises.
- **Butter Robot:** follows its owner and periodically delivers butter.
- **Multiverse Chaos Controller:** toggles a global event every 60 seconds. Events include a Citadel raid, Cronenberg mutant breach, portal storm, Pickle Rick miniboss, Schwifty broadcast, contraband drop and two rare meme easter eggs.

## Guidebook and creative tab
A Multiverse Field Guide is placed in the inventory the first time a player joins a world. It can be opened from the inventory and is also available in the mod's creative tab. All custom items and the Meeseeks Box are listed in the **Rick and Morty Gadgets** creative tab.

## Personal voice and meme audio
Copyrighted clips supplied by the user are **not committed to this public repository**. To use them locally, download `rick-and-morty-audio-resource-pack.zip` from the ChatGPT conversation, place it in `.minecraft/resourcepacks`, and enable it in Minecraft's Resource Packs menu. This resource pack overrides the mod's registered sound events with the user's own audio clips. The public GitHub build retains fallback sound assets.

## Assets
The portal renderer samples one frame at a time from the vertical sprite strip and renders a single double-sided quad to prevent translucent texture overlap. Custom item textures are 32×32 pixel art; entity skins are 64×64.
