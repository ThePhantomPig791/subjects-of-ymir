package net.phantompig.soy.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.phantompig.soy.network.ScreenShakeMessage;
import net.phantompig.soy.network.SoyNetwork;
import net.phantompig.soy.particle.SoyParticles;
import net.phantompig.soy.sound.SoySounds;
import net.threetag.palladium.util.PlayerUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class FlareGunItem extends ItemStackHoldingItem implements GunItem {
    public FlareGunItem(Properties properties) {
        super(stack -> stack.getItem() instanceof FlareCartridgeItem, SoundEvents.ARMOR_EQUIP_IRON, properties);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        this.fire(level, stack, livingEntity, timeCharged);

        if (!(level instanceof ServerLevel)) return;

        PlayerUtil.playSoundToAll(level, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), 512, SoySounds.FLARE_SHOOT.get(), SoundSource.PLAYERS, 2, (float) (0.85 + 0.15 * Math.random()));
        PlayerUtil.spawnParticleForAll(level, 64, (ParticleOptions) SoyParticles.EMBER.get(), false, livingEntity.getX(), livingEntity.getEyeY(), livingEntity.getZ(), 1, 1, 1, 1.2f, 12);
        PlayerUtil.spawnParticleForAll(level,
                64,
                ParticleTypes.LARGE_SMOKE,
                false,
                livingEntity.getX(),
                livingEntity.getY() + livingEntity.getEyeHeight() * 0.8,
                livingEntity.getZ(),
                0.1f,
                0.05f,
                0.1f,
                0.06f,
                5
        );

        if (livingEntity instanceof Player player) {
            player.awardStat(Stats.ITEM_USED.get(this));
        }
    }

    @Override
    public void fire(Level level, ItemStack stack, LivingEntity entity, int timeCharged) {
        ItemStack ammoStack = this.getStack(stack);
        if (ammoStack.isEmpty()) return;

        if (ammoStack.getItem() instanceof AmmunitionItem ammo) {
            ItemStack newAmmo = ammo.fire(entity, stack, ammoStack, ammo instanceof FlareCartridgeItem ? 12 : 1.5f, 15 - Math.min(15, 0.25f * (this.getUseDuration(stack) - timeCharged)));

            if (!(entity instanceof Player player && player.getAbilities().instabuild)) {
                this.setStack(stack, newAmmo);
                stack.hurtAndBreak(1, entity, e -> e.broadcastBreakEvent(entity.getUsedItemHand()));
            }

            final Vec3 lookAngle = entity.getLookAngle();
            entity.addDeltaMovement(lookAngle.scale(-0.1));
            if (entity instanceof ServerPlayer sp) {
                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
            }
            level.getEntities(null, entity.getBoundingBox().inflate(32)).forEach(e -> {
                if (e instanceof ServerPlayer p) {
                    double strength = 4 / Math.max(Math.sqrt(entity.distanceTo(p)), 1) / p.getBoundingBox().getYsize();
                    SoyNetwork.NETWORK.sendToPlayer(p, new ScreenShakeMessage(200,(float) (2 + strength) / 60));
                }
            });
        }
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (this.getStack(stack).isEmpty()) {
            return super.use(level, player, usedHand);
        } else {
            player.startUsingItem(usedHand);
            PlayerUtil.playSoundToAll(level, player.getX(), player.getY(), player.getZ(), 16, SoySounds.CLICK.get(), SoundSource.PLAYERS, 0.1f, 0.9f);
            return InteractionResultHolder.consume(stack);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents, TooltipFlag isAdvanced) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        ItemStack ammo = this.getStack(stack);
        if (ammo.getItem() instanceof AmmunitionItem) {
            tooltipComponents.add(Component.translatable("tooltip.subjects_of_ymir.ammo", ammo.getDisplayName()).withStyle(ChatFormatting.GRAY));
        }
        if (ammo.getItem() instanceof FlareCartridgeItem flareCartridgeItem) {
            tooltipComponents.add(Component.translatable("tooltip.subjects_of_ymir.flare_cartridge_color", flareCartridgeItem.getColorString(ammo)).withStyle(ChatFormatting.GRAY));
        }
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }
}
