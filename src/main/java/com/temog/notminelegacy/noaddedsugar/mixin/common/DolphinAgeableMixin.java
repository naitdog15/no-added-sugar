package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.entity.NasAgeable;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Dolphin;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.level.Level;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Grafts vanilla-{@code AgeableMob}-style baby state onto {@link Dolphin}, which 26.x made ageable
 * but 1.20.1 leaves as a plain {@code WaterAnimal}. See {@link SquidAgeableMixin} for the rationale
 * (extend {@code WaterAnimal} for inherited-member access without an inherited {@code @Shadow}).
 *
 * <p>Dolphin already declares {@code defineSynchedData}, {@code add/readAdditionalSaveData} and
 * {@code tick}, so those are plain {@code @Inject}s; only {@code isBaby} is a merged override.
 * Baby dolphins render at 0.65× (see {@code DolphinBabyScaleMixin}), matching 26.x {@code getAgeScale}.
 */
@Mixin(Dolphin.class)
public abstract class DolphinAgeableMixin extends WaterAnimal implements NasAgeable {

    @Unique
    private static final EntityDataAccessor<Boolean> NAS$BABY =
            SynchedEntityData.defineId(Dolphin.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private int nas$age;

    private DolphinAgeableMixin(EntityType<? extends WaterAnimal> type, Level level) {
        super(type, level);
    }

    @Inject(method = "defineSynchedData()V", at = @At("TAIL"))
    private void nas$defineBaby(CallbackInfo ci) {
        this.entityData.define(NAS$BABY, false);
    }

    @Override
    public boolean isBaby() {
        return nas$computeBaby();
    }

    @Inject(method = "addAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"))
    private void nas$saveAge(CompoundTag tag, CallbackInfo ci) {
        tag.putInt("Age", nas$age());
    }

    @Inject(method = "readAdditionalSaveData(Lnet/minecraft/nbt/CompoundTag;)V", at = @At("TAIL"))
    private void nas$readAge(CompoundTag tag, CallbackInfo ci) {
        nas$setAge(tag.getInt("Age"));
    }

    @Inject(method = "tick()V", at = @At("TAIL"))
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
