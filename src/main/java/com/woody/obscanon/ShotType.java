package com.woody.obscanon;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;

/**
 * All available orbital strike types.
 */
public enum ShotType {
    NUKE("nuke", "Orbital Strike", "§cOrbital Strike"),
    STAB("stab", "Stab Shot", "§6Stab Shot"),
    WITHER("wither", "Wither Cannon", "§5Wither Cannon"),
    WOLF("wolf", "Wolf Rod", "§aWolf Rod"),
    MINECART("minecart", "TNT Minecart Regen", "§eTNT Minecart Regen"),
    BOSS("boss", "Boss Cannon", "§4Boss Cannon"),
    WITHERNUKE("withernuke", "Wither Nuke", "§dWither Nuke"),
    ARROW("arrow", "Arrow Cannon", "§bArrow Cannon"),
    PORTAL("portal", "Portal Storm", "§5Portal Storm"),
    STASIS("stasis", "Stasis Rod", "§3Stasis Rod");

    private final String id;
    private final String displayName;
    private final String coloredName;

    ShotType(String id, String displayName, String coloredName) {
        this.id = id;
        this.displayName = displayName;
        this.coloredName = coloredName;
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

    public static ShotType fromId(String id) {
        for (ShotType type : values()) {
            if (type.id.equalsIgnoreCase(id)) {
                return type;
            }
        }
        return null;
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
