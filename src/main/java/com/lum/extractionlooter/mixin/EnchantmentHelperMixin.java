package com.lum.extractionlooter.mixin;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.lum.extractionlooter.ModItems;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @Inject(method = "getEnchantmentsForCrafting", at = @At("HEAD"), cancellable = true)
    private static void extractionlooter$readStored(ItemStack stack, CallbackInfoReturnable<ItemEnchantments> cir) {
        if (stack.is(ModItems.SWORD_MOD)) {
            cir.setReturnValue(stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY));
        }
    }
}