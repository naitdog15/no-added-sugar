package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.aetherteam.aether.entity.passive.Aerbunny;
import com.temog.notminelegacy.noaddedsugar.compat.aether.NasAerbunnyVariantAccess;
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

@Mixin(value = Aerbunny.class, remap = false)
public abstract class AerbunnyVariantDataMixin implements NasAerbunnyVariantAccess {

    @Unique
    private static final EntityDataAccessor<Integer> noAddedSugar$AERBUNNY_VARIANT =
            SynchedEntityData.defineId(Aerbunny.class, EntityDataSerializers.INT);

    @Inject(method = "<init>", at = @At("TAIL"))
    private void noAddedSugar$defineAerbunnyVariant(EntityType<? extends Aerbunny> entityType,
                                                    Level level, CallbackInfo ci) {
        ((Aerbunny)(Object)this).getEntityData().define(noAddedSugar$AERBUNNY_VARIANT, 0);
    }

    @Override
    public int noAddedSugar$getAerbunnyVariant() {
        return ((Aerbunny)(Object)this).getEntityData().get(noAddedSugar$AERBUNNY_VARIANT);
    }

    @Override
    public void noAddedSugar$setAerbunnyVariant(int variant) {
        ((Aerbunny)(Object)this).getEntityData().set(noAddedSugar$AERBUNNY_VARIANT,
                Math.floorMod(variant, 7));
    }
}
