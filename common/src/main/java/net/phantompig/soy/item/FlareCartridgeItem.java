package net.phantompig.soy.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.phantompig.soy.entity.FlareEntity;
import net.phantompig.soy.entity.SoyEntities;
import net.phantompig.soy.network.ScreenShakeMessage;
import net.phantompig.soy.network.SoyNetwork;
import net.phantompig.soy.particle.FlareParticleOptions;
import net.phantompig.soy.sound.SoySounds;
import net.threetag.palladium.util.PlayerUtil;
import org.joml.Vector3f;

public class FlareCartridgeItem extends Item implements DyeableLeatherItem, AmmunitionItem {
    public FlareCartridgeItem(Properties properties) {
        super(properties);
    }

    public boolean hasColor(ItemStack stack) {
        CompoundTag compoundTag = stack.getTagElement("display");
        return compoundTag != null && compoundTag.contains("color", 99);
    }

    public String getColorString(ItemStack stack) {
        return hasColor(stack) ? convertColorToString(stack.getTagElement("display").getInt("color")) : "Blank";
    }

    @Override
    public int getColor(ItemStack stack) {
        return hasColor(stack) ? stack.getTagElement("display").getInt("color") : 0xFFFFFF;
    }

    private static String convertColorToString(int color) {
        return "#" + Integer.toHexString(color).toUpperCase();
    }

    @Override
    public ItemStack fire(LivingEntity livingEntity, ItemStack gun, ItemStack ammunition, float power, float inaccuracy) {
        if (!this.hasColor(ammunition)) return ItemStack.EMPTY;
        final Vec3 lookAngle = livingEntity.getLookAngle();
        final float pitch = (float) (0.85 + 0.15 * Math.random());
        Level level = livingEntity.level();
        FlareEntity flareEntity = new FlareEntity(SoyEntities.FLARE.get(), level);
        flareEntity.setOwner(livingEntity);
        flareEntity.setPos(livingEntity.getEyePosition());
        flareEntity.shootFromRotation(livingEntity,  livingEntity.isCrouching() ? livingEntity.getXRot() : -90, livingEntity.getYRot(), 0, Math.max(power - (gun.getItem() instanceof FlareGunItem ? 0 : 10), 0.1f), inaccuracy);
        int color = this.getColor(ammunition);
        flareEntity.setColor(color);
        level.addFreshEntity(flareEntity);

        Vec3 out = livingEntity.position().add(lookAngle.scale(45));
        PlayerUtil.playSoundToAll(level, out.x, out.y, out.z, 512, SoySounds.FLARE_SCREECH.get(), SoundSource.PLAYERS, 2, pitch);
        out = out.add(lookAngle.scale(30));
        PlayerUtil.playSoundToAll(level, out.x, out.y, out.z, 512, SoySounds.FLARE_SCREECH.get(), SoundSource.PLAYERS, 2, pitch);

        PlayerUtil.spawnParticleForAll(level,
                64,
                new FlareParticleOptions(new Vector3f((color >> 16) & 0xFF, (color >> 8) & 0xFF, (color) & 0xFF).mul(255), 0.6f),
                false,
                livingEntity.getX(),
                livingEntity.getEyeY(),
                livingEntity.getZ(),
                0.1f,
                0.05f,
                0.1f,
                0.02f,
                2
        );

        level.getEntities(null, livingEntity.getBoundingBox().inflate(32)).forEach(e -> {
            if (e instanceof ServerPlayer p) {
                double strength = 10 / Math.max(Math.sqrt(livingEntity.distanceTo(p)), 1) / p.getBoundingBox().getYsize();
                SoyNetwork.NETWORK.sendToPlayer(p, new ScreenShakeMessage(300,(float) (2 + strength) / 60));
            }
        });

        return ItemStack.EMPTY;
    }
}
