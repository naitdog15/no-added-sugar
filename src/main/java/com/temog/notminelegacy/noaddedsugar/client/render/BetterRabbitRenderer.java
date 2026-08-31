package com.temog.notminelegacy.noaddedsugar.client.render;

import com.temog.notminelegacy.noaddedsugar.NoAddedSugar;
import com.temog.notminelegacy.noaddedsugar.client.NoAddedSugarClient;
import com.temog.notminelegacy.noaddedsugar.client.model.BetterRabbitModel;

import net.minecraft.ChatFormatting;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.Rabbit;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BetterRabbitRenderer extends MobRenderer<Rabbit, BetterRabbitModel<Rabbit>> {

    // Adult textures: 64×64 UV atlas from the 26.x AdultRabbitModel.
    private static final ResourceLocation BROWN           = texture("rabbit_brown");
    private static final ResourceLocation WHITE           = texture("rabbit_white");
    private static final ResourceLocation BLACK           = texture("rabbit_black");
    private static final ResourceLocation GOLD            = texture("rabbit_gold");
    private static final ResourceLocation SALT            = texture("rabbit_salt");
    private static final ResourceLocation WHITE_SPLOTCHED = texture("rabbit_white_splotched");
    private static final ResourceLocation TOAST           = texture("rabbit_toast");
    private static final ResourceLocation EVIL            = texture("rabbit_caerbannog");

    // Baby textures: 32×32 UV atlas from the 26.x BabyRabbitModel — matched to the baby mesh.
    private static final ResourceLocation BROWN_BABY           = texture("rabbit_brown_baby");
    private static final ResourceLocation WHITE_BABY           = texture("rabbit_white_baby");
    private static final ResourceLocation BLACK_BABY           = texture("rabbit_black_baby");
    private static final ResourceLocation GOLD_BABY            = texture("rabbit_gold_baby");
    private static final ResourceLocation SALT_BABY            = texture("rabbit_salt_baby");
    private static final ResourceLocation WHITE_SPLOTCHED_BABY = texture("rabbit_white_splotched_baby");
    private static final ResourceLocation TOAST_BABY           = texture("rabbit_toast_baby");
    private static final ResourceLocation EVIL_BABY            = texture("rabbit_caerbannog_baby");

    public BetterRabbitRenderer(EntityRendererProvider.Context context) {
        super(context, new BetterRabbitModel<>(context.bakeLayer(NoAddedSugarClient.BETTER_RABBIT)), 0.3F);
    }

    @Override
    public ResourceLocation getTextureLocation(Rabbit rabbit) {
        String name = ChatFormatting.stripFormatting(rabbit.getName().getString());
        if (rabbit.isBaby()) {
            if ("Toast".equals(name)) return TOAST_BABY;
            return switch (rabbit.getVariant()) {
                case BROWN           -> BROWN_BABY;
                case WHITE           -> WHITE_BABY;
                case BLACK           -> BLACK_BABY;
                case GOLD            -> GOLD_BABY;
                case SALT            -> SALT_BABY;
                case WHITE_SPLOTCHED -> WHITE_SPLOTCHED_BABY;
                case EVIL            -> EVIL_BABY;
            };
        }
        if ("Toast".equals(name)) {
            return TOAST;
        }
        return switch (rabbit.getVariant()) {
            case BROWN          -> BROWN;
            case WHITE          -> WHITE;
            case BLACK          -> BLACK;
            case GOLD           -> GOLD;
            case SALT           -> SALT;
            case WHITE_SPLOTCHED -> WHITE_SPLOTCHED;
            case EVIL           -> EVIL;
        };
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(NoAddedSugar.MODID,
                "textures/entity/rabbit/" + name + ".png");
    }
}
