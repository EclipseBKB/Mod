# Arcana Mod (working title)

A standalone Minecraft Java mod for **NeoForge 1.21.1** where occult power behaves like Create's rotation: one shared current, **Arcana**, that you catch, route and spend across a whole build. Based on the design doc *Occult magic mod design* (v2). The name and mod id are placeholders; see [RENAMING.md](RENAMING.md).

## What's in the mod so far

![Chimes in a dev world: a working network in front (the left chime is damped with felt), an overdrawn one behind with spirits gathering](docs/chimes-and-veil.png)

The first milestone (one source, one conduit, one sigil wheel, one machine) plus chimes and tuning, a second source (the geode resonator and its earth current) and silver by moonlight, all from design doc v2.

| Part | Create counterpart | What it does |
| --- | --- | --- |
| Celestial array | Water wheel | Source. Catches a vibration from the sky but makes nothing on its own: it needs a **chime beside it**. 64 Ar by day; 32 to 96 Ar at night with the moon phase; dips at dawn and dusk; rain ×0.75, thunder ×0.5; nothing without open sky. Hums its favoured note now and then. |
| Geode resonator | Water wheel | Second source: amethyst clusters on an iron frame. Like the array it needs a **chime beside it**. Must be built underground: nothing under open sky or at Y 64 and up; 16 Ar just below Y 64, rising 0.4 Ar per block deeper to 64 Ar from Y -57 down. Steady, no day/night or weather swings. Its Arcana powers anything, and it is also **earth current** (see below). Glows and sheds violet sparks while running. |
| Chime | Cogwheel | Turns a source's vibration into Arcana and drives the chimes beside it, stepping intensity by pitch. Connects on every side. Swings and strikes; its sound is the network's readout. |
| Silver conduit | Shaft | Carries Arcana in a straight line. Pale motes travel along it away from the source; denser under heavier load. |
| Sigil wheel | Cogwheel | Carries Arcana along its axle and spins faster the more of the network's capacity is in use. Drawn with Flywheel. |
| Alembic | Mixer | First machine. Draws 16 Ar × intensity while connected and brews elixirs (10 s each at 1×, faster at higher intensity). Animated with GeckoLib. |

Crucible (not part of any network): iron ingots left in it under the night sky slowly turn to **silver**. There is no silver ore and no crafting recipe for silver.

Tools: **tuning fork** (use on a chime to step its pitch, sneak to step down; use on a source to hear its note clearly) and **felt damper** (use on a chime to silence it without breaking the network; sneak-use with an empty hand to take it off). Other pieces: two elixirs (Clear Sight = night vision, Featherfall = slow falling), two Ponder scenes ("hold W" on any part), and an empty-handed readout on any part (`Working · 21 / 64 Ar · 1.33× intensity · High C`) standing in for the seer's monocle.

### How the network works

- **Source → vibration → chime → Arcana.** A source only adds capacity with a chime beside it. A chime on the source's **favoured note** catches 100%, the same note in another octave 75%, any other pitch 50%. Each world seeds its celestial arrays' favoured note from one of the three middle pitches; players find it by ear (the array hums it, and a tuning fork makes it ring out).
- **Five pitches**: low C, low-middle G, middle C, high-middle G, high C (relative frequencies 0.5, 0.75, 1, 1.5, 2, so every pairing is an octave, fifth or fourth). The tuning fork knows the three middle pitches; low and high C are for later discoveries, and for now only creative players can tune to them.
- **Intensity is real.** A chime driving the chime directly beside it multiplies intensity by their pitch ratio, like a gear ratio: an octave up doubles it, an octave down halves it. Conduits, wheels and a chime fed by a conduit pass it on unchanged. A device's load is base draw × intensity and it works that much faster. Intensity is clamped to 0.25×–4×.
- **Out of tune.** If two paths reach a part at different intensities (for example two sources joined through a chime step), the network will not run and its chimes ring sour, like Create refusing two motors at different speeds. Nothing breaks; retune or remove a link.
- **Earth current.** A geode resonator's capacity counts as earth current on top of being ordinary Arcana. Devices can be marked as earth-current-only (the stone homunculus will be the first): they run only while the network's earth current covers their combined draw, and other sources can't stand in. The readout shows `· 40 Ar earth current` on a network that has some. No device uses it yet; the hook is `needsEarthCurrent()` plus `ArcanaSnapshot.earthCurrentRuns()`.
- **Capacity vs load, no storage.** Nothing is stored; a device works only while a source runs right now.
- **States.** Every part shows Dormant, Idle, Working, Near capacity (load over 75%) or Overdrawn.
- **Chunk safety.** A network runs only while every chunk it touches is loaded; otherwise the whole network goes Dormant. Networks are rebuilt from block entities on load, never saved.

### Chime sound and animation

- **The sound is the readout.** A healthy network keeps a quiet resonance on a shared 4-second beat. Chimes strike a full, clear ring only when something changes (the network starts up, a chime is retuned), and the ring travels from chime to chime outward from the source. When strain sets in they strike a sour ring.
- **Strain detunes.** Near capacity the chimes sag about half a semitone flat and the resonance wobbles and skips beats; overdrawn they sag further (a semitone at stage 1, more at stages 2 and 3).
- **Swing.** Each chime swings towards the neighbour it drives. High chimes swing fast in short arcs, low ones slow and long; heavier load swings wider; strain knocks swings out of step. Low chimes are drawn longer than high ones.
- **Servers.** Rings are block events, so every nearby player hears the same strike; sounds fade with distance, sit on the shared beat, and each client plays at most four chime sounds per tick. A felt damper mutes a chime completely.

### Silver by moonlight

