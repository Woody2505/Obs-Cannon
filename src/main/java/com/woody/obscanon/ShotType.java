package com.woody.obscanon;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;

import java.util.List;

/**
 * All available orbital strike types.
 * Command IDs use underscores; rod names use spaces.
 * modelData drives the custom item model (TNT / explosion themed).
 */
public enum ShotType {
    NUKE("orbital_strike", "Orbital Strike", "§cOrbital Strike", 1),
    STAB("stab", "Stab Shot", "§6Stab Shot", 2),
    SIDEWAYS("sideways_stab", "Sideways Stab", "§6Sideways Stab", 3),
    WITHER("wither_cannon", "Wither Cannon", "§5Wither Cannon", 4),
    WOLF("wolf_rod", "Wolf Rod", "§aWolf Rod", 5),
    MINECART("minecart_regen", "TNT Minecart Regen", "§eTNT Minecart Regen", 6),
    BOSS("boss_cannon", "Boss Cannon", "§4Boss Cannon", 7),
    WITHERNUKE("wither_nuke", "Wither Nuke", "§dWither Nuke", 8),
    ARROW("arrow_cannon", "Arrow Cannon", "§bArrow Cannon", 9),
    PORTAL("portal_storm", "Portal Storm", "§5Portal Storm", 10),
    STASIS("stasis_rod", "Stasis Rod", "§3Stasis Rod", 11);

    private final String id;
    private final String displayName;
    private final String coloredName;
    private final int modelData;

    ShotType(String id, String displayName, String coloredName, int modelData) {
        this.id = id;
        this.displayName = displayName;
        this.coloredName = coloredName;
        this.modelData = modelData;
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getColoredName() {
        return coloredName;
    }

    public int getModelData() {
        return modelData;
    }

    public static ShotType fromId(String id) {
        if (id == null || id.isEmpty()) return null;
        String key = id.toLowerCase();

        for (ShotType type : values()) {
            if (type.id.equalsIgnoreCase(key)) {
                return type;
            }
        }

        return switch (key) {
            case "nuke", "orbital", "orbitalstrike" -> NUKE;
            case "sideways", "sidewaysstab" -> SIDEWAYS;
            case "wither", "withercannon" -> WITHER;
            case "wolf", "wolfrod" -> WOLF;
            case "minecart", "minecartregen" -> MINECART;
            case "boss", "bosscannon" -> BOSS;
            case "withernuke" -> WITHERNUKE;
            case "arrow", "arrowcannon" -> ARROW;
            case "portal", "portalstorm" -> PORTAL;
            case "stasis", "stasisrod" -> STASIS;
            default -> null;
        };
    }

    public ItemStack createRod(int tier) {
        tier = Math.max(1, Math.min(3, tier));
        if (this == STASIS) tier = 1;

        ItemStack stack = new ItemStack(Items.FISHING_ROD);

        String name = coloredName;
        if (this != STASIS && tier > 1) {
            name += " " + (tier == 2 ? "II" : "III");
        }
        stack.set(DataComponents.CUSTOM_NAME, Component.literal(name));

        // Distinct look per shot (resource pack models)
        stack.set(DataComponents.CUSTOM_MODEL_DATA,
                new CustomModelData(List.of((float) modelData), List.of(), List.of(), List.of()));

        CompoundTag tag = new CompoundTag();
        tag.putString("obs_canon_type", id);
        if (this != STASIS) {
            tag.putInt("obs_canon_tier", tier);
        }
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

        return stack;
    }

    public ItemStack createRod() {
        return createRod(1);
    }

    public static ShotType fromStack(ItemStack stack) {
        if (stack == null || stack.isEmpty() || !stack.is(Items.FISHING_ROD)) {
            return null;
        }

        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) {
            return null;
        }

        CompoundTag tag = customData.copyTag();
        if (!tag.contains("obs_canon_type")) {
            return null;
        }

        return fromId(tag.getStringOr("obs_canon_type", ""));
    }

    public static int getTierFromStack(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return 1;

        CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
        if (customData == null) return 1;

        CompoundTag tag = customData.copyTag();
        int tier = tag.getIntOr("obs_canon_tier", 1);
        return Math.max(1, Math.min(3, tier));
    }
}
