package net.phantompig.soy.entity.effect;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.phantompig.soy.player.SoyPlayerExtension;
import net.phantompig.soy.titan.TitanInstance;

public class BlessingOfYmirMobEffect extends MobEffect {
    public static final int AMPLIFIER_FOR_TITAN = 3;

    protected BlessingOfYmirMobEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        super.applyEffectTick(entity, amplifier);

        if (!entity.level().isClientSide()) {
            if (!(entity instanceof SoyPlayerExtension ext)) return;
            if (ext.soy$getTitanInstance().titan == null) {
                if (amplifier >= AMPLIFIER_FOR_TITAN) {
                    TitanInstance.sequentialRandomizeFor(entity);
                    ext.soy$getTitanInstance().setCharge(520);
                    entity.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 50, 0, true, false, false));
                    entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 255, true, false, false));
                    entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 255, true, false, false));
                    entity.addDeltaMovement(new Vec3(0, 2, 0));
                    if (entity instanceof ServerPlayer pl) {
                        pl.connection.send(new ClientboundSetEntityMotionPacket(pl));
                    }
                }
            } else {
                ext.soy$getTitanInstance().limitingStaminaPercentage = Math.max(ext.soy$getTitanInstance().limitingStaminaPercentage - 0.005f, 0);
                ext.soy$getTitanInstance().setStamina(ext.soy$getTitanInstance().getStamina() + 3);
            }
        }
    }

    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        return true;
    }
}
