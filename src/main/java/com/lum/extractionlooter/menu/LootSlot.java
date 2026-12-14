package com.lum.extractionlooter.menu;

import com.lum.extractionlooter.block.entity.LootableBlockEntity;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class LootSlot extends Slot {
    public LootSlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }

    @Override
    public boolean mayPickup(Player player) {
        return !this.getItem().is(LootableBlockEntity.UNKNOWN_SLOT)
                && !this.getItem().is(LootableBlockEntity.HINT_SLOT);
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return false; // players can only take items out, never put them in
    }
}