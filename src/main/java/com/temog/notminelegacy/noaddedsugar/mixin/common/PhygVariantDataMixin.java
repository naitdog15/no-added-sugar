package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.aetherteam.aether.entity.passive.Phyg;
import com.temog.notminelegacy.noaddedsugar.compat.aether.NasPhygVariantAccess;
import com.temog.notminelegacy.noaddedsugar.compat.aether.PhygVariant;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Phyg.class, remap = false)
public abstract class PhygVariantDataMixin implements NasPhygVariantAccess {
    @Unique
    private static final EntityDataAccessor<Integer> noAddedSugar$PHYG_VARIANT =
            SynchedEntityData.defineId(Phyg.class, EntityDataSerializers.INT);

    @Inject(method = "<init>", at = @At("TAIL"))
    private void noAddedSugar$definePhygVariant(EntityType<? extends Phyg> entityType, Level level,
                                                CallbackInfo ci) {
        Phyg self = (Phyg) (Object) this;
        self.getEntityData().define(noAddedSugar$PHYG_VARIANT, PhygVariant.DEFAULT.id());
    }

    @Override
    public int noAddedSugar$getPhygVariant() {
        Phyg self = (Phyg) (Object) this;
        return self.getEntityData().get(noAddedSugar$PHYG_VARIANT);
    }

    @Override
    public void noAddedSugar$setPhygVariant(int variant) {
        Phyg self = (Phyg) (Object) this;
        self.getEntityData().set(noAddedSugar$PHYG_VARIANT, PhygVariant.byId(variant).id());
    }
}
