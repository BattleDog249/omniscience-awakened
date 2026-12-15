package com.battle.omniscience.gui;

import com.battle.omniscience.Omniscience;
import com.battle.omniscience.config.Config;
import com.battle.omniscience.config.ConfigManager;
import com.battle.omniscience.util.EntityTargetGroup;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.gui.entries.SubCategoryListEntry;
import me.shedaniel.clothconfig2.impl.builders.BooleanToggleBuilder;
import me.shedaniel.clothconfig2.impl.builders.IntSliderBuilder;
import me.shedaniel.clothconfig2.impl.builders.SelectorBuilder;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * Builds the Cloth Config screen for Omniscience.
 */
public class ScreenBuilder {
    private static SubCategoryListEntry subCatTargeted;
    private static SubCategoryListEntry subCatMisc;

    /**
     * Constructs the configuration screen and registers all config entries.
     */
    public static Screen buildConfigScreen(Screen parent) {
        Config config = ConfigManager.getConfig();
        Config defaults = ConfigManager.getDefaults();

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal(Omniscience.MOD_NAME))
                .transparentBackground()
                .setSavingRunnable(() -> ConfigManager.writeConfig(true));

        ConfigEntryBuilder entryBuilder = builder.entryBuilder();
        ConfigCategory catGeneric = builder.getOrCreateCategory(Component.translatable("config.generic.title"));

        // enable
        BooleanToggleBuilder toggleEnabled = entryBuilder.startBooleanToggle(Component.translatable("config.generic.enabled.title"), config.enabled)
                .setDefaultValue(defaults.enabled)
                .setTooltip(Component.translatable("config.generic.enabled.tooltip"))
                .setSaveConsumer(n -> config.enabled = n);

        // alpha
        IntSliderBuilder sliderAlpha = entryBuilder.startIntSlider(Component.translatable("config.generic.alpha.title"), config.getAlphaPercent(), 0, 100)
                .setDefaultValue(defaults.getAlphaPercent())
                .setSaveConsumer(config::setAlphaPercent);

        // glow
        SelectorBuilder<String> selectorInvisibleEntityGlow = entryBuilder.startSelector(Component.translatable("config.generic.glow.title"), Config.InvisibleEntityGlowStrings, config.getInvisibleEntityGlowString())
                .setDefaultValue(defaults.getInvisibleEntityGlowString())
                .setTooltip(Component.translatable("config.generic.glow.tooltip"))
                .setSaveConsumer(config::setInvisibleEntityGlow);

        // force render name tags
        SelectorBuilder<String> selectorForceRenderNameTags = entryBuilder.startSelector(Component.translatable("config.generic.misc.name_tags.title"), Config.ForceRenderNameTagsStrings, config.getForceRenderNameTagsString())
                .setDefaultValue(defaults.getForceRenderNameTagsString())
                .setTooltip(Component.translatable("config.generic.misc.name_tags.tooltip"))
                .setSaveConsumer(config::setForceRenderNameTags);

        // remove blindness effect
        BooleanToggleBuilder toggleRemoveBlindness = entryBuilder.startBooleanToggle(Component.translatable("config.generic.misc.remove_blindness.title"), config.removeBlindnessEffect)
                .setDefaultValue(defaults.removeBlindnessEffect)
                .setTooltip(Component.translatable("config.generic.misc.remove_blindness.tooltip"))
                .setSaveConsumer(n -> config.removeBlindnessEffect = n);

        // expose barrier blocks
        BooleanToggleBuilder toggleExposeBarriers = entryBuilder.startBooleanToggle(Component.translatable("config.generic.misc.expose_barriers.title"), config.exposeBarrierBlocks)
                .setDefaultValue(defaults.exposeBarrierBlocks)
                .setTooltip(Component.translatable("config.generic.misc.expose_barriers.tooltip"))
                .setSaveConsumer(n -> config.exposeBarrierBlocks = n);

        // only enable in creative
        BooleanToggleBuilder toggleOnlyEnableInCreative = entryBuilder.startBooleanToggle(Component.translatable("config.generic.misc.only_creative.title"), config.onlyEnableInCreative)
                .setDefaultValue(defaults.onlyEnableInCreative)
                .setTooltip(Component.translatable("config.generic.misc.only_creative.tooltip"))
                .setSaveConsumer(n -> config.onlyEnableInCreative = n);

        SubCategoryBuilder subCatTargetedBuilder = entryBuilder.startSubCategory(Component.translatable("config.generic.targeted.title"));
        subCatTargetedBuilder.setTooltip(Component.translatable("config.generic.targeted.tooltip"));
        subCatTargetedBuilder.add(targetToggle(entryBuilder, config, defaults, "all", EntityTargetGroup.ALL).build());
        subCatTargetedBuilder.add(targetToggle(entryBuilder, config, defaults, "players", EntityTargetGroup.PLAYER).build());
        subCatTargetedBuilder.add(targetToggle(entryBuilder, config, defaults, "monster", EntityTargetGroup.MONSTER).build());
        subCatTargetedBuilder.add(targetToggle(entryBuilder, config, defaults, "villager", EntityTargetGroup.VILLAGER).build());
        subCatTargetedBuilder.add(targetToggle(entryBuilder, config, defaults, "animals", EntityTargetGroup.ANIMAL).build());
        subCatTargetedBuilder.add(targetToggle(entryBuilder, config, defaults, "objects", EntityTargetGroup.OBJECT).build());
        subCatTargetedBuilder.setExpanded(subCatTargeted != null && subCatTargeted.isExpanded());
        subCatTargeted = subCatTargetedBuilder.build();

        SubCategoryBuilder subCatMiscBuilder = entryBuilder.startSubCategory(Component.translatable("config.generic.misc.title"));
        subCatMiscBuilder.add(selectorForceRenderNameTags.build());
        subCatMiscBuilder.add(toggleRemoveBlindness.build());
        subCatMiscBuilder.add(toggleExposeBarriers.build());
        subCatMiscBuilder.add(toggleOnlyEnableInCreative.build());
        subCatMiscBuilder.setExpanded(subCatMisc != null && subCatMisc.isExpanded());
        subCatMisc = subCatMiscBuilder.build();

        catGeneric.addEntry(toggleEnabled.build());
        catGeneric.addEntry(sliderAlpha.build());
        catGeneric.addEntry(selectorInvisibleEntityGlow.build());
        catGeneric.addEntry(subCatTargeted);
        catGeneric.addEntry(subCatMisc);

        return builder.build();
    }

    /**
     * Creates a boolean toggle for an entity target group.
     */
    private static BooleanToggleBuilder targetToggle(ConfigEntryBuilder entryBuilder, Config config, Config defaults, String key, int group) {
        return entryBuilder.startBooleanToggle(Component.translatable("config.generic.targeted." + key + ".title"), config.isGroupTargeted(group))
                .setDefaultValue(defaults.isGroupTargeted(group))
                .setSaveConsumer(n -> config.setEntityTargetGroup(group, n));
    }

    public static void openConfigScreen(Minecraft client) {
        //? if >=26.2 {
         client.gui.setScreen(buildConfigScreen(client.gui.screen()));
         //?} else {
        /*client.setScreen(buildConfigScreen(client.screen));
        *///?}
    }
}