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
    NUKE("nuke", "Nuke Shot", "§cNuke Shot"),
    STAB("stab", "Stab Shot", "§6Stab Shot"),
    WITHER("wither", "Wither Cannon", "§5Wither Cannon"),
    WOLF("wolf", "Wolf Rod", "§aWolf Rod"),
    MINECART("minecart", "TNT Minecart Shot", "§eTNT Minecart Shot"),
    BOSS("boss", "Boss Cannon", "§4Boss Cannon"),
    WITHERNUKE("withernuke", "Wither Nuke", "§dWither Nuke"),
    ARROW("arrow", "Arrow Shot", "§bArrow Shot"),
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

    /**
     * Creates a fishing rod ItemStack configured for this shot type.
     */
    public ItemStack createRod() {
        ItemStack stack = new ItemStack(Items.FISHING_ROD);

        stack.set(DataComponents.CUSTOM_NAME, Component.literal(coloredName));

        CompoundTag tag = new CompoundTag();
        tag.putString("obs_canon_type", id);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));

        return stack;
    }

    /**
     * Checks if the given stack is one of our special rods and returns the type.
     */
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
}
