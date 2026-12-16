package net.phantompig.soy.client.entity;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.phantompig.soy.SubjectsOfYmir;
import net.phantompig.soy.entity.BulletEntity;
import net.phantompig.soy.entity.FlareEntity;
import org.jetbrains.annotations.NotNull;

public class BulletEntityRenderer extends ThrownItemRenderer<BulletEntity> {
    public BulletEntityRenderer(EntityRendererProvider.Context context) {
        super(context);
    }
}
