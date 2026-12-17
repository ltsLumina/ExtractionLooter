package com.lum.extractionlooter.block.entity;

import com.lum.extractionlooter.ExtractionLooter;
import com.lum.extractionlooter.ModBlockEntities;
import com.lum.extractionlooter.block.ImplementedContainer;
import com.lum.extractionlooter.menu.LootableMenu;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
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
import net.minecraft.world.item.component.TooltipDisplay;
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
import org.jetbrains.annotations.Nullable;
import org.jspecify.annotations.NonNull;

public class LootableBlockEntity extends BlockEntity implements ImplementedContainer, MenuProvider {
    public static final int CONTAINER_SIZE = 3*3;
    public static final Item UNKNOWN_SLOT = Items.STAINED_GLASS_PANE.gray();
    public static final Item HINT_SLOT = Items.STAINED_GLASS_PANE.green();
    private static final ResourceKey<LootTable> LOOT_TABLE =
            ResourceKey.create(
                    Registries.LOOT_TABLE,
                    ExtractionLooter.id("blocks/lootable")
            );
    private final NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, getNewUnknownSlot());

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
        return !stack.is(UNKNOWN_SLOT) && !stack.is(HINT_SLOT);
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

        if (getLevel() != null) {
            getLevel().playPlayerSound(
                    SoundEvents.BARREL_OPEN,
                    SoundSource.BLOCKS,
                    1.0f,
                    1.0f
            );
        }
    }

    public static void grantAdvancement(ServerPlayer player, Identifier advancementId) {
        MinecraftServer server = player.level().getServer();

        AdvancementHolder holder = server.getAdvancements().get(advancementId);
        if (holder == null) return;

        AdvancementProgress progress = player.getAdvancements().getOrStartProgress(holder);
        if (!progress.isDone()) {
            for (String criterion : progress.getRemainingCriteria()) {
                player.getAdvancements().award(holder, criterion);
            }
        }
    }

    private ItemStack getNewSlot(Item item)
    {
        var slot = new ItemStack(item);
        slot.set(DataComponents.TOOLTIP_DISPLAY, new TooltipDisplay(true, new ReferenceLinkedOpenHashSet<>()));
        return slot;
    }

    private ItemStack getNewUnknownSlot()
    {
        return getNewSlot(UNKNOWN_SLOT);
    }

    private ItemStack getNewHintSlot()
    {
        return getNewSlot(HINT_SLOT);
    }

    public void onMenuClosed() {
        this.openCount = Math.max(0, this.openCount - 1);
        this.tickCounter = 0;
        rand = -1;

        for (int slot = 0; slot < CONTAINER_SIZE; slot++) {
            if (getItem(slot).is(HINT_SLOT)) {
                setItem(slot, getNewUnknownSlot());
            }
        }

        this.setChanged();

        if (getLevel() != null) {
            getLevel().playPlayerSound(
                    SoundEvents.BARREL_CLOSE,
                    SoundSource.BLOCKS,
                    1.0f,
                    1.0f
            );
        }
    }

    public boolean isOpen() {
        return this.openCount > 0;
    }
    //endregion

    int tickCounter;
    int revealedSlots;
    final static float REVEALS_PER_SECOND = 1.25f;
    int rand = -1;

    private static int getTicksPerReveal(){
        return Math.round(20.f / REVEALS_PER_SECOND);
    }
    public static void tick(Level level, BlockPos blockPos, BlockState blockState, LootableBlockEntity entity) {

        if (level.isClientSide() ||
                !entity.isOpen() ||
                entity.revealedSlots >= CONTAINER_SIZE)
            return;

        entity.tickCounter++;

        if (entity.tickCounter == getTicksPerReveal() / 2) {
            // play search sound
            entity.S_playSound(level, blockPos, SoundEvents.BRUSH_SAND, SoundSource.UI, 1.0f, 1.0f);

            // hint next slot
            entity.rand = entity.getNextUniqueNumber();
            if (entity.IsRandInRange(entity.rand, CONTAINER_SIZE)){
                entity.setItem(entity.rand, entity.getNewHintSlot());
            }
        }

        if (entity.tickCounter >= getTicksPerReveal()) {
            entity.tickCounter = 0;

            if (entity.IsRandInRange(entity.rand, CONTAINER_SIZE))
            {
                ItemStack loot = entity.getRandomLoot((ServerLevel) level);
                entity.commitUniqueNumber(entity.rand);
                entity.setItem(entity.rand, loot);
                entity.setChanged(); // marks chunk dirty
                entity.rand = -1;

                // play item reveal sfx
                entity.S_playSound(level, blockPos, SoundEvents.BRUSH_SAND_COMPLETED, SoundSource.UI, 1.f, 1.f);

                entity.revealedSlots++;

                if (entity.revealedSlots >= CONTAINER_SIZE) {
                    entity.S_playSound(level, blockPos, SoundEvents.CANDLE_EXTINGUISH, SoundSource.BLOCKS, 1.f, 1.f);
                    entity.S_playSound(level, blockPos, SoundEvents.PLAYER_LEVELUP, SoundSource.BLOCKS, 0.5f, 1.f);

                    for (ServerPlayer player : PlayerLookup.tracking(entity)) {
                        if (player.containerMenu instanceof LootableMenu) {
                            grantAdvancement(player, ExtractionLooter.id("lootable"));
                        }
                    }
                }
            }
        }
    }

    // Plays a server-side (multicast) sound at the block's position.
    private void S_playSound(Level level, BlockPos pos, SoundEvent soundEvent, SoundSource soundSource, float volume, float pitch)
    {
        level.playSound(
                null,
                pos.getX() + 0.5,
                pos.getY() + 0.5,
                pos.getZ() + 0.5,
                soundEvent,
                soundSource,
                volume,
                pitch
        );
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
        Util.shuffle(availableSlots, random);
    }

    public int getNextUniqueNumber() {
        for (int i = availableSlots.size() - 1; i >= 0; i--) {
            int slot = availableSlots.getInt(i);
            if (getItem(slot).is(UNKNOWN_SLOT) || getItem(slot).is(HINT_SLOT)) {
                return slot;
            }
        }
        return -1; // no unrevealed slots left
    }

    public void commitUniqueNumber(int slot) {
        for (int i = availableSlots.size() - 1; i >= 0; i--) {
            if (availableSlots.getInt(i) == slot) {
                availableSlots.removeInt(i);
                return;
            }
        }
    }

    /**
     * @return true if rand is within (exclusive) range.
     */
    private boolean IsRandInRange(int rand, int range) {
        return rand >= 0 && rand < range;
    }
}