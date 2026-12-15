package com.battle.omniscience;

import com.battle.omniscience.config.Config;
import com.battle.omniscience.config.ConfigManager;
import com.battle.omniscience.gui.ScreenBuilder;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

/**
 * The main client entry point for the Omniscience mod.
 */
public class Omniscience implements ClientModInitializer {
    public static final String MOD_ID = "omniscience";
    public static final String MOD_NAME = "Omniscience";

    // The keybinding category shown in the controls menu.
    public static final KeyMapping.Category KEY_CATEGORY = new KeyMapping.Category(
            Identifier.fromNamespaceAndPath("minecraft", MOD_ID));

    private KeyMapping keyBindingOpenSettings;
    private KeyMapping keyToggleEnabled;
    private static volatile boolean isCreative = false;

    public static boolean isCreative() {
        return isCreative;
    }

    @Override
    public void onInitializeClient() {
        ConfigManager.init();

        keyBindingOpenSettings = registerKeyMapping("key.omniscience.settings");
        keyToggleEnabled = registerKeyMapping("key.omniscience.enable");

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
    }

    private static KeyMapping registerKeyMapping(String translationKey) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping(
                translationKey,
                InputConstants.UNKNOWN.getValue(),
                KEY_CATEGORY));
    }

    private void tick(Minecraft client) {
        if (client.player != null) {
            isCreative = client.player.isCreative();
        }

        if (keyBindingOpenSettings.consumeClick()) {
            ScreenBuilder.openConfigScreen(client);
            return;
        }

        if (keyToggleEnabled.consumeClick() && client.player != null) {
            toggleEnabled(client.player);
        }
    }

    private static void toggleEnabled(Player player) {
        Config config = ConfigManager.getConfig();
        config.enabled = !config.enabled;

        Component message = Component.translatable(config.enabled ? "message.enabled" : "message.disabled", MOD_NAME)
                .withStyle(config.enabled ? ChatFormatting.GREEN : ChatFormatting.RED);
        player.sendSystemMessage(message);
    }
}