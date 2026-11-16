package com.lum.extractionlooter.block.entity;

import com.lum.extractionlooter.ExtractionLooter;
import com.lum.extractionlooter.ModBlockEntities;
import com.lum.extractionlooter.block.ImplementedContainer;
import com.lum.extractionlooter.menu.LootableMenu;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Random;

public class LootableBlockEntity extends BlockEntity implements ImplementedContainer, MenuProvider {
    public static final int CONTAINER_SIZE = 3*3;
    public static final Item UNKNOWN_SLOT = Items.STAINED_GLASS_PANE.gray();
    private final NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, new ItemStack(UNKNOWN_SLOT));

    public LootableBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LOOTABLE_BLOCK_ENTITY, pos, state);

        tickCounter = 0;
        resetPool(0, CONTAINER_SIZE - 1, RandomSource.create());
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public boolean canTakeItem(Container target, int slot, ItemStack stack) {
        return !stack.is(UNKNOWN_SLOT);
    }

    @Override
    public NonNullList<ItemStack> getItems() {
        return this.items;
    }

    //region Save/Load
    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, this.items);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
    }
    //endregion

    //region MenuProvider
    @Override
    @NonNull
    public Component getDisplayName() {
        return Component.literal("Lootable Container");
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new LootableMenu(containerId, inventory, this);
    }
    //endregion

    //region Open/Closed
    private int openCount = 0;

    public void onMenuOpened() {
        this.openCount++;

        this.tickCounter = 0;
        this.setChanged();
    }

    public void onMenuClosed() {
        this.openCount = Math.max(0, this.openCount - 1);

        this.tickCounter = 0;
        this.setChanged();
    }

    public boolean isOpen() {
        return this.openCount > 0;
    }
    //endregion

    int tickCounter;

    public static void tick(Level level, BlockPos blockPos, BlockState blockState, LootableBlockEntity entity) {
        if (level.isClientSide()) return;
        if (!entity.isOpen()) return;

        entity.tickCounter++;
        if (entity.tickCounter >= 20) {
            entity.tickCounter = 0;

            int rand = entity.getNextUniqueNumber();
            if (entity.getIsRandInRange(rand, CONTAINER_SIZE))
            {
                entity.setItem(rand, new ItemStack(Items.DIAMOND));
                entity.setChanged(); // Marks chunk dirty; open menus auto-sync on next tick
            }
        }
    }

    private final IntArrayList availableSlots = new IntArrayList(CONTAINER_SIZE);

    public void resetPool(int min, int max, RandomSource random) {
        availableSlots.clear();
        for (int i = min; i <= max; i++) {
            availableSlots.add(i);
        }
        ExtractionLooter.LOGGER.info("availableSlots contains {} elements.", availableSlots.size());
        Util.shuffle(availableSlots, random);
    }

    public int getNextUniqueNumber() {
        while (!availableSlots.isEmpty()) {
            int slot = availableSlots.removeInt(availableSlots.size() - 1);
            if (getItem(slot).is(UNKNOWN_SLOT)) {
                return slot;
            }
        }
        return -1; // no unrevealed slots left
    }

    /**
     * @return true if rand is within (exclusive) range.
     */
    private boolean getIsRandInRange(int rand, int range) {
        return rand >= 0 && rand < range;
    }
}