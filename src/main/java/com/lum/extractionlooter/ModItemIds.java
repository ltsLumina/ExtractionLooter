package com.lum.extractionlooter;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class ModItemIds {
    public static ResourceKey<Item> create(String name)
    {
        // Create the item key.
        return ResourceKey.create(Registries.ITEM, ExtractionLooter.id(name));
    }

    public static final ResourceKey<Item> SUSPICIOUS_SUBSTANCE = create("suspicious_substance");
    public static final ResourceKey<Item> SWORD_MOD = create("sword_mod");
}