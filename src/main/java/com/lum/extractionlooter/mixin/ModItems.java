package com.lum.extractionlooter.mixin;

import com.lum.extractionlooter.ModItemIds;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import java.util.function.Function;

public class ModItems {
    public static Item register(ResourceKey<Item> itemKey, Function<Item.Properties, Item> itemFactory, Item.Properties settings)
    {
        // Create the item instance.
        Item item = itemFactory.apply(settings.setId(itemKey));

        // Register the item.
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);

        return item;
    }

    public static final Item SUSPICIOUS_SUBSTANCE = register(ModItemIds.SUSPICIOUS_SUBSTANCE, Item::new, new Item.Properties());

    public static void initialize()
    {
        // Calling a method on a class statically initializes it if it hasn't been previously loaded - this means that all static fields are evaluated.
        // This is what this dummy initialize method is for.
        // src: https://docs.fabricmc.net/develop/items/first-item
    }
}