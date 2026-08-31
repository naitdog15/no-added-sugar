# CLAUDE.md — no-added-sugar (`noaddedsugar`)

Split out of the `temog-port` monorepo (`modern_1.20.1`) at commit `1cedd534`. One repo = one write
boundary: **never write to sibling repos**, and never write to the read-only original workspace at
`Temog3Workspace/temog-port` (no trailing dash).

## Identity

**Not Mine Legacy: No Added Sugar** is a **Vanilla Backport extension** — it brings post-1.20.1 vanilla
features back to 1.20.1. Its core content is the new **baby animal models** and **per-variant baby
textures** that newer Minecraft gave to mobs which had none, plus the matching baby sounds, names, and
a handful of growth/AI behaviours.

Concretely:
- **Bespoke baby meshes** backported from newer vanilla (26.1.2 / NeoForge 26.x geometry) — piglet,
  calf, chick, lamb, kid, cria, foal, camel calf, turtle, panda, polar bear, fox, bee, sniffer,
  axolotl, strider, hoglin, kitten, puppy, duckling, squid, dolphin, rabbit, armadillo, bear cub.
- **Per-variant baby textures**, so a baby inherits its parent's variant skin rather than a
  scaled-down generic one.
- **Ageable-ness added where vanilla had none** (`SquidAgeableMixin`, `DolphinAgeableMixin`,
  `TwilightHostileWolfAgeableMixin`).
- **A full rabbit re-model** (`BetterRabbitModel` / `BabyRabbitModel`) replacing vanilla's rabbit.

Everything ships as **mixins** (108 declared: 25 common + 83 client) over vanilla and third-party
entity classes. There is no forked entity code.

## Dependency model

| Mod | Required? | Why |
|---|---|---|
| `notminelegacy` | **MANDATORY** (`mandatory=true`, ordering AFTER) | core; `EarlyModCheck` lives there |
| `forge`, `minecraft` | mandatory | platform |
| `buildingbridges` | optional, side=BOTH | preferred variant resolver; **hard-imported** by the bear-cub + Aerbunny model-swap pipelines |
| `vanillabackport` | optional, side=CLIENT | biome pig/cow variants; armadillo |
| `quark` | optional, side=BOTH | Quark's own variants; foxhound + shiba babies |
| `buzzier_bees` | optional, side=CLIENT | baby Moobloom |
| `naturalist` | optional, side=BOTH | duckling + bear cub |
| `twilightforest` | optional, side=BOTH | TF wolves + Dwarf Rabbit |
| `aether` / `aether_ii` / `aetherii` | optional, side=BOTH | FlyingCow, Phyg, Aerbunny |

**The optional mods are genuinely optional.** With no variant source present, pigs/cows render vanilla
and nothing breaks. Two mechanisms enforce that:

1. **`NoAddedSugarMixinPlugin`** (`mixin/NoAddedSugarMixinPlugin.java`) — an `IMixinConfigPlugin` that
   gates every mixin behind `EarlyModCheck.isModLoadedEarlySafe(<modid>)`. Named sets:
   `ALWAYS_APPLY` (plain vanilla backports, no gate), `MOOBLOOM_MIXINS`, `DUCK_MIXINS`,
   `BEAR_CUB_MIXINS`, `QUARK_MIXINS`, `AETHER_MIXINS`, `AERBUNNY_MODEL_SWAP_MIXINS`,
   `VANILLABACKPORT_MIXINS`, `TWILIGHTFOREST_MIXINS`. The default fallthrough requires
   **vanillabackport OR quark** (the pig/cow variant babies).
2. **Reflection resolvers** in `compat/` — cross-mod state is read by name/ResourceLocation rather
   than by import wherever a hard import would drag an absent class in.

**Two gates require TWO mods** because the gated classes hard-import BuildingBridges types:
- `BEAR_CUB_MIXINS` → `naturalist` AND `buildingbridges` (imports `IBearTameCompanion`,
  `NaturalistBearDevourHoneyGoal`)
- `AERBUNNY_MODEL_SWAP_MIXINS` → an Aether AND `buildingbridges` (imports `AerbunnyAnimation`)

If you add a mixin that imports a third-party or sibling type, **you must add it to a gated set** —
an ungated mixin that touches an absent class is a hard classload crash, not a silent skip.

### How dependency jars are consumed

Siblings are consumed **as built artifacts, never as copied source**. `stageRunMods` scans
`run/mods_raw/*.jar` and publishes each into a local flat Maven repo under the coordinate
`local.runmods:<modid>:<version>`, **parsed from the filename** — so a sibling jar must be named
exactly `<modid>-1.0.0.jar` or resolution fails. Third-party jars are declared as
`compileOnly fg.deobf(files('run/mods_raw/<exact name>'))`, which resolves the literal file: a missing
jar fails `compileJava`.

See **`DEV_JARS.md`** for the full jar list, sources and sha256s. Note `buildingbridges-1.0.0.jar` is
currently the **seed bootstrap jar** from `_tools/seed-jars/` — NAS and BB are a compile-time cycle and
the seed jar is what breaks it.

## Build & run

Requires JDK 17+ available to the toolchain. Gradle daemon is disabled by default.

