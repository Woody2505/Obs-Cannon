package com.woody.obscanon.client;

import com.woody.obscanon.ObsCanonConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * In-game config screen (Cloth Config), opened from Mod Menu.
 */
public final class ObsCanonConfigScreen {

    private ObsCanonConfigScreen() {}

    public static Screen create(Screen parent) {
        ObsCanonConfig.Data cfg = ObsCanonConfig.CONFIG;

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("Obs Canon Config"))
                .setSavingRunnable(() -> {
                    cfg.clamp();
                    ObsCanonConfig.save();
                });

        ConfigEntryBuilder entry = builder.entryBuilder();

        ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));
        general.addEntry(entry.startDoubleField(Component.literal("Max aim range"), cfg.maxRange)
                .setDefaultValue(200.0)
                .setMin(16.0)
                .setMax(512.0)
                .setTooltip(Component.literal("How far you can aim with a rod (blocks)."))
                .setSaveConsumer(v -> cfg.maxRange = v)
                .build());
        general.addEntry(entry.startBooleanToggle(Component.literal("Rods break on use"), cfg.rodsBreak)
                .setDefaultValue(true)
                .setTooltip(Component.literal("If on, normal rods are consumed when fired."))
                .setSaveConsumer(v -> cfg.rodsBreak = v)
                .build());

        ConfigCategory tiers = builder.getOrCreateCategory(Component.literal("Tiers"));
        tiers.addEntry(entry.startIntField(Component.literal("Tier 2 multiplier"), cfg.tier2Multiplier)
                .setDefaultValue(3)
                .setMin(1)
                .setMax(20)
                .setSaveConsumer(v -> cfg.tier2Multiplier = v)
                .build());
        tiers.addEntry(entry.startIntField(Component.literal("Tier 3 multiplier"), cfg.tier3Multiplier)
                .setDefaultValue(9)
                .setMin(1)
                .setMax(50)
                .setSaveConsumer(v -> cfg.tier3Multiplier = v)
                .build());

        ConfigCategory combat = builder.getOrCreateCategory(Component.literal("Shots / lag caps"));
        combat.addEntry(entry.startIntField(Component.literal("Orbital ring count"), cfg.nukeRingCount)
                .setDefaultValue(6)
                .setMin(1)
                .setMax(12)
                .setSaveConsumer(v -> cfg.nukeRingCount = v)
                .build());
        combat.addEntry(entry.startIntField(Component.literal("Max wither skulls"), cfg.maxWitherSkulls)
                .setDefaultValue(2000)
                .setMin(50)
                .setMax(5000)
                .setTooltip(Component.literal("Hard lag cap per Wither Cannon shot."))
                .setSaveConsumer(v -> cfg.maxWitherSkulls = v)
                .build());
        combat.addEntry(entry.startIntField(Component.literal("Max portals"), cfg.maxPortals)
                .setDefaultValue(24)
                .setMin(1)
                .setMax(48)
                .setSaveConsumer(v -> cfg.maxPortals = v)
                .build());
        combat.addEntry(entry.startIntField(Component.literal("Max creakings"), cfg.maxCreakings)
                .setDefaultValue(60)
                .setMin(0)
                .setMax(200)
                .setSaveConsumer(v -> cfg.maxCreakings = v)
                .build());
        combat.addEntry(entry.startIntField(Component.literal("Base arrow count"), cfg.arrowBaseCount)
                .setDefaultValue(120)
                .setMin(10)
                .setMax(500)
                .setSaveConsumer(v -> cfg.arrowBaseCount = v)
                .build());
        combat.addEntry(entry.startIntField(Component.literal("Base boss count"), cfg.bossBaseCount)
                .setDefaultValue(2)
                .setMin(1)
                .setMax(10)
                .setSaveConsumer(v -> cfg.bossBaseCount = v)
                .build());
        combat.addEntry(entry.startIntField(Component.literal("Base wolf count"), cfg.wolfBaseCount)
                .setDefaultValue(18)
                .setMin(1)
                .setMax(100)
                .setSaveConsumer(v -> cfg.wolfBaseCount = v)
                .build());

        return builder.build();
    }
}
