package com.battle.omniscience.mixin;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.battle.omniscience.config.Config;
import com.battle.omniscience.config.ConfigManager;
import com.battle.omniscience.util.ColorUtil;
import com.battle.omniscience.util.EntityTargetGroup;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.SheepWoolLayer;
import net.minecraft.client.renderer.entity.state.SheepRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/**
 * Ensures invisible sheep wool is rendered correctly when animal targets are revealed.
 */
@Mixin(SheepWoolLayer.class)
public abstract class InvisibleSheepWoolMixin {
    @Shadow @Final private static Identifier SHEEP_WOOL_LOCATION;
    @Shadow @Final private static Identifier BABY_SHEEP_WOOL_LOCATION;
    @Shadow @Final private EntityModel<SheepRenderState> adultModel;
    @Shadow @Final private EntityModel<SheepRenderState> babyModel;

    @Inject(
            at = @At("HEAD"),
            method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/SheepRenderState;FF)V",
            cancellable = true)
    private void onSubmit(PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords,
            SheepRenderState sheepRenderState, float yRot, float xRot, CallbackInfo ci) {
        Config config = ConfigManager.getConfig();
        if (!config.isEnabled()
                || !config.isGroupTargeted(EntityTargetGroup.ANIMAL)
                || sheepRenderState.isSheared
                || !sheepRenderState.isInvisible) {
            return;
        }

        boolean isBaby = sheepRenderState.isBaby;
        EntityModel<SheepRenderState> model = isBaby ? this.babyModel : this.adultModel;
        Identifier location = isBaby ? BABY_SHEEP_WOOL_LOCATION : SHEEP_WOOL_LOCATION;
        int alpha = Math.round(config.alpha * 255f);
        int color = ColorUtil.withAlpha(sheepRenderState.getWoolColor(), alpha);
        int overlay = LivingEntityRenderer.getOverlayCoords(sheepRenderState, 0.0f);
        int order = isBaby ? 1 : 0;

        //? if <26.3 {
        /*submitNodeCollector.order(order)
                .submitModel(model, sheepRenderState, poseStack, RenderTypes.entityTranslucent(location), lightCoords, overlay, color, null, sheepRenderState.outlineColor, null);
        *///?}
        //? if >=26.3 {
        submitNodeCollector.order(order)
                .submitModel(model, sheepRenderState, poseStack, RenderTypes.entityTranslucent(location), lightCoords, overlay, color, null, sheepRenderState.outlineColor);
        //?}
        ci.cancel();
    }
}
