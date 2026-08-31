package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.entity.NasAgeable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Squid;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Grafts vanilla-{@code AgeableMob}-style baby state onto {@link Squid} (and, by inheritance,
 * {@code GlowSquid}), which 26.x made ageable but 1.20.1 leaves as a plain {@code WaterAnimal}.
 *
 * <p>The mixin <em>extends {@code WaterAnimal}</em> — Squid's real superclass — so it can call
 * {@code super.defineSynchedData()}/{@code super.add/readAdditionalSaveData(...)} and reach inherited
 * members ({@code entityData}, {@code refreshDimensions()}, {@code level()}) directly, instead of an
 * inherited {@code @Shadow} (which does not resolve in this no-refmap dev environment). The synched
 * baby flag is registered via a merged {@code defineSynchedData} override; the dummy constructor is
 * compile-only and discarded by Mixin.
 *
 * <p>Squid declares {@code aiStep}, so age-up is a plain {@code @Inject}. {@code GlowSquid} chains
 * {@code super} in all four methods, so it inherits the whole machinery and only needs its own
 * baby texture.
 */
@Mixin(Squid.class)
public abstract class SquidAgeableMixin extends WaterAnimal implements NasAgeable {

    @Unique
    private static final EntityDataAccessor<Boolean> NAS$BABY =
            SynchedEntityData.defineId(Squid.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private int nas$age;

    private SquidAgeableMixin(EntityType<? extends WaterAnimal> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(NAS$BABY, false);
    }

    @Override
    public boolean isBaby() {
        return nas$computeBaby();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Age", nas$age());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        nas$setAge(tag.getInt("Age"));
    }

    @Inject(method = "aiStep()V", at = @At("TAIL"))
    private void nas$ageUp(CallbackInfo ci) {
        nas$serverTickAge();
    }

    // --- NasAgeable hooks ----------------------------------------------------------------------

    @Override
    public int nas$getAgeRaw() {
        return nas$age;
    }

    @Override
    public void nas$setAgeRaw(int age) {
        nas$age = age;
    }

    @Override
    public boolean nas$getSyncedBaby() {
        return this.entityData.get(NAS$BABY);
    }

    @Override
    public void nas$setSyncedBaby(boolean baby) {
        this.entityData.set(NAS$BABY, baby);
    }

    @Override
    public boolean nas$isClientSide() {
        return this.level().isClientSide;
    }

    @Override
    public void nas$refreshDimensions() {
        this.refreshDimensions();
    }
}
