package com.lum.extractionlooter;

import java.util.function.Function;

import com.lum.extractionlooter.block.CounterBlock;
import com.lum.extractionlooter.block.LootableBlock;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class ModBlocks {
    private static Block register(ResourceKey<Block> id, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties properties) {
        // Create the block instance
        Block block = blockFactory.apply(properties.setId(id));

        return Registry.register(BuiltInRegistries.BLOCK, id, block);
    }

    private static Block register(BlockItemId id, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties properties) {
        // Create the block instance
        Block block = register(id.block(), blockFactory, properties);

        // Create the block item instance
        BlockItem blockItem = new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(id.item()));
        Registry.register(BuiltInRegistries.ITEM, id.item(), blockItem);

        return block;
    }

    public static final Block CONDENSED_DIRT;

    static {
        SoundType base = SoundType.ROOTED_DIRT;

        SoundType sound = new SoundType(
                base.getVolume(),
                base.getPitch(),
                SoundEvents.DECORATED_POT_BREAK,
                base.getStepSound(),
                base.getPlaceSound(),
                base.getHitSound(),
                base.getFallSound()
        );

        CONDENSED_DIRT = register(
                ModBlockItemIds.CONDENSED_DIRT,
                Block::new,
                BlockBehaviour.Properties.of()
                        .sound(sound)
                        .instabreak()
        );
    }

    public static final Block COUNTER_BLOCK = register(
            ModBlockItemIds.COUNTER_BLOCK,
            CounterBlock::new,
            BlockBehaviour.Properties.of()
    );

    public static final Block LOOTABLE_BLOCK = register(
            ModBlockItemIds.LOOTABLE_BLOCK,
            LootableBlock::new,
            BlockBehaviour.Properties.of()
                    .sound(SoundType.WOOD)
                    .destroyTime(2.f)
                    .noLootTable() // doesn't drop anything
    );

    public static void initialize(){
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.BUILDING_BLOCKS).register((creativeTab) -> {
            creativeTab.accept(ModBlocks.CONDENSED_DIRT.asItem());
            creativeTab.accept(ModBlocks.LOOTABLE_BLOCK.asItem());
        });
    }
}