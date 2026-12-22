# Rick and Morty: Multiverse Rift — Fabric 1.20.1

A large fan-made Fabric mod for Minecraft 1.20.1. Java 17.

## v0.5.0

### Multiverse dimensions
- **Citadel Fringe** — floating End Highlands, reached through the Portal Navigator.
- **Cronenberg Wastes** — a separate badlands world with its own native heavy mutants.

### Native creatures
- **Rift Stalker** — a fast hunter that roams the Citadel fringe.
- **Cronenberg Brute** — a heavy, slow mutant that hits hard.
- **Void Leech** — a small, fast parasite from the rift.
- Each has a separate pixel-art skin, custom creature model and spawn egg. Players can craft a Rift Core from their drops.

### Gadgets
- **Portal Gun** — no ammo, no charges. Shift-right-click opens the navigator; choose a dimension using the five explicit buttons and enter X/Y/Z. Right-click creates one gate, and opening another closes the previous one.
- **Portal Stabilizer** — adds 20 seconds to a nearby owned portal.
- **Singularity Grenade** — creates a gravity well that pulls nearby living mobs toward its centre.
- **Cryo Emitter** — hold right-click to fire for 4 seconds; then it overheats for 4 seconds. No ammunition.
- **Mega Seed** — Speed IV, Strength IV, Haste IV and Jump Boost IV for 90 seconds; 15 seconds of side effects afterwards.
- **Interdimensional Cable** — Shift-right-click cycles six shows. Right-click plays the selected event: Citadel hunters, Cronenberg samples, void leeches, Schwifty, a secret gift or Patrick Cabbage.
- Plumbus and Butter Robot cooldowns are reduced.

### Events
The opt-in Chaos Controller can trigger global multiverse events. It now spawns the mod's own Rift Stalker, Cronenberg Brute and Void Leech, rather than just renaming ordinary vanilla mobs.

### Portal rendering
One animated quad samples one frame at a time. The vortex core is opaque, so the view is not visible through the portal surface; only the outer area is transparent. The item itself has a newly drawn, opaque hand-held portal gun texture.

### Voice audio
Every supplied clip has its own sound event and OGG in the optional **v0.5 Voice Pack**. Install the ZIP in `.minecraft/resourcepacks` and enable it in Options → Resource Packs. Different voices are not aliased to the same OGG. The Portal Gun plays one opening voice; travel does not stack a close voice on top. Butter Robot's spoken line plays when summoned, not every time it drops butter.
