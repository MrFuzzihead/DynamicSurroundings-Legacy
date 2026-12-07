package com.mrfuzzihead.dynamicsurroundings.gametest;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.mrfuzzihead.dynamicsurroundings.ModOptions;
import com.mrfuzzihead.dynamicsurroundings.client.waila.DebugTooltipHandler;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * Client-only in-game assertions for the debug tooltip output.
 *
 * <p>
 * Run by {@link ClientSmokeTest} ({@code ./gradlew clientSmokeTest}) once a world and a player exist, because the
 * behaviour under test is the real Forge {@link ItemTooltipEvent} path with the real item registry. Both halves of the
 * contract are asserted: a normal player sees nothing from DS, and the opt-in debug flag adds the registry name
 * without labelling vanilla items as Dynamic Surroundings items.
 * </p>
 */
@SideOnly(Side.CLIENT)
final class ClientGameTests {

    private static final String PREFIX = "[DS-CLIENT-GAMETEST]";
    private static final String IRON_INGOT = "minecraft:iron_ingot";

    private ClientGameTests() {}

    /**
     * Posts item tooltip events and checks what DS contributes to them.
     *
     * @param player player used for the event, may be {@code null}
     * @return the number of failed assertions
     */
    static int checkTooltips(EntityPlayer player) {
        boolean previousDebugTooltips = ModOptions.debugTooltips;
        int failures = 0;
        try {
            ModOptions.debugTooltips = false;
            failures += checkLines("debug tooltips off: item tooltips carry no DS lines", postTooltip(player), false);

            ModOptions.debugTooltips = true;
            failures += checkLines("debug tooltips on: the registry name is appended", postTooltip(player), true);
        } finally {
            ModOptions.debugTooltips = previousDebugTooltips;
        }
        return failures;
    }

    private static List<String> postTooltip(EntityPlayer player) {
        List<String> tooltip = new ArrayList<>();
        DebugTooltipHandler handler = new DebugTooltipHandler();
        MinecraftForge.EVENT_BUS.register(handler);
        try {
            MinecraftForge.EVENT_BUS
                .post(new ItemTooltipEvent(new ItemStack(Items.iron_ingot), player, tooltip, false));
        } finally {
            MinecraftForge.EVENT_BUS.unregister(handler);
        }
        return tooltip;
    }

    private static int checkLines(String description, List<String> tooltip, boolean expectRegistryLine) {
        boolean hasRegistryLine = tooltip.contains(IRON_INGOT);
        boolean hasDsLabel = tooltip.stream()
            .filter(line -> line != null)
            .map(EnumChatFormatting::getTextWithoutFormattingCodes)
            .anyMatch(line -> line.contains("dynamicsurroundings"));

        int failures = 0;
        if (hasRegistryLine != expectRegistryLine) {
            failures++;
            print("FAIL " + description + " tooltip=" + tooltip);
        } else {
            print("ok   " + description);
        }

        if (hasDsLabel) {
            failures++;
            print("FAIL an item is labelled as a DS item tooltip=" + tooltip);
        }
        return failures;
    }

    private static void print(String message) {
        System.out.println(PREFIX + " " + message);
    }
}
