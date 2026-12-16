package net.phantompig.soy.client.entity;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.phantompig.soy.entity.BulletEntity;

public class BulletEntityRenderer extends ThrownItemRenderer<BulletEntity> {
    public BulletEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
}
