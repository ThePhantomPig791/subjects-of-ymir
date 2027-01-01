package net.phantompig.soy.mixin.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.HumanoidArm;
import net.phantompig.soy.SoyConfig;
import net.phantompig.soy.item.OdmHandleItem;
import net.phantompig.soy.network.OdmHandlePressMessage;
import net.phantompig.soy.network.SoyNetwork;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyMapping.class)
public abstract class KeyMappingMixin {
    @Shadow private InputConstants.Key key;
    @Unique
    private static boolean soy$leftDown, soy$rightDown;

    @Inject(method = "click", at = @At("HEAD"), cancellable = true)
    private static void soy$click(InputConstants.Key key, CallbackInfo ci) {
        if (Minecraft.getInstance().player != null) {
            boolean rightHanded = Minecraft.getInstance().player.getMainArm() == HumanoidArm.RIGHT;
            if ((rightHanded ? Minecraft.getInstance().player.getMainHandItem() : Minecraft.getInstance().player.getOffhandItem()).getItem() instanceof OdmHandleItem) {
                if (key.getValue() == SoyConfig.Client.getRightHookKeycode()) {
                    if (!soy$rightDown) SoyNetwork.NETWORK.sendToServer(new OdmHandlePressMessage(true));
                    soy$rightDown = true;
                    ci.cancel();
                }
            }
            if ((!rightHanded ? Minecraft.getInstance().player.getMainHandItem() : Minecraft.getInstance().player.getOffhandItem()).getItem() instanceof OdmHandleItem) {
                if (key.getValue() == SoyConfig.Client.getLeftHookKeycode()) {
                    if (!soy$leftDown) SoyNetwork.NETWORK.sendToServer(new OdmHandlePressMessage(false));
                    soy$leftDown = true;
                    ci.cancel();
                }
            }
        }
    }

    @Inject(method = "setDown", at = @At("HEAD"))
    private void soy$setDown(boolean down, CallbackInfo ci) {
        if (down) return;
        final int keycode = key.getValue();
        if (keycode == SoyConfig.Client.getRightHookKeycode()) {
            if (SoyConfig.Client.requireHoldingOdmHooks() && soy$rightDown) SoyNetwork.NETWORK.sendToServer(new OdmHandlePressMessage(true));
            soy$rightDown = false;
        }
        if (keycode == SoyConfig.Client.getLeftHookKeycode()) {
            if (SoyConfig.Client.requireHoldingOdmHooks() && soy$leftDown) SoyNetwork.NETWORK.sendToServer(new OdmHandlePressMessage(false));
            soy$leftDown = false;
        }
    }
}