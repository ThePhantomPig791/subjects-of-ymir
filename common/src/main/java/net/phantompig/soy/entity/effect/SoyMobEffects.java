package net.phantompig.soy.entity.effect;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.phantompig.soy.SubjectsOfYmir;
import net.threetag.palladiumcore.registry.DeferredRegister;
import net.threetag.palladiumcore.registry.RegistrySupplier;

public class SoyMobEffects {
    public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(SubjectsOfYmir.MOD_ID, Registries.MOB_EFFECT);

    public static final RegistrySupplier<MobEffect> BLESSING_OF_YMIR = MOB_EFFECTS.register("blessing_of_ymir", () -> new BlessingOfYmirMobEffect(MobEffectCategory.BENEFICIAL, 0x97b2f2));

    public static void init() {
        MOB_EFFECTS.register();
    }
}
