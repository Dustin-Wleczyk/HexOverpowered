package io.yukkuric.hexop.interop.hexal;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import ram.talia.hexal.common.blocks.entity.BlockEntityMediafiedStorage;

final class NexusMenu extends AbstractContainerMenu {
    private static final int VISIBLE_SLOTS = 54;

    private final BlockEntityMediafiedStorage storage;
    private final ResourceHandler<ItemResource> items;

    NexusMenu(int id, Inventory inventory, BlockEntityMediafiedStorage storage) {
        super(MenuType.GENERIC_9x6, id);
        this.storage = storage;
        this.items = storage.getItemTransfer();
        var layout = new SimpleContainer(VISIBLE_SLOTS);
        for (int slot = 0; slot < VISIBLE_SLOTS; slot++) {
            addSlot(new NexusSlot(layout, slot));
        }
        addStandardInventorySlots(inventory, 8, 139);
    }

    @Override
    public boolean stillValid(Player player) {
        return NexusIntegration.enablesMenu() && Container.stillValidBlockEntity(storage, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (!stillValid(player)) return ItemStack.EMPTY;
        var slot = getSlot(index);
        var stack = slot.getItem();
        if (stack.isEmpty()) return ItemStack.EMPTY;
        var original = stack.copy();
        if (index < VISIBLE_SLOTS) {
            if (!moveItemStackTo(stack, VISIBLE_SLOTS, slots.size(), true)) return ItemStack.EMPTY;
            slot.remove(original.getCount() - stack.getCount());
        } else {
            try (var transaction = Transaction.openRoot()) {
                int moved = items.insert(ItemResource.of(stack), stack.getCount(), transaction);
                if (moved == 0) return ItemStack.EMPTY;
                transaction.commit();
                stack.shrink(moved);
            }
            slot.setByPlayer(stack);
        }
        return original;
    }

    private final class NexusSlot extends Slot {
        private final int index;

        NexusSlot(Container layout, int index) {
            super(layout, index, 8 + (index % 9) * 18, 18 + (index / 9) * 18);
            this.index = index;
        }

        @Override
        public ItemStack getItem() {
            var resource = items.getResource(index);
            if (resource.isEmpty()) return ItemStack.EMPTY;
            int visible = Math.min(items.getAmountAsInt(index), resource.toStack().getMaxStackSize());
            return resource.toStack(visible);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return NexusIntegration.enablesMenu() && !stack.isEmpty()
                && items.getCapacityAsLong(index, ItemResource.of(stack)) > items.getAmountAsLong(index);
        }

        @Override
        public boolean mayPickup(Player player) {
            return stillValid(player);
        }

        @Override
        public ItemStack remove(int count) {
            var resource = items.getResource(index);
            if (resource.isEmpty() || !NexusIntegration.enablesMenu()) return ItemStack.EMPTY;
            try (var transaction = Transaction.openRoot()) {
                int moved = items.extract(index, resource, count, transaction);
                transaction.commit();
                return moved == 0 ? ItemStack.EMPTY : resource.toStack(moved);
            }
        }

        @Override
        public ItemStack safeInsert(ItemStack stack, int count) {
            if (!mayPlace(stack)) return stack;
            try (var transaction = Transaction.openRoot()) {
                int moved = items.insert(index, ItemResource.of(stack), Math.min(stack.getCount(), count), transaction);
                transaction.commit();
                stack.shrink(moved);
            }
            return stack;
        }

        @Override
        public void set(ItemStack stack) {
            var previous = getItem();
            if (stack.isEmpty()) {
                remove(previous.getCount());
            } else if (previous.isEmpty() || ItemStack.isSameItemSameComponents(previous, stack)) {
                int delta = stack.getCount() - previous.getCount();
                if (delta < 0) {
                    remove(-delta);
                } else if (delta > 0) {
                    safeInsert(stack.copy(), delta);
                }
            }
        }
    }
}
