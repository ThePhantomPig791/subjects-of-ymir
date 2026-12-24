package net.phantompig.soy.entity;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.phantompig.soy.SubjectsOfYmir;
import org.jetbrains.annotations.Nullable;

public class SoyDamageSources {
    public static final ResourceKey<DamageType> SELF_BITE = ResourceKey.create(Registries.DAMAGE_TYPE, SubjectsOfYmir.rsrc("self_bite"));
    public static final ResourceKey<DamageType> SELF_STAB = ResourceKey.create(Registries.DAMAGE_TYPE, SubjectsOfYmir.rsrc("self_stab"));
    public static final ResourceKey<DamageType> SLICE = ResourceKey.create(Registries.DAMAGE_TYPE, SubjectsOfYmir.rsrc("slice"));
    public static final ResourceKey<DamageType> TITAN_PUNCH = ResourceKey.create(Registries.DAMAGE_TYPE, SubjectsOfYmir.rsrc("titan_punch"));
    public static final ResourceKey<DamageType> EAT = ResourceKey.create(Registries.DAMAGE_TYPE, SubjectsOfYmir.rsrc("eat"));
    public static final ResourceKey<DamageType> BULLET = ResourceKey.create(Registries.DAMAGE_TYPE, SubjectsOfYmir.rsrc("bullet"));

    public static DamageSource selfBite(Level level, Entity direct, Entity causing, Vec3 damageSourcePosition) {
        return new DamageSource(
                level.registryAccess()
                        .lookupOrThrow(Registries.DAMAGE_TYPE)
                        .get(SELF_BITE).get(),
                direct,
                causing,
                damageSourcePosition
        );
    }

    public static DamageSource selfStab(Level level, Entity direct, Entity causing, Vec3 damageSourcePosition) {
        return new DamageSource(
                level.registryAccess()
                        .lookupOrThrow(Registries.DAMAGE_TYPE)
                        .get(SELF_STAB).get(),
                direct,
                causing,
                damageSourcePosition
        );
    }

    public static DamageSource slice(Level level, Entity direct, Entity causing) {
        return new DamageSource(
                level.registryAccess()
                        .lookupOrThrow(Registries.DAMAGE_TYPE)
                        .get(SLICE).get(),
                direct,
                causing
        );
    }

    public static DamageSource slice(Level level, Entity attacker) {
        return new DamageSource(
                level.registryAccess()
                        .lookupOrThrow(Registries.DAMAGE_TYPE)
                        .get(SLICE).get(),
                attacker
        );
    }

    public static DamageSource titanPunch(Level level, Entity attacker) {
        return new DamageSource(
                level.registryAccess()
                        .lookupOrThrow(Registries.DAMAGE_TYPE)
                        .get(TITAN_PUNCH).get(),
                attacker
        );
    }

    public static DamageSource eat(Level level, Entity attacker) {
        return new DamageSource(
                level.registryAccess()
                        .lookupOrThrow(Registries.DAMAGE_TYPE)
                        .get(EAT).get(),
                attacker
        );
    }

    public static DamageSource bullet(Level level, @Nullable Entity bullet, @Nullable Entity owner) {
        return new DamageSource(
                level.registryAccess()
                        .lookupOrThrow(Registries.DAMAGE_TYPE)
                        .get(BULLET).get(),
                bullet,
                owner
        );
    }

    public static void init() {
        SoyDamageTypeTags.init();
    }
}
