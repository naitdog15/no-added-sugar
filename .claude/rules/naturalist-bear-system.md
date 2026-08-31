---
paths:
  - "src/main/java/com/temog/notminelegacy/noaddedsugar/**"
---

> Copied from `../../_context/rules/path-scoped/naturalist-bear-system.md` during the repo split.
> The original also scoped `buildingbridges/**`; that tree now lives in the sibling
> `repos/building-bridges` and its glob has been dropped here. **Only the cub half of this system
> lives in this repo** — the adult half is BuildingBridges' and must be edited there.

### Naturalist Bear system (BuildingBridges adult + NoAddedSugar cub)

A large taming / behaviour / render overhaul layered onto Naturalist's `Bear` via mixins (no fork).

- **Adult logic (NOT in this repo):** `buildingbridges/compat/naturalist/` +
  `buildingbridges/mixin/{compat,client}/Naturalist*` — see `repos/building-bridges`.
  `NaturalistBearTamingMixin` is the spine of the whole system; read it first.
- **Cub rendering (this repo):** `noaddedsugar/` — `CubRenderer`, `BabyBearModel`, `Cub*Layer`,
  `BearBabyRenderMixin`, `BearBabySoundMixin`.

All guarded by the `naturalist` modId in the respective MixinPlugins. It touches **20+ classes**
across the two repos.

**Cross-repo coupling (load-bearing):** the cub render pipeline hard-imports
`buildingbridges.compat.naturalist.IBearTameCompanion` and `NaturalistBearDevourHoneyGoal`, so
`NoAddedSugarMixinPlugin.BEAR_CUB_MIXINS` requires **both** `naturalist` AND `buildingbridges` to be
loaded. Those classes must never load without BuildingBridges present. If you change the BB-side
interface, this repo will not fail to compile against a stale seed jar — rebuild BB and re-stage
`run/mods_raw/buildingbridges-1.0.0.jar` before trusting a green build.
