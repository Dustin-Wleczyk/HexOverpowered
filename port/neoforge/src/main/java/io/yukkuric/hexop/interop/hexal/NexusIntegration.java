package io.yukkuric.hexop.interop.hexal;

import io.yukkuric.hexop.HexOPConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.DelegatingResourceHandler;
import net.neoforged.neoforge.transfer.EmptyResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import org.jetbrains.annotations.Nullable;
import ram.talia.hexal.HexalNative;
import ram.talia.hexal.common.blocks.entity.BlockEntityMediafiedStorage;

public final class NexusIntegration {
    private NexusIntegration() {}

    private static final boolean SUPPORTED = hasTransferApi();

    private static boolean hasTransferApi() {
        try {
            BlockEntityMediafiedStorage.class.getMethod("getItemTransfer");
            return true;
        } catch (NoSuchMethodException | LinkageError ignored) {
            return false;
        }
    }

    public static void register(RegisterCapabilitiesEvent event) {
        if (SUPPORTED) {
            event.registerBlockEntity(Capabilities.Item.BLOCK, HexalNative.Companion.getSTORAGE_ENTITY().get(),
                (storage, side) -> HexOPConfig.EnablesMoteItemHandler()
                    ? new DelegatingResourceHandler<ItemResource>(() -> HexOPConfig.EnablesMoteItemHandler()
                        ? storage.getItemTransfer() : EmptyResourceHandler.instance())
                    : null);
        }
    }

    public static boolean enablesMenu() {
        return SUPPORTED && HexOPConfig.EnablesMoteItemHandler() && HexOPConfig.EnablesMoteChestGUI();
    }

    @Nullable
    public static MenuProvider menuProvider(Level level, BlockPos pos) {
        if (!enablesMenu() || !(level.getBlockEntity(pos) instanceof BlockEntityMediafiedStorage storage)) {
            return null;
        }
        return new SimpleMenuProvider((id, inventory, player) -> new NexusMenu(id, inventory, storage),
            Component.translatable("hexop.mote.chest.title"));
    }
}
