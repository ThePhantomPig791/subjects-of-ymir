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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.phantompig.soy.particle.SoyParticles;
import net.phantompig.soy.sound.SoySounds;
import net.threetag.palladium.util.PlayerUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ApgHandleItem extends ItemStackHoldingItem implements OdmHandleItem, GunItem {
    public ApgHandleItem(Properties properties) {
        super(itemStack -> itemStack.getItem() instanceof AmmunitionItem, SoundEvents.ARMOR_EQUIP_IRON, properties);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        if (!(level instanceof ServerLevel)) return;

        this.fire(level, stack, livingEntity, timeCharged);
        PlayerUtil.playSoundToAll(level, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), 512, SoySounds.APG_SHOOT.get(), SoundSource.PLAYERS, 2, (float) (0.9 + 0.2 * Math.random()));

        PlayerUtil.spawnParticleForAll(level, 64, (ParticleOptions) SoyParticles.EMBER.get(), false, livingEntity.getX(), livingEntity.getEyeY(), livingEntity.getZ(), 1, 1, 1, 0.7f, 10);
        PlayerUtil.spawnParticleForAll(level,
                64,
                ParticleTypes.LARGE_SMOKE,
                false,
                livingEntity.getX(),
                livingEntity.getY() + livingEntity.getEyeHeight() * 0.8,
                livingEntity.getZ(),
                0,
                0,
                0,
                0.02f,
                3 + (int) (2 * Math.random()) // [3, 4]
        );

        if (!(livingEntity instanceof Player player && player.getAbilities().instabuild)) {
            this.setStack(stack, ItemStack.EMPTY);
        }
    }

    @Override
    public void fire(Level level, ItemStack stack, LivingEntity entity, int timeCharged) {
        ItemStack ammoStack = this.getStack(stack);
        if (ammoStack.isEmpty()) return;

        if (ammoStack.getItem() instanceof AmmunitionItem ammo) {
            ammo.fire(entity, stack, ammoStack, ammo instanceof ApShellItem ? 14 : 1, 3);
        }

        final Vec3 lookAngle = entity.getLookAngle();
        entity.addDeltaMovement(lookAngle.scale(-0.08));
        if (entity instanceof ServerPlayer sp) {
            sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
        }
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (this.getStack(stack).isEmpty()) {
            return super.use(level, player, usedHand);
        } else {
            player.startUsingItem(usedHand);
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
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }
}
