package com.lum.extractionlooter;

import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;

public class ModBlockItemIds {
    private static BlockItemId create(String name) {
        Identifier id = ExtractionLooter.id(name);
        return BlockItemId.create(id, id);
    }

    public static final BlockItemId CONDENSED_DIRT = create("condensed_dirt");
    public static final BlockItemId COUNTER_BLOCK = create("counter");
    public static final BlockItemId LOOTABLE_BLOCK = create("lootable");
}