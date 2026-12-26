package net.phantompig.soy.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.phantompig.soy.block.SoyBlocks;
import net.phantompig.soy.block.YmirPathwayBlock;
import net.phantompig.soy.entity.effect.BlessingOfYmirMobEffect;
import net.phantompig.soy.entity.effect.SoyMobEffects;
import net.phantompig.soy.item.SoyItems;
import net.phantompig.soy.player.SoyPlayerExtension;

import java.util.concurrent.atomic.AtomicInteger;

public class YmirPathwayBlockEntity extends BlockEntity {
    private int decayTimer = 40, tickCount = 0;

    public YmirPathwayBlockEntity(BlockPos pos, BlockState blockState) {
        super(SoyBlocks.YMIR_PATHWAY_BLOCK_ENTITY.get(), pos, blockState);
    }

    public static <T extends BlockEntity> void particleTick(Level level, BlockPos pos, BlockState state, T be) {
        RandomSource random = level.getRandom();
        level.addParticle(new DustParticleOptions(YmirPathwayBlock.PARTICLE_COLOR, 0.5f), true,
                pos.getX() + 16 * random.nextGaussian() - 8,
                pos.getY() + 8 * random.nextGaussian() - 4,
                pos.getZ() + 16 * random.nextGaussian() - 8,
                0.0, 0.0, 0.0
        );
    }

    public static <T extends BlockEntity> void tick(Level level, BlockPos pos, BlockState state, T be) {
        if (!(be instanceof YmirPathwayBlockEntity ypbe)) return;
        if (!state.getValue(YmirPathwayBlock.WATERLOGGED)) {
            if (ypbe.decayTimer-- <= 0) {
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                level.addFreshEntity(new ItemEntity(level, pos.getCenter().x, pos.getCenter().y, pos.getCenter().z, SoyItems.ACTIVATED_SPINE.get().getDefaultInstance()));
            }
            return;
        }

        level.getEntities(null, AABB.ofSize(pos.getCenter(), 8, 4, 8)).forEach(entity -> {
            if (entity instanceof LivingEntity livingEntity
                    && level.getFluidState(BlockPos.containing(entity.getEyePosition())).is(Fluids.WATER)
                    && livingEntity instanceof ServerPlayer
            ) {
                livingEntity.setTicksFrozen(Math.min(livingEntity.getTicksFrozen() + 4, 3 * livingEntity.getTicksRequiredToFreeze() / 4));

                if (ypbe.tickCount++ % 20 != 0) return;

                AtomicInteger amplifier = new AtomicInteger();
                AtomicInteger duration = new AtomicInteger(40);
                livingEntity.getActiveEffects().forEach(effectInstance -> {
                    if (effectInstance.getEffect().equals(SoyMobEffects.BLESSING_OF_YMIR.get())) {
                        amplifier.set(Math.max(amplifier.get(), effectInstance.getAmplifier()));
                        duration.set(Math.max(duration.get(), effectInstance.getDuration()));
                    }
                });
                livingEntity.addEffect(new MobEffectInstance(SoyMobEffects.BLESSING_OF_YMIR.get(), Math.min(duration.addAndGet(40), 1200), amplifier.addAndGet(1), true, true, true));
                if (amplifier.get() >= BlessingOfYmirMobEffect.AMPLIFIER_FOR_TITAN && entity instanceof SoyPlayerExtension ext && ext.soy$getTitanInstance().titan == null) level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
            }
        });
    }
}
