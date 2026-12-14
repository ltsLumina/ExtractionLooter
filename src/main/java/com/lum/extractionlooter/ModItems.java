package com.lum.extractionlooter;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.ItemEnchantments;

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

    public static final Item SUSPICIOUS_SUBSTANCE = register(ModItemIds.SUSPICIOUS_SUBSTANCE, Item::new, new Item.Properties().stacksTo(16));

    public static final Item SWORD_MOD = register(ModItemIds.SWORD_MOD, Item::new,
            new Item.Properties()
                    .stacksTo(1)
                    .rarity(Rarity.RARE)
                    .component(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true)
                    .delayedComponent(DataComponents.STORED_ENCHANTMENTS, lookup -> {
                        var enchantments = lookup.lookupOrThrow(Registries.ENCHANTMENT);
                        var stored = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
                        stored.set(enchantments.getOrThrow(Enchantments.SHARPNESS), 3);
                        stored.set(enchantments.getOrThrow(Enchantments.LOOTING), 2);
                        return stored.toImmutable();
                    }));

    public static void initialize()
    {
        // Calling a method on a class statically initializes it if it hasn't been previously loaded - this means that all static fields are evaluated.
        // That is what this dummy initialize method is for.
        // src: https://docs.fabricmc.net/develop/items/first-item

        // Get the event for modifying entries in the ingredients group.
        // And register an event handler that adds our suspicious item to the ingredients group.
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS)
                .register((creativeTab) -> {
                    creativeTab.accept(ModItems.SUSPICIOUS_SUBSTANCE);
                    creativeTab.accept(ModItems.SWORD_MOD);
                });
    }
}