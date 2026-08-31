---
paths:
  - "src/main/java/com/temog/notminelegacy/noaddedsugar/**"
---

> Copied from `../../_context/rules/path-scoped/entity-model-swap-patterns.md` during the repo split.
> The original also scoped `buildingbridges/**`; that tree lives in the sibling `repos/building-bridges`
> and its glob has been dropped here. BuildingBridges classes named below are compile-time-optional
> (`compileOnly local.runmods:buildingbridges:1.0.0`) and gated at runtime by `NoAddedSugarMixinPlugin`.

### Model swap (client-side entity geometry replacement)

Pattern used for Aerbunny, Dwarf Rabbit, baby ducks, etc.:

1. Write a custom `EntityModel<LivingEntity>` (or `HierarchicalModel<LivingEntity>` if you need `AnimationDefinition` support) with a `createBodyLayer()` static factory.
2. Register a `ModelLayerLocation` constant in the client-events class and call `event.registerLayerDefinition(...)` in `onRegisterLayerDefinitions`. (In this repo: `client/NoAddedSugarClient.java`.)
3. Write a `@Mixin(LivingEntityRenderer.class)` with HEAD/RETURN injects on `render(...)`:
   - HEAD: check entity type, call `bakeLayer(...)` lazily, push old `self.model` onto a `ThreadLocal<Deque>`, swap in custom model.
   - RETURN: pop and restore.
4. Guard with `NoAddedSugarMixinPlugin` (mod-ID presence check via `EarlyModCheck.isModLoadedEarlySafe`).
5. AT: `public net.minecraft.client.renderer.entity.LivingEntityRenderer f_115290_ #model`
   (already present in `src/main/resources/META-INF/accesstransformer.cfg`).

### DwarfHareModel / BetterAerbunnyModel cache invalidation

These are lazily baked singletons. After a geometry change, a **full JVM restart** is required — F3+T only reloads textures, not baked `ModelPart` trees.

### HierarchicalModel + AnimationDefinition system

Used in NAS (`BetterRabbitModel`, `BabyRabbitModel`) and BuildingBridges (`BetterAerbunnyModel`).

- Animations live in a companion `*Animation.java` class as `public static final AnimationDefinition` constants.
- In `setupAnim`, call `this.root().getAllParts().forEach(ModelPart::resetPose)` first, then `this.animate(state, definition, ageInTicks, speed)`.
- **Entity-side state (NAS pattern):** Add `AnimationState` fields to the entity via a common mixin; expose via an `I*Animations` interface; the model reads them by casting the entity. States are started/stopped in entity `tick()`.
- **Model-side state (Aerbunny pattern):** When you can't mixin the entity, keep a `static ConcurrentHashMap<Integer, AnimationState[]>` keyed by `entity.getId()`. Update states in `prepareMobModel` using `animateWhen(condition, entity.tickCount)`. This gives per-entity isolation without touching the entity class.
