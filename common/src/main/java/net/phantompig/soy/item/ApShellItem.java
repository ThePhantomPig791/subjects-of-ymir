package net.phantompig.soy.item;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.phantompig.soy.entity.BulletEntity;
import net.phantompig.soy.entity.SoyEntities;
import net.phantompig.soy.particle.SoyParticles;
import net.phantompig.soy.sound.SoySounds;
import net.phantompig.soy.util.ShapeUtil;
import net.threetag.palladium.util.PlayerUtil;

public class ApShellItem extends Item implements AmmunitionItem {
    public ApShellItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack fire(LivingEntity entity, ItemStack gun, ItemStack ammunition, float power, float inaccuracy) {
        boolean mainHand = entity.getMainHandItem().equals(gun);
        boolean rightHand = mainHand == (entity.getMainArm() == HumanoidArm.RIGHT);
        Vec3 normal = rightHand ? ShapeUtil.UP : ShapeUtil.DOWN;
        Vec3 lookAngle = entity.getLookAngle();
        if (entity.isCrouching()) {
            Vec3 perp = lookAngle.multiply(1, 0, 1).cross(normal);
            lookAngle = lookAngle.lerp(perp, 0.3);
            lookAngle.normalize();
        }

        Level level = entity.level();
        for (int i = 0; i < 18; i++) {
            BulletEntity bulletEntity = new BulletEntity(SoyEntities.BULLET.get(), level);
            bulletEntity.setOwner(entity);
            bulletEntity.setPos(entity.getEyePosition());
            double hypotenuse = Math.hypot(lookAngle.x, lookAngle.z);
            bulletEntity.shootFromRotation(entity, (float) -Math.toDegrees(Math.atan(lookAngle.y / hypotenuse)), (float) Math.toDegrees(Math.atan2(-lookAngle.x, lookAngle.z)), 0, power, inaccuracy + 1 + (float) (10 * Math.random() * Math.random()));
            level.addFreshEntity(bulletEntity);
        }

        entity.addDeltaMovement(lookAngle.scale(-0.2));
        if (entity instanceof ServerPlayer sp) {
            sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
        }
        if (level.isClientSide()) {
            entity.setXRot(entity.getXRot() - 8);
            if (entity.isCrouching()) entity.setYRot(entity.getYRot() + 6 * (float) lookAngle.x);
        }

        return SoyItems.IRON_BAMBOO.get().getDefaultInstance();
    }

    @Override
    public void onDestroyed(ItemEntity entity) {
        super.onDestroyed(entity);
        for (int i = 0; i < 30; i++) {
            BulletEntity bulletEntity = new BulletEntity(SoyEntities.BULLET.get(), entity.level());
            bulletEntity.setPos(entity.position().add(Math.random() - 0.5, 0.5, Math.random() - 0.5));
            bulletEntity.shootFromRotation(entity,  -20 * (float) Math.random(), 360 * (float) Math.random(), 0, 14, 0);
            entity.level().addFreshEntity(bulletEntity);
        }

        PlayerUtil.spawnParticleForAll(entity.level(), 64, (ParticleOptions) SoyParticles.EMBER.get(), false, entity.getX(), entity.getEyeY(), entity.getZ(), 1, 1, 1, 0.7f, 30);
        PlayerUtil.spawnParticleForAll(entity.level(),
                64,
                ParticleTypes.LARGE_SMOKE,
                false,
                entity.getX(),
                entity.getY() + 0.5,
                entity.getZ(),
                0,
                0,
                0,
                0.3f,
                35
        );
        PlayerUtil.playSoundToAll(entity.level(), entity.getX(), entity.getY(), entity.getZ(), 256, SoySounds.APG_SHOOT.get(), SoundSource.PLAYERS, 2, 1.5f);
    }
}
