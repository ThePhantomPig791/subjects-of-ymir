package net.phantompig.soy.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CyclingSlotBackground;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.phantompig.soy.SubjectsOfYmir;
import net.phantompig.soy.menu.CompressionMenu;

import java.util.List;

public class CompressionScreen extends AbstractContainerScreen<CompressionMenu> {
    public static final ResourceLocation BACKGROUND_LOCATION = SubjectsOfYmir.rsrc("textures/gui/container/compression_screen.png");
    private static final List<ResourceLocation> BYPRODUCT_SLOT_ICONS = List.of(SubjectsOfYmir.rsrc("item/empty_compression_byproduct_injection"), SubjectsOfYmir.rsrc("item/empty_compression_byproduct_vial"), SubjectsOfYmir.rsrc("item/empty_compression_byproduct_canister"));

    private final CyclingSlotBackground byproductIcon = new CyclingSlotBackground(4);

    public CompressionScreen(CompressionMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);

        this.titleLabelX = 10;
        this.inventoryLabelX = 10;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(
                BACKGROUND_LOCATION,
                this.leftPos, this.topPos,
                0, 0,
                this.imageWidth, this.imageHeight,
                256, 256
        );
        this.byproductIcon.render(this.menu, guiGraphics, partialTick, this.leftPos, this.topPos);
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        this.byproductIcon.tick(BYPRODUCT_SLOT_ICONS);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