```powershell
# 0. one-time: populate run/mods_raw per DEV_JARS.md, and run/eula.txt if you want a server
.\gradlew.bat stageRunMods --offline        # publish run/mods_raw into the local flat repo
.\gradlew.bat compileJava --offline         # drop --offline if a dependency isn't cached
.\gradlew.bat build --offline               # -> build/libs/noaddedsugar-1.0.0.jar
.\gradlew.bat runClient                     # interactive
.\gradlew.bat runServer                     # --nogui, wired in build.gradle
```

`stageRunMods` is wired as a dependency of every `JavaCompile` and of `runClient`/`runServer`/
`runData`/`runGameTestServer`, so it normally runs itself — invoke it directly only when debugging
jar staging.

Verify a dependency actually resolved (the `_mapped_official_1.20.1` suffix is the deobf proof):

```powershell
.\gradlew.bat dependencies --configuration compileClasspath --offline --console=plain |
  Select-String 'local.runmods'
```

### Gradle concurrency

The workspace shares one Gradle cache. Before any gradle invocation, acquire `_tools/.gradle-slot-A`
or `-B` (write `<repo> <task> <timestamp>` into it); if both are held and fresh (<15 min), wait and
retry; a file older than 15 min is stale and may be replaced. **Delete your slot file the moment
gradle exits.**

### Expected noise (not errors)

- `Cannot deobfuscate dependency of type DefaultFileCollectionDependency` — one per
  `fg.deobf(files(...))` line (8 here). Present in the monorepo too.
- `Note: Some input files use ... deprecated API` — `ResourceLocation(String, String)` is
  `forRemoval` in 1.20.1 official mappings but its replacement doesn't exist until 1.20.5. The
  `-Xlint:-removal -Xlint:-deprecation -Xlint:-unchecked` flags in `build.gradle` are deliberate.

## Provenance policy (this repo has a standing obligation)

No Added Sugar is a **backport module**: most of its content is derived from work that is not ours.
That makes provenance a first-class concern here, not a footnote.

**Before porting any external feature, asset, or geometry into this repo, record the source and its
license terms** — in the class javadoc for code/geometry, and in the `credits=` line of
`src/main/resources/META-INF/mods.toml` for redistributed art. A port with no recorded source is a
defect even if it compiles.

Currently recorded:
- **`mods.toml` `credits=`** — *"Better Rabbits v1.3 rabbit model/texture resources by MrBlueYeti, used
  for the No Added Sugar rabbit renderer."* This line is **load-bearing attribution; do not edit,
  reword, or drop it.** It covers the 16 PNGs under
  `assets/noaddedsugar/textures/entity/rabbit/` and the `BetterRabbitModel`/`BabyRabbitModel` geometry.
- **Class-javadoc source notes** on the backported meshes — `BabyDolphinModel`, `BabyFelineModel`,
  `BabySquidModel`, `BabyWolfModel`, `BabyArmadilloModel` ("backported from new vanilla (26.1.2)"),
  `BabyRabbitModel` / `BetterRabbitModel` ("ported from the NeoForge 26.x … geometry"),
  `HorseBabyStepSoundMixin` ("backported from vanilla 26.x"), `BearBabySoundMixin` (cub oggs "derived
  from the normal vanilla polar-bear" sounds).

**Known gap, carried forward from the monorepo:** no repo-level `LICENSE`/`NOTICE` file records the
*terms* under which the Better Rabbits assets or the newer-vanilla geometry are reused — only the
attribution. `mod_license` is `All Rights Reserved`, which describes our code, not the third-party
material bundled with it. Raise this with the user before any public distribution; it is fine for the
local/dev-only posture this workspace has today. **Do not invent or assert license grants** — record
what is documented, flag what is not.

## Module etiquette

- Cross-mod bridges belong in **building-bridges**, not here. NAS may consume BB but must not grow
  its own bridge layer for a mod BB already handles.
- Enchantment compat belongs in **overdue-overhauls**.
- NAS and BB must both import only **not-mine-legacy** as a hard dependency; they must not become
  mutually mandatory.
- Adult Naturalist-bear behaviour is **BuildingBridges'**; only the cub half is ours.

## Pointers

- `../../_context/` — `LEADER_PROTOCOL.md`, `rules/path-scoped/`, `memory/` (see
  `memory/project_noaddedsugar_module.md`, `project_baby_mob_pattern.md`,
  `project_duckling_geometry_source_trap.md`, `project_module_layout.md`)
- `../../_reference/` — read-only reference material (no `no-added-sugar/` subdirectory exists yet)
- `.claude/rules/` — path-scoped rules copied in at split time, globs rewritten for this layout:
  `entity-model-swap-patterns.md`, `naturalist-bear-system.md`
- `DEV_JARS.md` — jar list, sources, sha256s, and the BB seed-jar caveat

## Traps

- **Baby geometry lives in the Java model class**, not in the Python texture generators. A generator
  script that claims to be the "source of truth" typically only writes the PNG — changing the shape
  means editing e.g. `BabyDuckModel.java`. (See `project_duckling_geometry_source_trap.md`.)
- **Lazily baked model singletons need a full JVM restart** after a geometry change; F3+T reloads
  textures only.
- **A green build against a stale sibling seed jar proves nothing** about the current BB API. Rebuild
  BB and re-stage its jar before trusting cross-repo changes.
- `run/` is gitignored wholesale — that is why `log4j2.xml` lives at tracked `config/log4j2.xml` and
  the run configs point their `-Dlog4j.configurationFile` jvmArg there.
