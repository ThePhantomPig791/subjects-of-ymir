package net.phantompig.soy.client;

import dev.kosmx.playerAnim.api.layered.IAnimation;
import dev.kosmx.playerAnim.api.layered.ModifierLayer;
import dev.kosmx.playerAnim.minecraftApi.PlayerAnimationAccess;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.phantompig.soy.SubjectsOfYmir;
import net.phantompig.soy.client.animation.*;
import net.phantompig.soy.client.animation.modifier.TitanAttackSpeedModifier;
import net.phantompig.soy.client.entity.*;
import net.phantompig.soy.client.model.TitanCorpseModelLayer;
import net.phantompig.soy.client.renderer.PlayerInNapeRenderLayer;
import net.phantompig.soy.client.renderer.LightningSphereRenderLayer;
import net.phantompig.soy.client.screen.CompressionScreen;
import net.phantompig.soy.client.screen.overlay.SoyOverlays;
import net.phantompig.soy.client.texture.variable.*;
import net.phantompig.soy.entity.SoyEntities;
import net.phantompig.soy.item.*;
import net.phantompig.soy.menu.SoyMenus;
import net.phantompig.soy.odm.component.OdmComponentItem;
import net.phantompig.soy.odm.component.OdmComponents;
import net.phantompig.soy.particle.*;
import net.threetag.palladium.client.renderer.renderlayer.PackRenderLayerManager;
import net.threetag.palladium.event.PalladiumClientEvents;
import net.threetag.palladium.util.SplashTextUtil;
import net.threetag.palladiumcore.registry.client.ColorHandlerRegistry;
import net.threetag.palladiumcore.registry.client.EntityRendererRegistry;
import net.threetag.palladiumcore.registry.client.OverlayRegistry;
import net.threetag.palladiumcore.registry.client.ParticleProviderRegistry;

public class SubjectsOfYmirClient {
    public static void init() {
        PackRenderLayerManager.registerParser(SubjectsOfYmir.rsrc("player_in_nape"), PlayerInNapeRenderLayer::parse);
        PackRenderLayerManager.registerParser(SubjectsOfYmir.rsrc("lightning_sphere"), LightningSphereRenderLayer::parse);

        SoyDynamicTextureVariables.init();

        PalladiumClientEvents.REGISTER_ANIMATIONS.register(registry -> {
            registry.accept(SubjectsOfYmir.rsrc("block"), BlockAnimation.INSTANCE);
            registry.accept(SubjectsOfYmir.rsrc("bite"), BiteAnimation.INSTANCE);
            registry.accept(SubjectsOfYmir.rsrc("dagger"), DaggerAnimation.INSTANCE);
            registry.accept(SubjectsOfYmir.rsrc("flare_gun"), FlareGunAnimation.INSTANCE);
            registry.accept(SubjectsOfYmir.rsrc("odm"), OdmAnimation.INSTANCE);
            registry.accept(SubjectsOfYmir.rsrc("nape_cover"), NapeCoverAnimation.INSTANCE);
            registry.accept(SubjectsOfYmir.rsrc("eat"), EatAnimation.INSTANCE);
            registry.accept(SubjectsOfYmir.rsrc("apg_handle"), ApgHandleAnimation.INSTANCE);
        });

        EntityRendererRegistry.register(SoyEntities.TITAN_CORPSE, TitanCorpseEntityRenderer::new);
        EntityRendererRegistry.registerModelLayer(TitanCorpseModelLayer.TITAN_CORPSE_MODEL_LAYER_LOCATION, TitanCorpseModelLayer::createBodyLayer);
        EntityRendererRegistry.register(SoyEntities.ODM_NODE, OdmNodeEntityRenderer::new);
        EntityRendererRegistry.register(SoyEntities.FLARE, FlareEntityRenderer::new);
        EntityRendererRegistry.register(SoyEntities.THROWN_BLADE, ThrownBladeEntityRenderer::new);
        EntityRendererRegistry.register(SoyEntities.BULLET, BulletEntityRenderer::new);

        ParticleProviderRegistry.register(SoyParticles.SMALL_STEAM, SmallSteamParticleType.Provider::new);
        ParticleProviderRegistry.register(SoyParticles.LARGE_STEAM, LargeSteamParticleType.Provider::new);
        ParticleProviderRegistry.register(SoyParticles.EMBER, EmberParticleType.Provider::new);
        ParticleProviderRegistry.register(SoyParticles.DIRT_CLOUD, DirtCloudParticleType.Provider::new);
        ParticleProviderRegistry.register(SoyParticles.FLARE, FlareParticleType.Provider::new);
        ParticleProviderRegistry.register(SoyParticles.TRANSFORM_SPARK, TransformSparkParticleType.Provider::new);
        ParticleProviderRegistry.register(SoyParticles.TRANSFORM_ARC, TransformArcParticleType.Provider::new);
        ParticleProviderRegistry.register(SoyParticles.TRANSFORM_ZAP, TransformArcParticleType.Provider::new);
        ParticleProviderRegistry.register(SoyParticles.TRANSFORM_ZOP, TransformArcParticleType.Provider::new);
        ParticleProviderRegistry.register(SoyParticles.TRANSFORM_CRACK, TransformArcParticleType.Provider::new);
        ParticleProviderRegistry.register(SoyParticles.TRANSFORM_RAY, TransformRayParticleType.Provider::new);
        ParticleProviderRegistry.register(SoyParticles.ARMOR_DEBRIS, ArmorDebrisParticleType.Provider::new);

        ColorHandlerRegistry.registerItemColors((stack, i) -> {
            if (i > 0) return -1;
            else {
                ItemStack cartridge = ((FlareGunItem) stack.getItem()).getStack(stack);
                if (cartridge.isEmpty()) return -1;
                if (cartridge.getItem() instanceof FlareCartridgeItem cartridgeItem) return cartridgeItem.getColor(cartridge);
                return -1;
            }
        }, SoyItems.FLARE_GUN);
        ColorHandlerRegistry.registerItemColors((stack, i) -> i > 0 ? -1 : ((FlareCartridgeItem) stack.getItem()).getColor(stack), SoyItems.FLARE_CARTRIDGE);

        PlayerAnimationAccess.REGISTER_ANIMATION_EVENT.register((player, animationStack) -> {
            ModifierLayer<IAnimation> layer = new ModifierLayer<>();
            layer.addModifierBefore(new TitanAttackSpeedModifier(player));
            animationStack.addAnimLayer(0, layer);
            PlayerAnimationAccess.getPlayerAssociatedData(player).set(SubjectsOfYmir.rsrc("soy_animation"), layer);
        });

        SplashTextUtil.addRandom(250, "Dedicate your heart!");
        SplashTextUtil.addRandom(250, "Eren!");

        OverlayRegistry.registerOverlay(SubjectsOfYmir.MOD_ID + "/titan_exhaustion", SoyOverlays::renderExhaustionOverlay);
        OverlayRegistry.registerOverlay(SubjectsOfYmir.MOD_ID + "/all_hardening", SoyOverlays::renderAllHardeningOverlay);
        OverlayRegistry.registerOverlay(SubjectsOfYmir.MOD_ID + "/other_shifting", SoyOverlays::renderOtherShiftingOverlay);

        SubjectsOfYmir.LOGGER.info("Subjects of Ymir initialized on the client");
    }

