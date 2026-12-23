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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.phantompig.soy.network.ScreenShakeMessage;
import net.phantompig.soy.network.SoyNetwork;
import net.phantompig.soy.odm.component.OdmComponentItem;
import net.phantompig.soy.particle.SoyParticles;
import net.phantompig.soy.sound.SoySounds;
import net.phantompig.soy.util.ShapeUtil;
import net.threetag.palladium.util.PlayerUtil;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ApgHandleItem extends ItemStackHoldingItem implements OdmHandleItem, GunItem {
    public ApgHandleItem(Properties properties) {
        super(itemStack -> itemStack.getItem() instanceof ApShellItem || itemStack.is(SoyItems.IRON_BAMBOO.get()), SoundEvents.ARMOR_EQUIP_IRON, properties);
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) {
        this.fire(level, stack, livingEntity, timeCharged);

        if (!(level instanceof ServerLevel)) return;

        PlayerUtil.playSoundToAll(level, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), 256, SoySounds.APG_SHOOT.get(), SoundSource.PLAYERS, 2, (float) (0.9 + 0.2 * Math.random()));
        PlayerUtil.playSoundToAll(level, livingEntity.getX(), livingEntity.getY(), livingEntity.getZ(), 16, SoySounds.CLICK.get(), SoundSource.PLAYERS, 1.5f, (float) (0.75 + 0.1 * Math.random()));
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
                0.05f,
                3 + (int) (2 * Math.random()) // [3, 4]
        );

        if (livingEntity instanceof Player player) {
            player.awardStat(Stats.ITEM_USED.get(this));
        }
    }

    @Override
    public void fire(Level level, ItemStack stack, LivingEntity entity, int timeCharged) {
        ItemStack ammoStack = this.getStack(stack);
        if (ammoStack.isEmpty() || ammoStack.is(SoyItems.IRON_BAMBOO.get())) return;

        if (ammoStack.getItem() instanceof AmmunitionItem ammo) {
            if (level.isClientSide()) {
                entity.setXRot(entity.getXRot() - 8);
                return;
            }

            ItemStack newAmmo = ammo.fire(entity, stack, ammoStack, ammo instanceof ApShellItem ? 14 : 1, 3);

            final Vec3 lookAngle = entity.getLookAngle();
            entity.addDeltaMovement(lookAngle.scale(-0.2));
            if (entity instanceof ServerPlayer sp) {
                sp.connection.send(new ClientboundSetEntityMotionPacket(sp));
            }

            level.getEntities(null, entity.getBoundingBox().inflate(32)).forEach(e -> {
                if (e instanceof ServerPlayer p) {
                    double strength = Math.max(Math.sqrt(entity.distanceTo(p)), 1) / p.getBoundingBox().getYsize();
                    SoyNetwork.NETWORK.sendToPlayer(p, new ScreenShakeMessage(100,(float) (2 + strength) / 80));
                }
            });

            if (!(entity instanceof Player player && player.getAbilities().instabuild)) {
                this.setStack(stack, newAmmo);
            }
        }
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack stack = player.getItemInHand(usedHand);
        if (this.isReloading(stack)) return InteractionResultHolder.pass(stack);
        boolean mainLoaded = false;
        boolean mainEmpty = true;
        if (player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ApgHandleItem handleM) {
            mainLoaded = handleM.getStack(player.getItemInHand(InteractionHand.MAIN_HAND)).getItem() instanceof ApShellItem;
            mainEmpty = handleM.getStack(player.getItemInHand(InteractionHand.MAIN_HAND)).isEmpty();
        }
        boolean offLoaded = false;
        boolean offEmpty = true;
        if (player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof ApgHandleItem handleO) {
            offLoaded = handleO.getStack(player.getItemInHand(InteractionHand.OFF_HAND)).getItem() instanceof ApShellItem;
            offEmpty = handleO.getStack(player.getItemInHand(InteractionHand.OFF_HAND)).isEmpty();
        }
        if (mainEmpty && offEmpty) {
            ItemStack containedStack = this.getStack(stack);
            if (containedStack.isEmpty()) {
                ItemStack odmStack = player.getItemBySlot(EquipmentSlot.LEGS);
                if (odmStack.getItem() instanceof OdmAttachableAddonArmorItem odm) {
                    if (
                            (!(odm.getRightSheath(odmStack).getItem() instanceof OdmComponentItem rightComponentItem) || !rightComponentItem.hasApShell(odm.getRightSheath(odmStack)))
                            && (!(odm.getLeftSheath(odmStack).getItem() instanceof OdmComponentItem leftComponentItem) || !leftComponentItem.hasApShell(odm.getLeftSheath(odmStack)))
                    ) {
                        return InteractionResultHolder.pass(stack);
                    }
                    boolean rightHand = (usedHand == InteractionHand.MAIN_HAND) == (player.getMainArm() == HumanoidArm.RIGHT);
                    if (rightHand && odm.hasShotRightHook(odmStack) || !rightHand && odm.hasShotLeftHook(odmStack)) {
                        return InteractionResultHolder.pass(stack);
                    }
                    this.startReloadTimer(stack, player);
                    PlayerUtil.playSoundToAll(level, player.getX(), player.getY(), player.getZ(), 48, SoySounds.APG_RELOAD.get(), SoundSource.PLAYERS, 1, 1);
                }
            }
            return super.use(level, player, usedHand);
        } else if (mainLoaded || offLoaded) {
            if (level.isClientSide()) return InteractionResultHolder.pass(stack);
            player.startUsingItem(mainLoaded ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
            PlayerUtil.playSoundToAll(level, player.getX(), player.getY(), player.getZ(), 16, SoySounds.CLICK.get(), SoundSource.PLAYERS, 0.1f, 0.85f);
            return InteractionResultHolder.consume(stack);
        } else {
            dropEmptyShell(level, player, ShapeUtil.DOWN, player.getMainArm() == HumanoidArm.RIGHT ? EquipmentSlot.OFFHAND : EquipmentSlot.MAINHAND);
            dropEmptyShell(level, player, ShapeUtil.UP, player.getMainArm() == HumanoidArm.RIGHT ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND);
            return InteractionResultHolder.consume(player.getItemInHand(usedHand));
        }
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        if (isSelected && entity instanceof LivingEntity livingEntity && this.isReloading(stack)) {
            if (livingEntity.getMainHandItem().equals(stack)) this.tickReload(stack, livingEntity, 4, 8, livingEntity.getMainArm() == HumanoidArm.RIGHT, true);
            else if (livingEntity.getOffhandItem().equals(stack)) this.tickReload(stack, livingEntity, 20, 24, livingEntity.getMainArm() == HumanoidArm.LEFT, false);
        }
    }

    private void tickReload(ItemStack stack, LivingEntity entity, int min, int max, boolean rightHand, boolean mainHand) {
        int time = entity.tickCount - this.getReloadTimeStart(stack);
        if (time > max) this.stopReloadTimer(stack);
        else if (time > min) {
            ItemStack odmStack = entity.getItemBySlot(EquipmentSlot.LEGS);
            if (!(odmStack.getItem() instanceof OdmAttachableAddonArmorItem odm)) return;
            if (rightHand ? odm.hasShotRightHook(odmStack) : odm.hasShotLeftHook(odmStack)) return;
            reload(stack, odmStack, odm, entity, rightHand);
            entity.swing(mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
            this.stopReloadTimer(stack);
        }
    }

    private void reload(ItemStack stack, ItemStack odmStack, OdmAttachableAddonArmorItem odm, LivingEntity entity, boolean rightHand) {
        ItemStack[] sheaths = new ItemStack[2]; // prioritize opposite-sided sheath
        sheaths[rightHand ? 0 : 1] = odm.getLeftSheath(odmStack);
        sheaths[rightHand ? 1 : 0] = odm.getRightSheath(odmStack);
        for (ItemStack sheath : sheaths) {
            if (sheath != null && sheath.getItem() instanceof OdmComponentItem component) {
                ItemStack shell = component.takeApShell(sheath);
                if (!shell.isEmpty()) {
                    this.setStack(stack, shell);
                    PlayerUtil.playSoundToAll(entity.level(), entity.getX(), entity.getY(), entity.getZ(), 32, SoundEvents.ARMOR_EQUIP_DIAMOND, SoundSource.PLAYERS, 0.6f, 1.45f + 0.1f * (float) Math.random());
                    break;
                }
            }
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

    public boolean isReloading(ItemStack stack) {
        return this.getReloadTimeStart(stack) >= 0;
    }

    // Reloading doesn't really use a timer, the stack just tracks when it began reloading
    public void startReloadTimer(ItemStack stack, Entity entity) {
        stack.getOrCreateTag().putInt("ReloadTimeStart", entity.tickCount);
    }

    public void stopReloadTimer(ItemStack stack) {
        stack.getOrCreateTag().putInt("ReloadTimeStart", -1);
    }

    public int getReloadTimeStart(ItemStack stack) {
        return stack.getOrCreateTag().getInt("ReloadTimeStart");
    }

    public static void dropEmptyShell(Level level, Player player, Vec3 normal, EquipmentSlot slot) {
        ItemStack stack = player.getItemBySlot(slot);
        if (stack.getItem() instanceof ApgHandleItem handle && handle.getStack(stack).is(SoyItems.IRON_BAMBOO.get())) {
            Vec3 offset = OdmHandleItem.getOffset(player, normal);
            ItemEntity entity = new ItemEntity(level, offset.x, offset.y, offset.z, handle.getStack(stack));
            entity.addDeltaMovement(player.getLookAngle().scale(0.5));
            level.addFreshEntity(entity);

            handle.setStack(stack, Items.AIR.getDefaultInstance());
            PlayerUtil.playSoundToAll(level, player.getX(), player.getY(), player.getZ(), 16, SoundEvents.ARMOR_EQUIP_DIAMOND, SoundSource.PLAYERS, 0.4f, 1.6f + 0.1f * (float) Math.random());
            PlayerUtil.playSoundToAll(level, player.getX(), player.getY(), player.getZ(), 16, SoySounds.CLICK.get(), SoundSource.PLAYERS, 1f, 0.8f + 0.1f * (float) Math.random());
            PlayerUtil.playSoundToAll(level, player.getX(), player.getY(), player.getZ(), 16, SoySounds.CLICK.get(), SoundSource.PLAYERS, 1f, 1.3f + 0.1f * (float) Math.random());
        }
    }
}
