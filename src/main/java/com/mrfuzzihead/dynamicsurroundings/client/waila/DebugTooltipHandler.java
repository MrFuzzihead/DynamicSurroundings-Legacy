package com.mrfuzzihead.dynamicsurroundings.client.waila;

import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import com.mrfuzzihead.dynamicsurroundings.ModOptions;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/**
 * Appends DS authoring information (the registry name) to item tooltips.
 *
 * <p>
 * This hook only exists for pack authors, so it is opt-in: {@code ModOptions.debugTooltips} defaults to false and the
 * handler is registered on the Forge bus by {@link WailaHandler#register()} only when the flag is set at startup. The
 * flag is re-checked per event, so turning it off takes effect immediately without a restart.
 * </p>
 */
public final class DebugTooltipHandler {

    @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = false)
    public void onItemTooltip(ItemTooltipEvent event) {
        if (!ModOptions.debugTooltips) {
            return;
        }

        if (event == null || event.itemStack == null || event.toolTip == null) {
            return;
        }

        TooltipInfo.appendRegistryLine(event.toolTip, event.itemStack, null);
    }
}