    public static void setup() {
        ItemProperties.register(SoyItems.INJECTION.get(), SubjectsOfYmir.rsrc("spinal_fluid"), SubjectsOfYmirClient::getModelProgressForDataItem);
        ItemProperties.register(SoyItems.VIAL.get(), SubjectsOfYmir.rsrc("spinal_fluid"), SubjectsOfYmirClient::getModelProgressForDataItem);
        ItemProperties.register(SoyItems.FLARE_GUN.get(), SubjectsOfYmir.rsrc("flare"), SubjectsOfYmirClient::getHasContainedItem);
        ItemProperties.register(SoyItems.BLADE_HANDLE.get(), SubjectsOfYmir.rsrc("blade"), SubjectsOfYmirClient::getBladeForHandleItem);
        ItemProperties.register(SoyItems.APG_HANDLE.get(), SubjectsOfYmir.rsrc("ap_shells"), SubjectsOfYmirClient::getApShellForHandleItem);
        ItemProperties.register(OdmComponents.ODM_ITEMS.get("blade_sheath").get(), SubjectsOfYmir.rsrc("odm_blades"), SubjectsOfYmirClient::getBladesForComponentItem);
        ItemProperties.register(OdmComponents.ODM_ITEMS.get("blade_sheath_with_canister").get(), SubjectsOfYmir.rsrc("odm_blades"), SubjectsOfYmirClient::getBladesForComponentItem);
        ItemProperties.register(OdmComponents.ODM_ITEMS.get("anti_personnel_sheath").get(), SubjectsOfYmir.rsrc("odm_ap_shells"), SubjectsOfYmirClient::getApShellsForComponentItem);

        MenuScreens.register(SoyMenus.COMPRESSION.get(), CompressionScreen::new);

        SubjectsOfYmir.LOGGER.info("Subjects of Ymir client setup complete");
    }

    private static float getModelProgressForDataItem(ItemStack itemStack, ClientLevel clientLevel, LivingEntity livingEntity, int i) {
        if (itemStack.getItem() instanceof DataHoldingItem item) {
            return (float) item.get(itemStack) / item.max;
        }
        return 0;
    }

    private static float getBladeForHandleItem(ItemStack itemStack, ClientLevel clientLevel, LivingEntity livingEntity, int i) {
        if (itemStack.getItem() instanceof BladeHandleItem item) {
            if (item.getStack(itemStack).getItem() instanceof BladeItem) return 1;
            if (item.getStack(itemStack).is(Items.IRON_NUGGET)) return 0.5f;
        }
        return 0;
    }

    private static float getBladesForComponentItem(ItemStack itemStack, ClientLevel clientLevel, LivingEntity livingEntity, int i) {
        if (itemStack.getItem() instanceof OdmComponentItem component) {
            return (float) component.getBladeCount(itemStack) / component.getBladeCapacity();
        }
        return 0;
    }

    private static float getApShellForHandleItem(ItemStack itemStack, ClientLevel clientLevel, LivingEntity livingEntity, int i) {
        if (itemStack.getItem() instanceof ApgHandleItem item) {
            if (item.getStack(itemStack).getItem() instanceof ApShellItem) return 1;
            if (item.getStack(itemStack).is(SoyItems.IRON_BAMBOO.get())) return 0.5f;
        }
        return 0;
    }

    private static float getApShellsForComponentItem(ItemStack itemStack, ClientLevel clientLevel, LivingEntity livingEntity, int i) {
        if (itemStack.getItem() instanceof OdmComponentItem component) {
            return (float) component.getApShellCount(itemStack) / component.getApShellCapacity();
        }
        return 0;
    }

    private static float getHasContainedItem(ItemStack itemStack, ClientLevel clientLevel, LivingEntity livingEntity, int i) {
        return itemStack.getItem() instanceof ItemStackHoldingItem item && !item.getStack(itemStack).isEmpty() ? 1 : 0;
    }
}
