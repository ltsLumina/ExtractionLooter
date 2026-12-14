package com.lum.extractionlooter.block.entity;

import com.lum.extractionlooter.ExtractionLooter;
import com.lum.extractionlooter.ModBlockEntities;
import com.lum.extractionlooter.block.ImplementedContainer;
import com.lum.extractionlooter.menu.LootableMenu;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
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
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class LootableBlockEntity extends BlockEntity implements ImplementedContainer, MenuProvider {
    public static final int CONTAINER_SIZE = 3*3;
    public static final Item UNKNOWN_SLOT = Items.STAINED_GLASS_PANE.gray();
    private static final ResourceKey<LootTable> LOOT_TABLE =
            ResourceKey.create(
                    Registries.LOOT_TABLE,
                    ExtractionLooter.id("blocks/lootable")
            );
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

        final float REVEALS_PER_SECOND = 1.5f;

        if (entity.tickCounter >= 20 / REVEALS_PER_SECOND) {
            entity.tickCounter = 0;

            int rand = entity.getNextUniqueNumber();
            if (entity.IsRandInRange(rand, CONTAINER_SIZE))
            {
                ItemStack loot = entity.getRandomLoot((ServerLevel) level);
                entity.setItem(rand, loot);
                entity.setChanged(); // marks chunk dirty
            }
        }
    }

    private ItemStack getRandomLoot(ServerLevel level) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(LOOT_TABLE);
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(this.worldPosition))
                .create(LootContextParamSets.CHEST);

        var stacks = table.getRandomItems(params);
        return stacks.isEmpty() ? ItemStack.EMPTY : stacks.getFirst();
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
    private boolean IsRandInRange(int rand, int range) {
        return rand >= 0 && rand < range;
    }
}