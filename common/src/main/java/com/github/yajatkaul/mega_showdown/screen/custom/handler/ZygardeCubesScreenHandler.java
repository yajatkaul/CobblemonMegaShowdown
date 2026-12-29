package com.github.yajatkaul.mega_showdown.screen.custom.handler;

import com.github.yajatkaul.mega_showdown.components.InventoryStorage;
import com.github.yajatkaul.mega_showdown.components.MegaShowdownDataComponents;
import com.github.yajatkaul.mega_showdown.screen.MegaShowdownMenuTypes;
import com.github.yajatkaul.mega_showdown.screen.custom.slot.ZygardeSlots;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class ZygardeCubesScreenHandler extends AbstractContainerMenu {
    private final ItemStack cube;
    private final InventoryStorage inventoryStorage;
    private final SimpleContainer cubeInv;
    private final Level level;
    private InventoryStorage lastSaved;

    public ZygardeCubesScreenHandler(int id, Inventory inv) {
        this(id, inv, ItemStack.EMPTY, null);
    }

    public ZygardeCubesScreenHandler(int id, Inventory inv, ItemStack cube, Level level) {
        super(MegaShowdownMenuTypes.ZYGARDE_CUBE_MENU.get(), id);
        this.cube = cube;
        this.level = level;

        this.inventoryStorage = cube.getOrDefault(MegaShowdownDataComponents.INVENTORY.get(), InventoryStorage.defaultStorage(2));

        if (level != null) {
            this.cubeInv = inventoryStorage.getInventory(level.registryAccess());
            this.lastSaved = cube.get(MegaShowdownDataComponents.INVENTORY.get());
            if (!cube.isEmpty()) this.cubeInv.addListener(container -> save());
        } else {
            this.cubeInv = new SimpleContainer(2);
        }

        this.addSlot(new ZygardeSlots(this.cubeInv, 0, 62, 36));
        this.addSlot(new ZygardeSlots(this.cubeInv, 1, 98, 36));

        addPlayerInventory(inv);
        addPlayerHotbar(inv);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(Player playerIn, int invSlot) {
        if (!playerIn.getInventory().contains(cube)) return ItemStack.EMPTY;

        ItemStack newStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(invSlot);
        if (slot.hasItem()) {
            ItemStack originalStack = slot.getItem();
            newStack = originalStack.copy();
            if (invSlot < this.cubeInv.getContainerSize()) {
                if (!this.moveItemStackTo(originalStack, this.cubeInv.getContainerSize(), this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(originalStack, 0, this.cubeInv.getContainerSize(), false)) {
                return ItemStack.EMPTY;
            }

            if (originalStack.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return newStack;
    }

    @Override
    public void clicked(int slotId, int dragType, ClickType clickType, Player player) {
        if (!player.getInventory().contains(cube)) return;

        if (slotId >= 0 && slotId < slots.size()) {
            Slot slot = slots.get(slotId);
            if (slot.hasItem() && slot.getItem() == this.cube) {
                return;
            }
        }

        super.clicked(slotId, dragType, clickType, player);
    }

    @Override
    public boolean stillValid(Player player) {
        return isCarriedBy(player) && Objects.equals(this.lastSaved, this.cube.get(MegaShowdownDataComponents.INVENTORY.get()));
    }

    private boolean isCarriedBy(Player player) {
        if (this.cube.isEmpty()) return false;

        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            if (inventory.getItem(i) == this.cube) return true;
        }
        return false;
    }

    private void save() {
        this.lastSaved = this.inventoryStorage.save(level.registryAccess(), this.cubeInv);
        this.cube.set(MegaShowdownDataComponents.INVENTORY.get(), this.lastSaved);
    }

    private void addPlayerInventory(Inventory playerInventory) {
        for (int i = 0; i < 3; ++i) {
            for (int l = 0; l < 9; ++l) {
                this.addSlot(new Slot(playerInventory, l + i * 9 + 9, 8 + l * 18, 84 + i * 18));
            }
        }
    }

    private void addPlayerHotbar(Inventory playerInventory) {
        for (int i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }
    }
}
