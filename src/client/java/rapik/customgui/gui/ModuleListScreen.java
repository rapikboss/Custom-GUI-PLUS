package rapik.customgui.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import rapik.customgui.hud.HudManager;
import rapik.customgui.hud.HudModule;
import rapik.customgui.hud.modules.FpsModule;
import rapik.customgui.hud.modules.CoordinatesModule;
import rapik.customgui.hud.modules.PingModule;
import rapik.customgui.utils.RenderUtils;
import rapik.customgui.utils.CustomFont;

import java.util.ArrayList;
import java.util.List;

public class ModuleListScreen extends Screen {

    private final Screen parent;
    private final List<ModuleCard> cards = new ArrayList<>();
    private double scrollAmount = 0;

    private static final int CARD_WIDTH = 170;
    private static final int CARD_HEIGHT = 125;
    private static final int SPACING = 12;
    private static final int TOP_MARGIN = 60;

    public ModuleListScreen(Screen parent) {
        super(Component.literal("Modules"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        cards.clear();
        int columns = 3;
        
        int gridWidth = (CARD_WIDTH * columns) + (SPACING * (columns - 1));
        int startX = this.width / 2 - gridWidth / 2;
        int startY = TOP_MARGIN;

        List<HudModule> modules = HudManager.INSTANCE.getModules();
        for (int i = 0; i < modules.size(); i++) {
            int row = i / columns;
            int col = i % columns;
            int x = startX + col * (CARD_WIDTH + SPACING);
            int y = startY + row * (CARD_HEIGHT + SPACING);
            cards.add(new ModuleCard(modules.get(i), x, y, CARD_WIDTH, CARD_HEIGHT));
        }
    }

    @Override
    public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x90000000);
        
        context.pose().pushPose();
        
        Component titleComp = Component.literal("HUD MODULES").withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
        context.drawString(this.font, titleComp, this.width / 2 - this.font.width(titleComp) / 2, 20, 0xFFFFFF, false);
        
        context.enableScissor(0, 50, this.width, this.height);
        context.pose().translate(0, (float) Math.floor(scrollAmount), 0);
        
        for (ModuleCard card : cards) {
            card.render(context, mouseX, (int)(mouseY - scrollAmount));
        }
        
        context.disableScissor();
        context.pose().popPose();
        
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int columns = 3;
        int rows = (int) Math.ceil(cards.size() / (double) columns);
        int totalHeight = TOP_MARGIN + rows * (CARD_HEIGHT + SPACING);
        int viewHeight = this.height;
        
        if (totalHeight > viewHeight) {
            scrollAmount += verticalAmount * 25;
            if (scrollAmount > 0) scrollAmount = 0;
            double minScroll = viewHeight - totalHeight - 20;
            if (scrollAmount < minScroll) scrollAmount = minScroll;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (ModuleCard card : cards) {
            if (card.mouseClicked(mouseX, mouseY - scrollAmount, button)) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }

    private class ModuleCard {
        private final HudModule module;
        private final int x, y, width, height;

        public ModuleCard(HudModule module, int x, int y, int width, int height) {
            this.module = module;
            this.x = x;
            this.y = y;
            this.width = width;
            this.height = height;
        }

        public void render(GuiGraphics context, int mouseX, int mouseY) {
            boolean hovered = mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
            
            RenderUtils.fillRoundedRect(context, x, y, width, height, 8, 0xAA101010);
            
            int baseColor = module.enabled ? 0xFF27AE60 : 0xFFC0392B;
            int outlineColor = hovered ? (module.enabled ? 0xFF2ECC71 : 0xFFE74C3C) : baseColor;
            
            RenderUtils.drawRoundedOutline(context, x, y, width, height, 8, 1, outlineColor);

            Component nameComp = Component.literal(module.name).withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
            context.drawString(ModuleListScreen.this.font, nameComp, x + (width - ModuleListScreen.this.font.width(nameComp)) / 2, y + 10, 0xFFFFFF, false);

            ResourceLocation icon = module.getIcon();
            if (icon != null) {
                int iconWidth = 64;
                int iconHeight = 64;

                if (module.name.equalsIgnoreCase("Keystrokes") || module.name.equalsIgnoreCase("Effect Status")) {
                    iconWidth = 76;
                    iconHeight = 76;
                } else if (module.name.equalsIgnoreCase("Time")) {
                    iconWidth = 105;
                    iconHeight = 84;
                } else if (module.name.equalsIgnoreCase("Toggle Sprint")) {
                    iconWidth = 100;
                    iconHeight = 80;
                } else if (module.name.equalsIgnoreCase("Crosshair Indicator") || module.name.equalsIgnoreCase("Compass") || module.name.equalsIgnoreCase("Armor Status")) {
                    iconWidth = 110;
                    iconHeight = 84;
                }

                int iconX = x + (width - iconWidth) / 2;
                int titleAreaBottom = y + 25;
                int buttonAreaTop = y + height - 35;
                int iconY = titleAreaBottom + (buttonAreaTop - titleAreaBottom - iconHeight) / 2;
                
                RenderSystem.enableBlend();
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
                context.blit(RenderType::guiTextured, icon, iconX, iconY, 0f, 0f, iconWidth, iconHeight, iconWidth, iconHeight, iconWidth, iconHeight);
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
            }

            int toggleWidth = width - 20;
            int toggleHeight = 20;
            int toggleX = x + 10;
            int toggleY = y + height - 30;
            boolean toggleHovered = mouseX >= toggleX && mouseX <= toggleX + toggleWidth && mouseY >= toggleY && mouseY <= toggleY + toggleHeight;
            
            int color = module.enabled ? (toggleHovered ? 0xFF2ECC71 : 0xFF27AE60) : (toggleHovered ? 0xFFE74C3C : 0xFFC0392B);
            RenderUtils.fillRoundedRect(context, toggleX, toggleY, toggleWidth, toggleHeight, 6, color);
            
            Component toggleText = Component.literal(module.enabled ? "ENABLED" : "DISABLED").withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
            context.drawString(ModuleListScreen.this.font, toggleText, toggleX + (toggleWidth - ModuleListScreen.this.font.width(toggleText)) / 2, toggleY + 6, 0xFFFFFF, false);
        }

        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            int toggleWidth = width - 20;
            int toggleHeight = 20;
            int toggleX = x + 10;
            int toggleY = y + height - 30;
            if (mouseX >= toggleX && mouseX <= toggleX + toggleWidth && mouseY >= toggleY && mouseY <= toggleY + toggleHeight) {
                module.setEnabled(!module.enabled);
                return true;
            }

            if (mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height) {
                ModuleListScreen.this.minecraft.setScreen(new ModuleSettingsScreen(ModuleListScreen.this, module));
                return true;
            }

            return false;
        }
    }
}
