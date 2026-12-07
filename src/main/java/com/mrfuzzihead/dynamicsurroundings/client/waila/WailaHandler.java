package com.mrfuzzihead.dynamicsurroundings.client.waila;

import java.util.List;

import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;

import com.mrfuzzihead.dynamicsurroundings.ModLog;
import com.mrfuzzihead.dynamicsurroundings.ModOptions;
import com.mrfuzzihead.dynamicsurroundings.client.footsteps.Footsteps;
import com.mrfuzzihead.dynamicsurroundings.client.footsteps.mcpackage.interfaces.IBlockMap;

import cpw.mods.fml.common.Optional.Interface;
import cpw.mods.fml.common.Optional.Method;
import cpw.mods.fml.common.event.FMLInterModComms;
import mcp.mobius.waila.api.IWailaConfigHandler;
import mcp.mobius.waila.api.IWailaDataAccessor;
import mcp.mobius.waila.api.IWailaDataProvider;
import mcp.mobius.waila.api.IWailaRegistrar;

/**
 * WAILA bridge that reports the block map data DS knows about a block.
 *
 * <p>
 * The output is authoring information, not gameplay information: it is only registered when
 * {@code ModOptions.debugTooltips} is enabled, and it never adds a mod name or a DS label to the tooltip (WAILA
 * already reports the owning mod). The item tooltip half lives in {@link DebugTooltipHandler}.
 * </p>
 */
@Interface(iface = "mcp.mobius.waila.api.IWailaDataProvider", modid = "Waila")
public final class WailaHandler implements IWailaDataProvider {

    private static final WailaHandler INSTANCE = new WailaHandler();

    private WailaHandler() {}

    private List<String> gatherText(ItemStack stack, List<String> text, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        if (stack == null || stack.getItem() == null) {
            return text;
        }

        TooltipInfo.appendRegistryLine(text, stack, accessor != null ? accessor.getMetadata() : null);

        if (accessor != null && Footsteps.INSTANCE != null) {
            IBlockMap bm = Footsteps.INSTANCE.getBlockMap();
            if (bm != null) {
                bm.collectData(accessor.getBlock(), accessor.getMetadata(), text);
            }
        }

        return text;
    }

    @Method(modid = "Waila")
    public static void callbackRegister(IWailaRegistrar register) {
        ModLog.info("Registering Waila handler...");
        register.registerTailProvider(INSTANCE, Block.class);
    }

    @Method(modid = "Waila")
    public List<String> getWailaHead(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return this.gatherText(itemStack, currenttip, accessor, config);
    }

    @Method(modid = "Waila")
    public List<String> getWailaBody(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return this.gatherText(itemStack, currenttip, accessor, config);
    }

    @Method(modid = "Waila")
    public List<String> getWailaTail(ItemStack itemStack, List<String> currenttip, IWailaDataAccessor accessor,
        IWailaConfigHandler config) {
        return this.gatherText(itemStack, currenttip, accessor, config);
    }

    public ItemStack getWailaStack(IWailaDataAccessor accessor, IWailaConfigHandler config) {
        return null;
    }

    public NBTTagCompound getNBTData(EntityPlayerMP arg0, TileEntity arg1, NBTTagCompound arg2, World arg3, int arg4,
        int arg5, int arg6) {
        return null;
    }

    /**
     * Registers the debug tooltip hooks, but only when the player opted in via {@code ModOptions.debugTooltips}.
     */
    public static void register() {
        if (!ModOptions.debugTooltips) {
            ModLog.debug("Debug tooltips are disabled; WAILA and item tooltip info is not registered");
            return;
        }

        MinecraftForge.EVENT_BUS.register(new DebugTooltipHandler());
        FMLInterModComms.sendMessage("Waila", "register", WailaHandler.class.getName() + ".callbackRegister");
    }
}
