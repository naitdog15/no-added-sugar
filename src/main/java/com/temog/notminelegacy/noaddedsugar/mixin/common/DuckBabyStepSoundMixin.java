package com.temog.notminelegacy.noaddedsugar.mixin.common;

import com.starfish_studios.naturalist.common.entity.Duck;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sibling of {@link DuckBabySoundMixin} — see its javadoc for the full rationale. Duck does not
 * override {@code playStepSound}, which is declared (and only declared) on vanilla {@code Entity},
 * so this replays the block's step sound at 1.4x pitch for ducklings — lighter, higher, pattery
 * tiny-feet cadence — targeting {@code Entity} directly.
 */
@Mixin(Entity.class)
public abstract class DuckBabyStepSoundMixin {

    @Inject(method = "playStepSound", at = @At("HEAD"), cancellable = true)
    private void noAddedSugar$ducklingStep(BlockPos pos, BlockState blockState, CallbackInfo ci) {
        if (!(((Object) this) instanceof Duck self)) return;
        if (!self.isBaby() || blockState.liquid()) return;
        Level level = self.level();
        BlockState above = level.getBlockState(pos.above());
        SoundType soundType = above.is(Blocks.SNOW) ? above.getSoundType() : blockState.getSoundType();
        level.playSound(null, self.getX(), self.getY(), self.getZ(),
                soundType.getStepSound(), self.getSoundSource(),
                soundType.getVolume() * 0.15F, soundType.getPitch() * 1.4F);
        ci.cancel();
    }
}
