package com.mrfuzzihead.dynamicsurroundings.client.waila;

import java.util.List;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import org.apache.commons.lang3.StringUtils;

import cpw.mods.fml.common.registry.GameData;

/**
 * Builds the debug lines Dynamic Surroundings can append to WAILA hovers and item tooltips.
 *
 * <p>
 * All of this is authoring information: the registry name of a block or item, so that the exact string can be copied
 * into the DS block/biome/dimension config files. Nothing here is read by any DS runtime feature, which is why the
 * output is opt-in via {@code ModOptions.debugTooltips}. The class deliberately has no WAILA dependency so it can be
 * exercised by the unit tests and by the client game test.
 * </p>
 */
public final class TooltipInfo {

    private TooltipInfo() {}

    /**
     * @param stack stack to look up
     * @return the registry name of the item behind {@code stack} (for example {@code minecraft:iron_ingot}), or
     *         {@code null} when the stack has no registered item
     */
    public static String registryName(ItemStack stack) {
        if (stack == null) {
            return null;
        }

        Item item = stack.getItem();
        if (item == null) {
            return null;
        }

        return GameData.getItemRegistry()
            .getNameForObject(item);
    }

    /**
     * Formats the registry line shown in a tooltip.
     *
     * @param registryName registry name of the item, for example {@code minecraft:iron_ingot}
     * @param hasSubtypes  whether the item uses its damage value as a subtype
     * @param damage       damage/meta value of the stack
     * @param metadata     block metadata reported by WAILA, or {@code null} outside of a block hover
     * @return the formatted line, or {@code null} when there is no registry name to show
     */
    public static String registryLine(String registryName, boolean hasSubtypes, int damage, Integer metadata) {
        if (StringUtils.isEmpty(registryName)) {
            return null;
        }

        StringBuilder builder = new StringBuilder(registryName);
        if (hasSubtypes) {
            builder.append(':')
                .append(damage);
        }
        if (metadata != null) {
            builder.append('[')
                .append(metadata)
                .append(']');
        }

        return builder.toString();
    }

    /**
     * Appends the registry line for {@code stack} to {@code tooltip}.
     *
     * @param tooltip  tooltip to append to
     * @param stack    stack being hovered
     * @param metadata block metadata reported by WAILA, or {@code null} outside of a block hover
     * @return true when a line was appended
     */
    public static boolean appendRegistryLine(List<String> tooltip, ItemStack stack, Integer metadata) {
        if (tooltip == null || stack == null) {
            return false;
        }

        String line = registryLine(registryName(stack), stack.getHasSubtypes(), stack.getItemDamage(), metadata);
        if (line == null) {
            return false;
        }

        tooltip.add(line);
        return true;
    }
}
