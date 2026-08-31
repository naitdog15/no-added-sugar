package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.temog.notminelegacy.noaddedsugar.entity.NasAgeable;
import com.temog.notminelegacy.noaddedsugar.entity.PacifiableHostile;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import twilightforest.entity.monster.HostileWolf;

import java.util.List;

/**
 * Grafts vanilla-{@code AgeableMob}-style baby state onto Twilight Forest's {@link HostileWolf} (and so
 * its {@code MistWolf}/{@code WinterWolf} subclasses), which are hostile {@code Monster}s with no baby
 * form. Same technique as the squid/dolphin graft ([[NasAgeable]]): the mixin <em>extends {@code Monster}</em>
 * — HostileWolf's real superclass — so it can call {@code super.defineSynchedData()}/save and reach
 * inherited members without an inherited {@code @Shadow}. HostileWolf declares none of these, so they are
 * merged overrides (with {@code super}). Gated on {@code twilightforest}.
 *
 * <p>On growing up it decides hostility (see {@link #nas$onGrewUp()}): if a hostile adult HostileWolf is
 * nearby it becomes hostile; otherwise it stays <em>pacified</em> (neutral) — the target-event handler
 * reads {@link PacifiableHostile} + {@code isBaby()} to suppress hunting. Babies spawn via the spawn
 * handler's chance and grow up.
 */
@Mixin(HostileWolf.class)
public abstract class TwilightHostileWolfAgeableMixin extends Monster implements NasAgeable, PacifiableHostile {

    @Unique
    private static final EntityDataAccessor<Boolean> NAS$BABY =
            SynchedEntityData.defineId(HostileWolf.class, EntityDataSerializers.BOOLEAN);

    @Unique
    private int nas$age;
    @Unique
    private boolean nas$pacified;

    private TwilightHostileWolfAgeableMixin(EntityType<? extends Monster> type, Level level) {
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
    public void aiStep() {
        super.aiStep();
        nas$serverTickAge();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Age", nas$age());
        tag.putBoolean("NasPacified", this.nas$pacified);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        nas$setAge(tag.getInt("Age"));
        this.nas$pacified = tag.getBoolean("NasPacified");
    }

    /** On reaching adulthood, only an influencing hostile (non-pacified) adult HostileWolf nearby makes
     * this one hostile; otherwise it stays neutral. */
    @Override
    public void nas$onGrewUp() {
        if (this.level().isClientSide) {
            return;
        }
        HostileWolf self = (HostileWolf) (Object) this;
        AABB box = self.getBoundingBox().inflate(16.0D);
        List<HostileWolf> adults = this.level().getEntitiesOfClass(HostileWolf.class, box,
                w -> w != self && !w.isBaby()
                        && (!(w instanceof PacifiableHostile p) || !p.nas$isPacified()));
        this.nas$pacified = adults.isEmpty();
    }

    @Override
    public boolean nas$isPacified() {
        return this.nas$pacified;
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
