package com.battle.omniscience.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.battle.omniscience.config.Config;
import com.battle.omniscience.config.ConfigManager;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/**
 * Forces glowing for invisible entities according to the configured glow mode.
 * Only adds glow; never suppresses vanilla glow.
 */
@Mixin(Minecraft.class)
public abstract class EntityGlowMixin {
    @Inject(at = @At("HEAD"), method = "shouldEntityAppearGlowing", cancellable = true)
    private void onShouldEntityAppearGlowing(Entity entity, CallbackInfoReturnable<Boolean> cir) {
        Config config = ConfigManager.getConfig();
        if (entity.isInvisible() && config.isEnabled() && config.shouldEntityGlow(entity)) {
            cir.setReturnValue(true);
        }
    }
}
