package com.lum.extractionlooter.block;

import com.lum.extractionlooter.ModBlockEntities;
import com.lum.extractionlooter.block.entity.CounterBlockEntity;
import com.lum.extractionlooter.block.entity.LootableBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class LootableBlock extends BaseEntityBlock {

    public LootableBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof LootableBlockEntity lootableBlockEntity) {
            NonNullList<ItemStack> revealedItems = NonNullList.withSize(
                    lootableBlockEntity.getContainerSize(),
                    ItemStack.EMPTY
            );

            for (int slot = 0; slot < lootableBlockEntity.getContainerSize(); slot++) {
                ItemStack stack = lootableBlockEntity.getItem(slot);
                if (!stack.isEmpty() && !stack.is(LootableBlockEntity.UNKNOWN_SLOT)) {
                    revealedItems.set(slot, stack.copy());
                }
                lootableBlockEntity.setItem(slot, ItemStack.EMPTY);
            }

            Containers.dropContents(level, pos, revealedItems);
        }

        return super.playerWillDestroy(level, pos, state, player);
    }

    //region use
    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level world, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {

        //region use
        if (!(world.getBlockEntity(pos) instanceof LootableBlockEntity lootableBlockEntity)) {
            return InteractionResult.PASS;
        }

        if (!player.getItemInHand(hand).isEmpty() && lootableBlockEntity.isEmpty()) {
            lootableBlockEntity.setItem(0, player.getItemInHand(hand).copy());
            player.getItemInHand(hand).setCount(0);
        }
        //endregion use

        //region place
        if (!lootableBlockEntity.canPlaceItem(0, stack)) {
            return InteractionResult.PASS;
        }
        //endregion place

        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof LootableBlockEntity lootableBlockEntity) {
            player.openMenu(lootableBlockEntity);

            level.playSound(
                    null,
                    pos.getX() + 0.5,
                    pos.getY() + 0.5,
                    pos.getZ() + 0.5,
                    SoundEvents.BARREL_OPEN,
                    SoundSource.BLOCKS,
                    1.0F,
                    1.0F
            );
        }

        return InteractionResult.SUCCESS;
    }
    //endregion use

    // #region block
    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LootableBlockEntity(pos, state);
    }
    // #endregion block

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.LOOTABLE_BLOCK_ENTITY, LootableBlockEntity::tick);
    }
}
