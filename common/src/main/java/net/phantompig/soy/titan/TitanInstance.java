package net.phantompig.soy.titan;

import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Tuple;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.phantompig.soy.entity.effect.SoyMobEffects;
import net.phantompig.soy.item.SoyItemTags;
import net.phantompig.soy.item.SoyItems;
import net.phantompig.soy.item.SpineItem;
import net.phantompig.soy.player.SoyPlayerExtension;
import net.phantompig.soy.power.ability.BlockAbility;
import net.phantompig.soy.power.ability.SoyAbilities;
import net.phantompig.soy.property.SoyProperties;
import net.phantompig.soy.titan.armor.ArmorSystemHolder;
import net.phantompig.soy.util.ShapeUtil;
import net.threetag.palladium.compat.curiostinkets.CuriosTrinketsUtil;
import net.threetag.palladium.power.PowerManager;
import net.threetag.palladium.power.ability.AbilityUtil;
import net.threetag.palladiumcore.util.Platform;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import virtuoel.pehkui.api.ScaleTypes;

import java.awt.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class TitanInstance {
    public static final int START_CORPSE_DECAY = -3600;
    public static final int MAX_CORPSE_DECAY = 1800;

    @Nullable
    public Titan titan;
    public ArrayList<Titan> stacks = new ArrayList<>();

    public String variant;

    public final LivingEntity entity;

    @Nullable
    public TitanMemoryManager memoryManager = null;

    public boolean forceUnshift = false;

    public boolean isCorpse = false;

    public int canShiftTicks = 0;

    @Nullable
    public ListTag playerInventory;

    @Nullable
    public CompoundTag curiosTrinketsInventory;

    public int regainStaminaCooldown = 0, failsafeCooldown = 0;

    public float limitingStaminaPercentage = 0;

    public int deaths = 0;

    public int ticksShifted = 0;

    public HashMap<String, Float> strengthIncreases;


    public TitanInstance(LivingEntity entity) {
        this(entity, null);
    }

    public TitanInstance(LivingEntity entity, @Nullable Titan titan) {
        this(entity, titan, titan != null ? titan.variants.get(0) : "default");
    }

    public TitanInstance(LivingEntity entity, @Nullable Titan titan, String variant) {
        this.entity = entity;
        this.titan = titan;
        this.variant = variant;

        this.updateProperties();

        this.strengthIncreases = new HashMap<>();
    }

    public TitanInstance(LivingEntity entity, @Nullable Titan titan, String variant, List<Titan> stacks) {
        this(entity, titan, variant);
        this.stacks.addAll(stacks);
    }

    public void tick() {
        if (this.canShiftTicks > 0) {
            if (this.canShiftTicks > 1 || entity.getHealth() / entity.getMaxHealth() >= 1) this.canShiftTicks--;
            else if (entity.tickCount % 40 == 0) this.canShiftTicks--;
        }
        staminaTick();
        marksTick();
    }


    public int getProgress() {
        return SoyProperties.PROGRESS.get(this.entity);
    }
    public void setProgress(int progress) {
        if (this.titan == null) return;
        SoyProperties.PROGRESS.set(this.entity, progress);
    }

    public int getCharge() {
        return SoyProperties.CHARGE.get(this.entity);
    }
    public void setCharge(int charge) {
        if (this.titan == null) return;
        SoyProperties.CHARGE.set(this.entity, charge);
    }

    public int getDecay() {
        return SoyProperties.DECAY.get(this.entity);
    }
    public void setDecay(int decay) {
        SoyProperties.DECAY.set(this.entity, decay);
    }

    public Color getEyeColor() {
        return SoyProperties.EYE_COLOR.get(this.entity);
    }
    public void setEyeColor(Color color) {
        SoyProperties.EYE_COLOR.set(entity, color);
    }
    public void randomizeEyeColor() {
        float red = ((float) Math.random() + 1) / 2;
        float green = ((float) Math.random() + 1) / 2;
        float blue = ((float) Math.random() + 1) / 2;
        this.setEyeColor(mixColorWithBase(new Color(red, green, blue)));
    }
    public void setEyeColorToBase() {
        if (this.titan == null || this.titan.baseEyeColor == null) {
            setEyeColor(Color.WHITE);
        } else setEyeColor(this.titan.baseEyeColor);
    }
    public Color mixColorWithBase(Color color) {
        if (this.titan == null || this.titan.baseEyeColor == null) return color;
        float[] c1 = color.getRGBColorComponents(null);
        float[] c2 = this.titan.baseEyeColor.getRGBColorComponents(null);
        float red = (float) Math.sqrt((Math.pow(c1[0], 2) + Math.pow(c2[0], 2)) / 2);
        float green = (float) Math.sqrt((Math.pow(c1[1], 2) + Math.pow(c2[1], 2)) / 2);
        float blue = (float) Math.sqrt((Math.pow(c1[2], 2) + Math.pow(c2[2], 2)) / 2);
        return new Color(red, green, blue);
    }

    public int getStamina() {
        return SoyProperties.STAMINA.get(this.entity);
    }
    public void setStamina(int stamina) {
        int m = (int) (getMaxStamina() * (1 - this.limitingStaminaPercentage));
        if (stamina > m) stamina = m;
        if (stamina < 0) stamina = 0;
        SoyProperties.STAMINA.set(this.entity, stamina);
    }
    public int getMaxStamina() {
        return SoyProperties.MAX_STAMINA.get(this.entity);
    }
    public void setMaxStamina(int max) {
        SoyProperties.MAX_STAMINA.set(this.entity, max);
    }
    public void exhaust(int stamina) {
        if (stamina == 0 || this.entity.hasEffect(SoyMobEffects.BLESSING_OF_YMIR.get())) return;
        setStamina(getStamina() - stamina);
        regainStaminaCooldown = (int) (200 * stamina / (stamina + 20f));
    }
    public void exhaustSafe(int stamina) {
        if (stamina == 0 || this.entity.hasEffect(SoyMobEffects.BLESSING_OF_YMIR.get())) return;
        if (stamina >= getStamina()) exhaust(getStamina() - 1);
        else exhaust(stamina);
    }
    public void regainStamina(int stamina) {
        setStamina(getStamina() + stamina);
    }
    public void staminaTick() {
        if (this.titan == null) return;
        if (regainStaminaCooldown > 0) regainStaminaCooldown--;
        else {
            if (entity.getHealth() >= 0.9f * entity.getMaxHealth()) {
                int stam = getStamina(), max = getMaxStamina();
                boolean shifted = this.getProgress() > 0;
                int limit = (int) ((1 - this.limitingStaminaPercentage) * max);
                if (shifted) {
                    if (stam < limit) {
                        if (stam < 0.4f * max) SoyProperties.PATH_POINTS.set(entity, SoyProperties.PATH_POINTS.get(entity) + 1);
                        if (Math.random() < this.titan.regainStaminaChance) regainStamina(1);
                        double incMaxChance = -1f * max / (max + 20) + 1;
                        if (Math.random() < incMaxChance) {
                            setMaxStamina(max + 1);
                        }
                        if (Math.random() > entity.getHealth() / entity.getMaxHealth()) exhaust(1);
                    } else if (stam > limit) {
                        setStamina(limit);
                    }
                }
                if (!shifted) {
                    if (stam < limit) {
                        if (Math.random() < (this.titan.regainStaminaChance / 4 + max / 4000f)) regainStamina(1);
                        double incMaxChance = -1f * max / (max + 2) + 1;
                        if (Math.random() < incMaxChance) {
                            setMaxStamina(max + 1);
                        }
                    } else if (stam > limit) {
                        setStamina(limit);
                    }
                    if (stam >= max && this.failsafeCooldown > 0) {
                        this.failsafeCooldown--;
                    }
                }
            }
        }

        if (entity.tickCount % 10 == 0 && this.limitingStaminaPercentage > 0) {
            this.limitingStaminaPercentage = Math.max(0, this.limitingStaminaPercentage - 0.0004f);
        }

        if (entity.isSleeping()) {
            this.failsafeCooldown = Math.max(0, this.failsafeCooldown - 5);
            regainStamina(1);
            regainStaminaCooldown = 0;
            if (this.limitingStaminaPercentage > 0) this.limitingStaminaPercentage = Math.max(0, this.limitingStaminaPercentage - 0.001f);
        }

        if (getStamina() <= 0 && this.getProgress() > 0 && !this.entity.hasEffect(SoyMobEffects.BLESSING_OF_YMIR.get())) {
            this.titan.unshiftWithAdverseEffects(entity);
        }

        if (!Platform.isProduction() && entity instanceof ServerPlayer player) {
            player.displayClientMessage(Component.literal("Stamina: " + getStamina() + " / " + getMaxStamina() + " (Limit: " + ((int) ((1 - this.limitingStaminaPercentage) * 1000)) / 10 + "%), Deaths: " + this.deaths), true);
        }
    }

    public int getMarksTimer() {
        return SoyProperties.MARKS_TIMER.get(this.entity);
    }
    public void setMarksTimer(int value) {
        SoyProperties.MARKS_TIMER.set(this.entity, value);
    }
    public void marksTick() {
        int marks = getMarksTimer();
        if (this.getProgress() > 0) {
            setMarksTimer(marks + (int) (0.002 * (6000 - marks)));
        } else {
            if (marks > 0) setMarksTimer(marks - (getStamina() == getMaxStamina() ? 3 : 1));
            else if (marks < 0) setMarksTimer(0);
        }
    }

    @NotNull
    public TitanMemoryManager getMemoryManager() {
        if (this.memoryManager == null) return this.memoryManager = new TitanMemoryManager();
        return this.memoryManager;
    }

    public float getDamageThreshold() {
        return Math.max((this.entity.getHealth() / this.entity.getMaxHealth()) * (-0.01f * getMaxStamina() + 15), 1);
    }

    public boolean canShiftFromDamage() {
        return this.canShiftTicks > 0;
    }
    public boolean canShiftFromStamina() {
        return getStamina() > 400;
    }
    public boolean wearingRing() {
        if (this.entity.getMainHandItem().is(SoyItemTags.RINGS) || this.entity.getOffhandItem().is(SoyItemTags.RINGS)) return true;
        List<ItemStack> rings = CuriosTrinketsUtil.getInstance().getItemsInSlot(entity, "ring");
        rings.addAll(CuriosTrinketsUtil.getInstance().getItemsInSlot(entity, "hand/ring"));
        rings.addAll(CuriosTrinketsUtil.getInstance().getItemsInSlot(entity, "offhand/ring"));
        for (ItemStack stack : rings) {
            if (stack.is(SoyItemTags.RINGS)) return true;
        }
        return false;
    }

    public NapeProtection getNapeProtectionType() {
        if (this.entity instanceof ArmorSystemHolder arh && arh.soy$getArmorSystem().getNape() > 0) {
            return NapeProtection.ARMORED;
        }
        if (AbilityUtil.getInstances(this.entity, SoyAbilities.NAPE_COVER.get()).stream().map(abil -> abil.getProperty(BlockAbility.TIMER)).max(Integer::compareTo).orElse(0) >= 7) {
            return NapeProtection.COVERED;
        }
        return NapeProtection.NONE;
    }

    public enum NapeProtection {
        NONE,
        COVERED,
        ARMORED
    }

    public boolean hitsNape(DamageSource damageSource) {
        Vec3 sourcePos = damageSource.getSourcePosition();
        if (sourcePos != null) {
            Vec3 napePos = entity.position().add(0, entity.getBbHeight() * 0.7, 0);
            Vec3 vecToSource = sourcePos.subtract(napePos).normalize();
            if (vecToSource.multiply(1, 12, 1).lengthSqr() < 28) {
                vecToSource = vecToSource.normalize();
                Vec3 bodyFacing = ShapeUtil.calculateViewVector(0, entity.getYRot());
                if (!Platform.isProduction()) {
                    ShapeUtil.highlightVector(entity.level(), napePos, bodyFacing.scale(10));
                    ShapeUtil.highlightVector(entity.level(), napePos, vecToSource.scale(10));
                }
                return bodyFacing.dot(vecToSource) < -0.2;
            }
        }
        return false;
    }


    public void startScaleChange() {
        if (this.titan == null) return;
        setScaleTime(this.titan.maxProgress / 20);
        scale(this.titan.scale);
    }

    public void setScaleImmediate() {
        if (this.titan == null) return;
        setScaleTime(0);
        scale(this.titan.scale);
    }

    public void resetScale() {
        if (this.titan == null) return;
        setScaleTime(0);

        ScaleTypes.WIDTH.getScaleData(entity).setTargetScale(1);
        ScaleTypes.HEIGHT.getScaleData(entity).setTargetScale(1);
        ScaleTypes.THIRD_PERSON.getScaleData(entity).setTargetScale(1);
        ScaleTypes.REACH.getScaleData(entity).setTargetScale(1);
        ScaleTypes.HELD_ITEM.getScaleData(entity).setTargetScale(1);

        ScaleTypes.MOTION.getScaleData(entity).setTargetScale(1);
        ScaleTypes.JUMP_HEIGHT.getScaleData(entity).setTargetScale(1);
    }

    private void scale(float value) {
        if (this.titan == null) return;

        ScaleTypes.WIDTH.getScaleData(entity).setTargetScale(value);
        ScaleTypes.HEIGHT.getScaleData(entity).setTargetScale(value);
        ScaleTypes.THIRD_PERSON.getScaleData(entity).setTargetScale((float) (1 - 0.25 * Math.log(value)));
        ScaleTypes.REACH.getScaleData(entity).setTargetScale((float) Math.sqrt(Math.pow(value, 1.5)));
        ScaleTypes.HELD_ITEM.getScaleData(entity).setTargetScale(1 / value);

        ScaleTypes.MOTION.getScaleData(entity).setTargetScale(this.titan.stats.speed);
        ScaleTypes.JUMP_HEIGHT.getScaleData(entity).setTargetScale(this.titan.stats.jump);
    }
    private void setScaleTime(int value) {
        ScaleTypes.WIDTH.getScaleData(entity).setScaleTickDelay(value);
        ScaleTypes.HEIGHT.getScaleData(entity).setScaleTickDelay(value);
        ScaleTypes.THIRD_PERSON.getScaleData(entity).setScaleTickDelay(value);
        ScaleTypes.REACH.getScaleData(entity).setScaleTickDelay(value);
        ScaleTypes.HELD_ITEM.getScaleData(entity).setScaleTickDelay(value);
    }


    public boolean is(ResourceLocation id) {
        return this.titan != null && this.titan.id.equals(id);
    }

    public void updateProperties() {
        if (this.titan == null) return;
        SoyProperties.TITAN.set(this.entity, this.titan.id);
        SoyProperties.VARIANT.set(this.entity, this.variant);
        SoyProperties.ATTACK_TIME.set(this.entity, this.titan.stats.attackSpeed);
    }

    public static Tuple<Titan, String> randomizeFor(LivingEntity entity) {
        Tuple<Titan, String> randomTitanAndVariant = TitanRegistry.getRandomTitan();
        setFor(entity, randomTitanAndVariant);
        return randomTitanAndVariant;
    }

    public static Tuple<Titan, String> sequentialRandomizeFor(LivingEntity entity) {
        Tuple<Titan, String> randomTitanAndVariant = TitanRegistry.getSequentialRandomTitan(entity.getServer());
        setFor(entity, randomTitanAndVariant);
        return randomTitanAndVariant;
    }

    public static void setFor(LivingEntity entity, Tuple<Titan, String> titan) {
        if (!(entity instanceof SoyPlayerExtension playerExt)) return;
        TitanInstance newTitan = new TitanInstance(entity, titan.getA(), titan.getB());
        playerExt.soy$setTitanInstance(newTitan);
        playerExt.soy$getTitanInstance().randomizeEyeColor();
        playerExt.soy$getTitanInstance().setProgress(0);
        playerExt.soy$getTitanInstance().setCharge(0);
        playerExt.soy$getTitanInstance().setDecay(TitanInstance.START_CORPSE_DECAY);
        playerExt.soy$getTitanInstance().setMarksTimer(0);
        SoyProperties.STAMINA.set(entity, titan.getA().defaultMaxStamina);
        SoyProperties.MAX_STAMINA.set(entity, titan.getA().defaultMaxStamina);
    }

    // removes stamina and all properties
    public static void clearTitanFor(LivingEntity entity) {
        if (!(entity instanceof SoyPlayerExtension playerExt)) return;
        playerExt.soy$setTitanInstance(new TitanInstance(entity));
        playerExt.soy$getTitanInstance().setStamina(0);
        playerExt.soy$getTitanInstance().setMaxStamina(0);
        playerExt.soy$getTitanInstance().setMarksTimer(0);
        playerExt.soy$getTitanInstance().ticksShifted = 0;
        SoyProperties.PATH_POINTS.set(entity, 0);
    }

    // WILL inherit memories! aka you can't go backwards to the exact same titan instance from the item since the MemoryManager will be different
    public static ItemStack toSpineIem(TitanInstance inst) {
        ItemStack stack = SoyItems.SPINE.get().getDefaultInstance();
        CompoundTag tag = inst.toTag();
        tag.remove("PlayerInventory");
        tag.remove("Deaths");
        tag.remove("IsCorpse");
        Color eye = inst.getEyeColor();
        IntArrayTag rgb = new IntArrayTag(new int[]{eye.getRed(), eye.getGreen(), eye.getBlue()});
        tag.put("EyeColor", rgb);
        var pi = new CompoundTag();
        pi.putString("Name", inst.entity.getDisplayName().getString());
        pi.putUUID("UUID", inst.entity.getUUID());
        tag.put("PreviousInheritor", pi);
        if (inst.memoryManager != null) tag.put("MemoryManager", inst.memoryManager.inherited().toTag());
        stack.getOrCreateTag().put("TitanInstance", tag);
        return stack;
    }

    public static void setFromSpineItem(LivingEntity forEntity, ItemStack stack) {
        if (!(forEntity instanceof SoyPlayerExtension ext)) return;
        var tag = SpineItem.getTitanInstanceTag(stack);
        if (tag.isEmpty()) return;
        var inst = fromTag(forEntity, tag);
        ext.soy$setTitanInstance(inst);
        int[] rgb = tag.getIntArray("EyeColor");
        inst.setEyeColor(new Color(rgb[0], rgb[1], rgb[2]));
        inst.setMaxStamina(inst.titan.defaultMaxStamina);
        inst.setStamina(inst.titan.defaultMaxStamina);
        inst.memoryManager = tag.contains("MemoryManager") ? TitanMemoryManager.fromTag(tag.getCompound("MemoryManager")) : null;
    }

    public static void copyPropertiesToEntity(LivingEntity from, LivingEntity to) {
        SoyProperties.TITAN.set(to, SoyProperties.TITAN.get(from));
        SoyProperties.VARIANT.set(to, SoyProperties.VARIANT.get(from));
        SoyProperties.PROGRESS.set(to, SoyProperties.PROGRESS.get(from));
        SoyProperties.CHARGE.set(to, SoyProperties.CHARGE.get(from));
        SoyProperties.EYE_COLOR.set(to, SoyProperties.EYE_COLOR.get(from));
        SoyProperties.ATTACK_TIME.set(to, SoyProperties.ATTACK_TIME.get(from));
        PowerManager.getPowerHandler(to).get().fromNBT(PowerManager.getPowerHandler(from).get().toNBT());
    }

    public static void copyTo(TitanInstance from, TitanInstance to) {
        copyPropertiesToEntity(from.entity, to.entity);
        to.titan = from.titan;
        to.variant = from.variant;
        to.stacks = new ArrayList<>(from.stacks);
        to.playerInventory = from.playerInventory;
        to.curiosTrinketsInventory = from.curiosTrinketsInventory;
        to.deaths = from.deaths;
        to.memoryManager = from.memoryManager;
        to.strengthIncreases = from.strengthIncreases;
        to.ticksShifted = from.ticksShifted;
    }

    public static TitanInstance fromTag(LivingEntity entity, CompoundTag tag) {
        if (tag.isEmpty()) return new TitanInstance(entity);
        ResourceLocation id = new ResourceLocation(tag.getString("Titan"));

        TitanInstance inst = new TitanInstance(
                entity,
                TitanRegistry.getTitan(id),
                tag.getString("Variant"),
                tag.getList("Stacks", 5).stream().map(t -> TitanRegistry.getTitan(new ResourceLocation(t.getAsString()))).toList()
        );
        inst.isCorpse = tag.contains("IsCorpse") && tag.getBoolean("IsCorpse");
        if (entity instanceof Player) {
            inst.playerInventory = tag.contains("PlayerInventory", Tag.TAG_LIST) ? tag.getList("PlayerInventory", Tag.TAG_COMPOUND) : null;
            inst.curiosTrinketsInventory = tag.contains("CuriosTrinketsInventory", Tag.TAG_LIST) ? tag.getCompound("CuriosTrinketsInventory") : null;
        }
        inst.deaths = tag.contains("Deaths") ? tag.getInt("Deaths") : 0;
        inst.memoryManager = tag.contains("MemoryManager") ? TitanMemoryManager.fromTag(tag.getCompound("MemoryManager")) : null;
        if (tag.contains("StrengthIncreases")) {
            CompoundTag si = tag.getCompound("StrengthIncreases");
            si.getAllKeys().forEach(key -> inst.strengthIncreases.put(key, si.getFloat(key)));
        }
        inst.updateProperties();
        inst.ticksShifted = tag.getInt("TicksShifted");
        inst.failsafeCooldown = tag.getInt("FailsafeCooldown");
        inst.limitingStaminaPercentage = tag.getFloat("LimitingStaminaPercentage");
        return inst;
    }

    public CompoundTag toTag() {
        CompoundTag tag = new CompoundTag();
        if (this.titan == null) return tag;
        tag.putString("Titan", this.titan.id.toString());
        tag.putString("Variant", this.variant);
        ListTag stacks = new ListTag();
        stacks.addAll(this.stacks.stream().map(ti -> StringTag.valueOf(ti.id.toString())).toList());
        tag.put("Stacks", stacks);
        tag.putBoolean("IsCorpse", this.isCorpse);
        if (this.playerInventory != null) tag.put("PlayerInventory", this.playerInventory);
        if (this.curiosTrinketsInventory != null) tag.put("CuriosTrinketsInventory", this.curiosTrinketsInventory);
        tag.putInt("Deaths", this.deaths);
        if (this.memoryManager != null) tag.put("MemoryManager", this.memoryManager.toTag());
        if (!this.strengthIncreases.isEmpty()) {
            CompoundTag siTag = new CompoundTag();
            this.strengthIncreases.forEach((key, value) -> siTag.put(key, FloatTag.valueOf(value)));
            tag.put("StrengthIncreases", siTag);
        }
        tag.putInt("TicksShifted", this.ticksShifted);
        tag.putInt("FailsafeCooldown", this.failsafeCooldown);
        tag.putFloat("LimitingStaminaPercentage", this.limitingStaminaPercentage);
        return tag;
    }

    @Override
    public String toString() {
        return "TitanInstance{" +
                "titan=" + titan +
                ", stacks=" + stacks +
                ", variant='" + variant + '\'' +
                ", entity=" + entity +
                ", isCorpse=" + isCorpse +
                '}';
    }
}
