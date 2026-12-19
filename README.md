# Arcana Mod (working title)

A standalone Minecraft Java mod for **NeoForge 1.21.1** where occult power behaves like Create's rotation: one shared current, **Arcana**, that you catch, route and spend across a whole build. Based on the design doc *Occult magic mod design* (v2). The name and mod id are placeholders; see [RENAMING.md](RENAMING.md).

## What's in this slice

![The slice in a dev world: a working network in front, an overdrawn one behind](docs/first-slice.png)

The first milestone from the design doc: one source, one conduit, one sigil wheel, one machine and stage 1 overdraw.

| Part | Create counterpart | What it does |
| --- | --- | --- |
| Celestial array | Water wheel | Source. 64 Ar by day; 32 to 96 Ar at night with the moon phase; dips at dawn and dusk; rain ×0.75, thunder ×0.5; nothing without open sky. Its brass ring turns to follow the sky. |
| Silver conduit | Shaft | Carries Arcana in a straight line. Pale motes travel along it away from the source; denser under heavier load. |
| Sigil wheel | Cogwheel | Carries Arcana along its axle and spins faster the more of the network's capacity is in use. Drawn with Flywheel. |
| Alembic | Mixer | First machine. Draws 16 Ar while connected and brews elixirs from reagents (10 s each at full speed). Animated with GeckoLib. |

Other pieces: silver ingot (placeholder recipe), two elixirs (Clear Sight = night vision, Featherfall = slow falling), a Ponder scene for the network ("hold W" on any part), and an empty-handed readout on any part (`Working · 16 / 64 Ar`) standing in for the seer's monocle.

### How the network works

- **Capacity vs load, no storage.** Sources add capacity in Ar, devices add load. Nothing is stored; a device works only while a source runs right now.
- **Intensity** is carried in the model but fixed at 1× in this slice, because chimes (which step it) are not built yet. A device's load is base draw × intensity.
- **States.** Every part shows Dormant, Idle, Working, Near capacity (load over 75%) or Overdrawn.
- **Overdraw stage 1** (load over capacity, after a 2 s debounce): devices slow to capacity ÷ load, sigil wheels stutter, lit parts dim, and the sources give a low sour hum. Stages 2 and 3 have their speed rules (÷ ratio², stopped) but no effects yet.
- **Chunk safety.** A network runs only while every chunk it touches is loaded; otherwise the whole network goes Dormant. Networks are rebuilt from block entities on load, never saved.

### Using it in game

1. Craft silver: iron ingot + amethyst shard (placeholder until the moonlight crucible).
2. Place a celestial array under open sky, run silver conduits from any side or its base, and end at an alembic. Sigil wheels can sit inline anywhere.
3. Use the alembic with an item to add a reagent (up to three kinds). Empty-handed use takes the elixir out; sneak to take the reagents back. Hoppers can feed it and empty it.
   - Clear Sight: glass bottle + glow berries + amethyst shard
   - Featherfall: glass bottle + feather + sugar
4. One array runs four alembics by day. Add a fifth to see stage 1 overdraw.

## Building

Needs Java 21.

```
./gradlew build              # jar in build/libs
./gradlew test               # unit tests for the network maths
./gradlew runGameTestServer  # in-world tests for the network and alembic
./gradlew runClient
```

Flywheel and Ponder are bundled inside the jar. GeckoLib must be installed alongside it.

| Dependency | Version |
| --- | --- |
| NeoForge | 21.1.268 |
| Flywheel | 1.0.7 |
| Ponder | 1.0.92 |
| GeckoLib | 4.9.6 |

## Not decided yet

These follow the draft Arcana spec and are easy to change:

- Two quantities (Load plus Intensity) rather than one current.
- All numbers (64 Ar per array, 16 Ar per alembic, thresholds at 0.75 / 1.0 / 1.25 / 1.5).
- Whole-network suspend when any chunk unloads.
- The design doc says a source needs a chime beside it to make Arcana. The milestone list leaves chimes out, so in this slice the array produces Arcana by itself.
- Source name: celestial array (sources table) vs astral lens (milestone list). This slice uses celestial array.

## Code map

- `arcana/` the network: pure maths (`ArcanaMath`, `OverdrawTracker`, unit tested), graph and ticking (`ArcanaNetworkManager`, `ArcanaNetwork`).
- `block/`, `block/entity/` the four parts.
- `recipe/` the alembic recipe type (`data/arcanamod/recipe/alembic/*.json`).
- `client/` renderers, the Flywheel visual, the mote particle and the Ponder plugin.
- `gametest/` in-world tests.
