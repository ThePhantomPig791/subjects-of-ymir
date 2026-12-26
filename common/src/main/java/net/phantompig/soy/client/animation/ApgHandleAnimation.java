package net.phantompig.soy.client.animation;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.phantompig.soy.item.ApgHandleItem;
import net.threetag.palladium.client.model.animation.PalladiumAnimation;

public class ApgHandleAnimation extends PalladiumAnimation {
    public static final ApgHandleAnimation INSTANCE = new ApgHandleAnimation();
    public ApgHandleAnimation() {
        super(50);
    }

    @Override
    public void animate(Builder builder, AbstractClientPlayer player, HumanoidModel<?> model, FirstPersonContext firstPersonContext, float partialTicks) {
        ItemStack stack = player.getUseItem();
        if (stack.getItem() instanceof ApgHandleItem) {
            boolean rightHand = player.getItemInHand(player.getMainArm() == HumanoidArm.RIGHT ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND).getItem() instanceof ApgHandleItem;
            boolean leftHand = player.getItemInHand(player.getMainArm() == HumanoidArm.LEFT ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND).getItem() instanceof ApgHandleItem;

            if (rightHand || leftHand) {
                double spd = Math.pow(player.getDeltaMovementLerped(partialTicks).lengthSqr(), 0.15) / 40;

                if (rightHand) {
                    builder.get(PlayerModelPart.RIGHT_ARM)
                            .setXRotShortest((float)((double)model.head.xRot - 1.5707963267948966 + spd * Math.sin(builder.getAgeInTicks() + 0.4)))
                            .setYRotShortest(model.head.yRot + (float) (spd * Math.sin(builder.getAgeInTicks() + 1.2)) + (player.isCrouching() ? 0.4f : 0))
                            .setZRotShortest(model.head.zRot + (float) (spd * Math.sin(builder.getAgeInTicks() + 0.3)));
                }
                if (leftHand) {
                    builder.get(PlayerModelPart.LEFT_ARM)
                            .setXRotShortest((float)((double)model.head.xRot - 1.5707963267948966 + spd * Math.sin(builder.getAgeInTicks())))
                            .setYRotShortest(model.head.yRot + (float) (spd * Math.sin(builder.getAgeInTicks() + 2.3)) - (player.isCrouching() ? 0.4f : 0))
                            .setZRotShortest(model.head.zRot + (float) (spd * Math.sin(builder.getAgeInTicks() + 1.4)));
                }
            }
        }
    }
}
