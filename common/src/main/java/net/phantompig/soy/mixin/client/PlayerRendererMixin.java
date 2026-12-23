package net.phantompig.soy.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.phantompig.soy.item.SoyItemTags;
import net.phantompig.soy.property.SoyProperties;
import net.threetag.palladium.item.Openable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerRenderer.class)
public abstract class PlayerRendererMixin {
    @Inject(method = "renderNameTag(Lnet/minecraft/client/player/AbstractClientPlayer;Lnet/minecraft/network/chat/Component;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;I)V", at = @At("HEAD"), cancellable = true)
    public void soy$renderNameTag(AbstractClientPlayer entity, Component displayName, PoseStack poseStack, MultiBufferSource buffer, int packedLight, CallbackInfo ci) {
        if (SoyProperties.PROGRESS.get(entity) > 0) {
            ci.cancel();
        }
        ItemStack headStack = entity.getItemBySlot(EquipmentSlot.HEAD);
        if (headStack.is(SoyItemTags.DISABLES_NAME_TAG) && (!(headStack.getItem() instanceof Openable openable) || !openable.isOpen(headStack))) {
            ci.cancel();
        }
    }
}
