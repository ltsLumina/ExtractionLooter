package com.lum.extractionlooter;

import com.lum.extractionlooter.menu.LootableMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class ModMenuTypes {
    public static final MenuType<LootableMenu> LOOTABLE_MENU = register("lootable", LootableMenu::new);

    public static <T extends AbstractContainerMenu> MenuType<T> register(
            String name,
            MenuType.MenuSupplier<T> constructor
    ) {
        return Registry.register(BuiltInRegistries.MENU, ExtractionLooter.id(name), new MenuType<>(constructor, FeatureFlagSet.of()));
    }
}
