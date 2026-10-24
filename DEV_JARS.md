# DEV_JARS.md — no-added-sugar

These jars are gitignored local dependencies (`run/` is ignored wholesale). Copy them into
`run/mods_raw/` before building — `compileOnly fg.deobf(files('run/mods_raw/<name>'))` resolves the
literal file, so a missing jar fails `compileJava` outright.

Sibling jars MUST keep the exact filename `<modid>-1.0.0.jar`: `stageRunMods` parses the Maven
coordinate `local.runmods:<modid>:1.0.0` out of the filename. Renaming one silently breaks resolution.

sha256 values below are of the files as staged on 2026-08-31.

| Filename | Scope | Source location | sha256 |
|---|---|---|---|
| aether-1.20.1-1.5.2-neoforge.jar | compile | original workspace `modern_1.20.1/run/mods_raw/` (or `run_cached/mods_raw`) | `5cb64ab1f27e78e8338fe67f9c766578904aad9bc1f8bcc90f306ea52aea3fc5` |
| VanillaBackport-forge-1.20.1-1.2.1.jar | compile | `../../_dev-env/mods/` (staged 2026-10-24) | `4a21209a034466f83eb1fcde3e0dff9c6aa17a6ad15889bb57561bfcd3e90b4b` |
| Platform-forge-1.20.1-1.4.1.jar | compile (mandatory dep of VanillaBackport 1.2.1, platform [1.4,)) | `../../_dev-env/mods/` (staged 2026-10-24) | `a6822a35a4fddc7aa13f00066fb97b9766add1627f557eb9895788bfea81ce5f` |
| naturalist-5.0pre4+forge-1.20.1.jar | compile | modrinth.com/mod/naturalist (updated 2026-09-11, was 5.0pre5) | `867c552a388691d8571d88609a93f757b14075838cfbf1d8484a60f392130903` |
| buzzier_bees-1.20.1-6.0.1.jar | compile | original workspace `modern_1.20.1/run/mods_raw/` (or `run_cached/mods_raw`) | `65ce939890623fa6c077e0260c83f1d58ec75a35a51282b49821a4cef1512434` |
| Quark-4.0-462.jar | compile | original workspace `modern_1.20.1/run/mods_raw/` (or `run_cached/mods_raw`) | `c90b96f049d92825c4a103721988c80d72e5ad380d17be46a0f53e114874c478` |
| Zeta-1.0-31.jar | compile | original workspace `modern_1.20.1/run/mods_raw/` (or `run_cached/mods_raw`) | `cd1786902a79434f8fd762d741019d9c8a79725fef7e30a89c153c934e1e6a9e` |
| geckolib-forge-1.20.1-4.8.2.jar | compile | original workspace `modern_1.20.1/run/mods_raw/` (or `run_cached/mods_raw`) | `a2e4bcc986ce360f4e85d545a86b04c8c9350543ebd17069b6a44c0a8939ffdc` |
| twilightforest-1.20.1-4.3.2508-universal.jar | compile | original workspace `modern_1.20.1/run/mods_raw/` | `0bdc89263616d1b35c32ef82c5e9c14cbd20368e2fe8b468c72a28320be7a778` |
| notminelegacy-1.0.0.jar | compile | `../../_tools/built-jars/` (sibling, mandatory core dep) | `55b112e5f56132e82847bff0804365901d9dff10bc7c89e3688beb871426a6ea` |
| buildingbridges-1.0.0.jar | compile | `../../_tools/seed-jars/` (sibling, guarded-optional compat) | `6ca989d00c0ee3f436bce43eac3d6d7ef321a137b4da642104d58a0ca9b24610` |

## Sibling jar sourcing

- **notminelegacy** came from `_tools/built-jars/` — the real jar built by the new `repos/not-mine-legacy`.
- **buildingbridges** came from `_tools/seed-jars/` — the golden monorepo-built **seed bootstrap**. This is
  deliberate: NAS and BB depend on each other at compile time (BB `compileOnly`s `noaddedsugar`, NAS
  `compileOnly`s `buildingbridges`), so the seed jar is what breaks the cycle. Once BB is rebuilt from
  `repos/building-bridges`, re-stage the built jar from `_tools/built-jars/` and rebuild NAS if the BB API
  surface NAS touches has changed.

## run/ environment

`run/eula.txt` (`eula=true`) was copied from the monorepo's `modern_1.20.1/run/eula.txt`. It is gitignored
along with the rest of `run/`; the tracked `config/log4j2.xml` is what the run configs point their
`-Dlog4j.configurationFile` jvmArg at.
