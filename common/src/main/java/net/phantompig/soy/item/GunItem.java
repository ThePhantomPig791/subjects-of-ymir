package net.phantompig.soy.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface GunItem {
    void fire(Level level, ItemStack stack, LivingEntity entity, int timeCharged);
}
