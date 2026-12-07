package com.mrfuzzihead.dynamicsurroundings.client.waila;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

public class TooltipInfoTest {

    @Test
    public void registryNameIsRequired() {
        assertNull(TooltipInfo.registryLine(null, false, 0, null));
        assertNull(TooltipInfo.registryLine("", false, 0, null));
    }

    @Test
    public void plainItemsShowOnlyTheRegistryName() {
        assertEquals("minecraft:iron_ingot", TooltipInfo.registryLine("minecraft:iron_ingot", false, 0, null));
    }

    @Test
    public void subtypesAppendTheDamageValue() {
        assertEquals("minecraft:wool:14", TooltipInfo.registryLine("minecraft:wool", true, 14, null));
    }

    @Test
    public void blockHoversAppendTheMetadata() {
        assertEquals("minecraft:stone[3]", TooltipInfo.registryLine("minecraft:stone", false, 0, 3));
        assertEquals("minecraft:wool:14[3]", TooltipInfo.registryLine("minecraft:wool", true, 14, 3));
    }

    @Test
    public void nothingIsAppendedWithoutATooltipOrStack() {
        assertFalse(TooltipInfo.appendRegistryLine(null, null, null));

        List<String> tooltip = new ArrayList<>();
        assertFalse(TooltipInfo.appendRegistryLine(tooltip, null, null));
        assertTrue(tooltip.isEmpty());
    }
}
