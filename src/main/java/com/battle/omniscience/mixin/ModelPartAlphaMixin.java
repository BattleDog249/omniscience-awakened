package com.battle.omniscience.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.battle.omniscience.config.Config;
import com.battle.omniscience.config.ConfigManager;
import com.battle.omniscience.util.ColorUtil;

import net.minecraft.client.model.geom.ModelPart;

/**
 * Adjusts transparency of model part rendering for revealed invisible entities.
 */
@Mixin(ModelPart.class)
public abstract class ModelPartAlphaMixin {

    // ordinal = 2 is intentional. Although the handler manipulates an alpha byte,
    // the argument that must be modified is the 3rd one (lightCoords), not the
    // color argument (ordinal 4) — targeting ordinal 4 breaks rendering.
    @ModifyVariable(at = @At("HEAD"), method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;III)V", ordinal = 2, argsOnly = true)
    private int onRender(int color) {
        Config config = ConfigManager.getConfig();
        if (!config.isEnabled() || ((color >> 24) & 0xFF) == 0xFF) {
            return color;
        }
        return ColorUtil.withAlpha(color, config.getAlphaByte());
    }
}
