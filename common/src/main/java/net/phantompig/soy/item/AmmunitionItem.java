package net.phantompig.soy.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface AmmunitionItem {
    ItemStack fire(LivingEntity livingEntity, ItemStack gun, ItemStack ammunition, float power, float inaccuracy);
}
