package io.github.n1ming.iceworld.food;

import io.github.n1ming.iceworld.IceWorld;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(modid = IceWorld.ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ThawingScreen extends AbstractContainerScreen<ThawingFurnace.Menu> {
    private static final ResourceLocation PANEL = IceWorld.id("textures/gui/thawing_furnace.png");

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(Thawing.MENU.get(), ThawingScreen::new));
    }

    private ThawingScreen(ThawingFurnace.Menu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    @Override protected void init() {
        super.init();
        titleLabelX = (imageWidth - font.width(title)) / 2;
    }

    @Override public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        renderBackground(gui);
        super.render(gui, mouseX, mouseY, partialTick);
        renderTooltip(gui, mouseX, mouseY);
    }

    @Override protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        gui.blit(PANEL, leftPos, topPos, 0, 0, imageWidth, imageHeight);
        if (menu.isLit()) {
            int flame = Math.min(14, menu.getLitProgress() + 1);
            gui.blit(PANEL, leftPos + 56, topPos + 50 - flame, 176, 14 - flame, 14, flame);
        }
        int progress = menu.getBurnProgress();
        if (progress > 0) gui.blit(PANEL, leftPos + 79, topPos + 34, 176, 14, progress, 16);
    }
}