![A geode resonator under a deepslate roof with its chime, conduit and alembic, and a crucible under the night sky with moonlight settling into it](docs/geode-resonator-and-crucible.png)

- Use a crucible with iron ingots to put up to 8 in. At night, under open sky and out of the rain, the iron "drinks the moon": one ingot turns to silver every minute at full moon, down to every four minutes at new moon. Pale motes drift into the crucible while it works, and it chimes as each ingot turns.
- Use it empty-handed to take the silver (or, with none ready, to see how it's going and why it's stalled). Sneak-use empty-handed to take the iron back (the ingot in progress loses its progress).
- Hoppers can feed iron in and pull silver out; comparators read how much silver is waiting.
- Only works in a world with a moon (not the Nether or the End).

### Overdraw thins the veil

Stages start when load passes 1.0×, 1.25× and 1.5× capacity, each after a 2 s debounce.

1. Devices slow to capacity ÷ load, sigil wheels stutter, lit parts dim, chimes sag flat and ring sour, and a faint vignette closes in.
2. Devices slow to ÷ ratio². Whispers start around the network, sigils flicker, and dark shapes appear at the edge of vision and vanish when looked at. The vignette deepens.
3. Devices stop. Pale spirits manifest and drift around the network until the load drops.

All veil effects are client-side particles, sounds and a screen overlay: they can't break blocks, take items or undo progress, and cost the server nothing.

### Using it in game

1. Craft a crucible (seven bricks in a U), put iron ingots in it and leave it under the night sky. Collect the silver in the morning.
2. Craft a chime (dark oak planks around a chain and a silver ingot) and a tuning fork (silver in a fork shape). Felt dampers: any wool + string.
3. Place a celestial array under open sky with a chime beside it. Listen to the array (or hit it with the fork) and tune the chime to match. Run silver conduits on and end at an alembic. Sigil wheels can sit inline anywhere.
4. Put a second chime after the first and tune it higher to step up intensity: the alembic brews faster and draws more.
5. Use the alembic with an item to add a reagent (up to three kinds). Empty-handed use takes the elixir out; sneak to take the reagents back. Hoppers can feed it and empty it.
   - Clear Sight: glass bottle + glow berries + amethyst shard
   - Featherfall: glass bottle + feather + sugar
6. One array on its favoured note runs four alembics at 1× by day. Add more to walk through the overdraw stages.
7. Underground, craft a geode resonator (three amethyst shards over iron, an amethyst block and polished deepslate) and give it a chime too. Its favoured note is seeded separately from the array's, so tune by ear again. Deeper is stronger.

## Building

Needs Java 21.

```
./gradlew build              # jar in build/libs
./gradlew test               # unit tests for the network maths
./gradlew runGameTestServer  # in-world tests for the network, chimes, alembic, resonator and crucible
./gradlew runClient          # add -PquickPlay=<world> to jump into a world in run/saves
```

Flywheel and Ponder are bundled inside the jar. GeckoLib must be installed alongside it.

| Dependency | Version |
| --- | --- |
| NeoForge | 21.1.268 |
| Flywheel | 1.0.7 |
| Ponder | 1.0.92 |
| GeckoLib | 4.9.6 |

## Not decided yet

These are guesses or follow the draft Arcana spec, and are easy to change:

- Two quantities (Load plus Intensity) rather than one current.
- All numbers: 64 Ar per array, 16 Ar per alembic, thresholds at 0.75 / 1.0 / 1.25 / 1.5, chime efficiency 100 / 75 / 50%, detune amounts, intensity clamp 0.25×–4×.
- Favoured notes are seeded per world. The design doc doesn't say whether they're fixed or per world.
- A source's own chime runs at 1×, and two sources joined through a net chime step put the network out of tune (Create's rule for motors).
- Chime-to-chime stepping only counts for chimes directly beside each other; a chime fed by a conduit passes intensity unchanged.
- Low and high C have no discovery yet; only creative players can tune to them.
- Stage 3 spirits are particles, not entities.
- Whole-network suspend when any chunk unloads.
- Sounds use vanilla sound files under the mod's own sound events. A separate volume slider for the mod's sounds needs a custom sound category, which is not done yet.
- Geode resonator: must sit below Y 64 with no open sky; 16 to 64 Ar by depth; a chime is needed like any source. It isn't yet tied to actual amethyst geodes nearby. The doc's "built over lava" Nether variant (for the netherite homunculus) isn't built.
- Earth current is a share of the network's capacity, not a separate network: earth devices also count against the whole network's load.
- Silver: one ingot a minute at full moon, four times slower at new moon, nothing by day or in rain; up to 8 iron at a time. Crucible recipe: seven bricks. Resonator recipe: amethyst shards, iron, an amethyst block, polished deepslate.
- The silver clues (tarnished fittings in the first ruin, the grimoire note about iron that "drinks the moon") need ruins and the grimoire, which don't exist yet.
- Source name: celestial array (sources table) vs astral lens (milestone list). This uses celestial array.

## Code map

- `arcana/` the network: pure maths (`ArcanaMath`, `OverdrawTracker`, `Pitch`, `IntensitySolver`, unit tested), graph and ticking (`ArcanaNetworkManager`, `ArcanaNetwork`), and `VeilTracker` for client veil effects.
- `block/`, `block/entity/` the Arcana parts (sources share `VibrationSourceBlockEntity`) and the crucible. `item/` the tuning fork, felt damper and elixirs.
- `recipe/` the alembic recipe type (`data/arcanamod/recipe/alembic/*.json`).
- `client/` renderers, Flywheel visuals (sigil wheel, chime), particles (motes, shades, spirits), the veil effects and vignette (`ClientVeil`) and the Ponder plugin.
- `gametest/` in-world tests.
