package com.woody.obscanon;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;

/**
 * Custom creative tab with all Obs Canon rods (tier 1-3).
 */
public final class ObsCanonCreativeTab {

    public static final Identifier ID = Identifier.fromNamespaceAndPath(ObsCanonMod.MOD_ID, "main");

    private ObsCanonCreativeTab() {}

    public static void register() {
        CreativeModeTab tab = FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.obs-canon"))
                .icon(() -> ShotType.NUKE.createRod(1))
                .displayItems((params, output) -> {
                    for (ShotType type : ShotType.values()) {
                        output.accept(type.createRod(1));
                        if (type != ShotType.STASIS) {
                            output.accept(type.createRod(2));
                            output.accept(type.createRod(3));
                        }
                    }
                })
                .build();

        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ID, tab);
        ObsCanonMod.LOGGER.info("Registered Obs Canon creative tab");
    }
}
