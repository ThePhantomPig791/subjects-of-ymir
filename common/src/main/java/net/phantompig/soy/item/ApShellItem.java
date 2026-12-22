package net.phantompig.soy.item;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.phantompig.soy.entity.BulletEntity;
import net.phantompig.soy.entity.SoyEntities;

public class ApShellItem extends Item implements AmmunitionItem {
    public ApShellItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack fire(LivingEntity livingEntity, ItemStack gun, ItemStack ammunition, float power, float inaccuracy) {
        Level level = livingEntity.level();
        for (int i = 0; i < 18; i++) {
            BulletEntity bulletEntity = new BulletEntity(SoyEntities.BULLET.get(), level);
            bulletEntity.setOwner(livingEntity);
            bulletEntity.setPos(livingEntity.getEyePosition());
            bulletEntity.shootFromRotation(livingEntity,  livingEntity.getXRot(), livingEntity.getYRot(), 0, power, inaccuracy + 1 + (float) (10 * Math.random() * Math.random()));
            level.addFreshEntity(bulletEntity);
        }
        return SoyItems.IRON_BAMBOO.get().getDefaultInstance();
    }
}
