package net.phantompig.soy.entity;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractHurtingProjectile;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.phantompig.soy.block.SoyBlockTags;
import net.phantompig.soy.block.SoyBlocks;
import net.phantompig.soy.item.SoyItems;
import net.phantompig.soy.particle.SoyParticles;
import net.phantompig.soy.property.SoyProperties;
import net.phantompig.soy.sound.SoySounds;
import net.threetag.palladium.util.PlayerUtil;
import org.joml.Vector3f;

public class BulletEntity extends AbstractHurtingProjectile implements ItemSupplier {
    public BulletEntity(EntityType<? extends BulletEntity> entityType, Level level) {
        super(entityType, level);
        if (this.level().isClientSide() && this.tickCount <= 1) {
            this.level().playLocalSound(this.getX() + (2 * Math.random() - 1), this.getY() + (2 * Math.random() - 1), this.getZ() + (2 * Math.random() - 1), SoySounds.BULLET.get(), SoundSource.NEUTRAL, 50, (float) (0.95 + 0.1 * Math.random()), false);
        }
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        this.discard();
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);
        if (result.getEntity() instanceof LivingEntity target) {
            boolean isTitan = false;
            if (SoyProperties.PROGRESS.isRegistered(target)) {
                if (SoyProperties.PROGRESS.get(target) > 4) isTitan = true;
            }

            LivingEntity owner = this.getOwner() instanceof LivingEntity o ? o : null;
            if (!isTitan) {
                if (!this.level().isClientSide()) {
                    target.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 15, 0, true, false));
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 0, true, false));
                }
                target.addDeltaMovement(this.getDeltaMovement().scale(0.02));
                if (target instanceof ServerPlayer sp) {
                    sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
                }
                target.hurt(SoyDamageSources.bullet(this.level(), this, owner), 1);
                PlayerUtil.spawnParticleForAll(
                        target.level(),
                        32,
                        new DustParticleOptions(new Vector3f(0.6f, 0.1f, 0.1f), 0.7f),
                        false,
                        target.getX(),
                        target.getY() + target.getBbHeight() / 2,
                        target.getZ(),
                        0.3f,
                        0.8f,
                        0.3f,
                        0,
                        14
                );
                if (this.position().y > target.position().y + target.getEyeHeight() * 0.8) {
                    target.hurt(SoyDamageSources.bullet(this.level(), this, owner), 2);
                    PlayerUtil.spawnParticleForAll(
                            target.level(),
                            32,
                            ParticleTypes.CRIT,
                            false,
                            target.getX(),
                            target.getEyeY(),
                            target.getZ(),
                            0.3f,
                            0.3f,
                            0.3f,
                            0,
                            4
                    );
                }
                target.invulnerableTime = 0;
            } else {
                PlayerUtil.spawnParticleForAll(
                        target.level(),
                        64,
                        (ParticleOptions) SoyParticles.LARGE_STEAM.get(),
                        false,
                        this.getX(),
                        this.getEyeY(),
                        this.getZ(),
                        0,
                        0,
                        0,
                        0.06f,
                        2
                );
            }
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!this.level().isClientSide()) {
            if (this.level().getBlockState(result.getBlockPos()).is(SoyBlockTags.DESTROYED_BY_BULLETS)) {
                this.level().destroyBlock(result.getBlockPos(), true);
            } else if (this.level().getBlockState(result.getBlockPos()).is(SoyBlocks.HARDENING_BLOCK.get())) {
                var center = result.getBlockPos().getCenter();
                PlayerUtil.playSoundToAll(this.level(), center.x, center.y, center.z, 64, SoySounds.HARDENED_COLLISION.get(), SoundSource.BLOCKS, 1, 1.1f);
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isNoGravity()) {
            this.addDeltaMovement(new Vec3(0, -this.getGravity(), 0));
        }
        if (this.level() instanceof ServerLevel level) {
            var chunkPos = new ChunkPos(this.blockPosition());
            level.getChunkSource().addRegionTicket(TicketType.UNKNOWN, chunkPos, 2, chunkPos);
            if (level.getBlockState(this.blockPosition()).is(SoyBlockTags.DESTROYED_BY_BULLETS)) {
                level.destroyBlock(this.blockPosition(), true); // the bullet usually moves so fast that this doesn't get a chance to run but whatever
            }
        }
        if (this.tickCount > 40) this.discard();
    }

    public float getGravity() {
        return 0.01f;
    }

    @Override
    protected boolean shouldBurn() {
        return false;
    }

    @Override
    protected float getInertia() {
        return 0.99f;
    }

    @Override
    public ItemStack getItem() {
        return SoyItems.BULLET.get().getDefaultInstance();
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        if (target instanceof BulletEntity && this.tickCount < 4) return false;
        return super.canHitEntity(target);
    }
}
