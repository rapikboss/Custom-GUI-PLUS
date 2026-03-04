package rapik.customgui.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import rapik.customgui.hud.ConfigManager;
import rapik.customgui.hud.HudManager;
import rapik.customgui.hud.HudModule;
import rapik.customgui.utils.RenderUtils;
import rapik.customgui.utils.CustomFont;

public class CustomGuiScreen extends Screen {

    private HudModule draggingModule = null;
    private HudModule settingsModule = null;
    private int dragOffsetX = 0;
    private int dragOffsetY = 0;

    public CustomGuiScreen() {
        super(Component.literal("Custom GUI Editor"));
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        
        boolean isSnappedX = draggingModule != null && (draggingModule.x + draggingModule.width / 2) == centerX;
        boolean isSnappedY = draggingModule != null && (draggingModule.y + draggingModule.height / 2) == centerY;

        int colorX = isSnappedX ? 0xFF00FFFF : 0x00000000;
        int colorY = isSnappedY ? 0xFF00FFFF : 0x00000000;

        if (isSnappedX) context.fill(centerX, 0, centerX + 1, this.height, colorX);
        if (isSnappedY) context.fill(0, centerY, this.width, centerY + 1, colorY);

        String logoText = "CUSTOM GUI PLUS";

        context.pose().pushPose();
        context.pose().translate(centerX, 20, 0); 
        
        Component logoComp = Component.literal(logoText).withStyle(style -> style.withFont(CustomFont.LOGO_FONT));
        context.drawString(this.font, logoComp, -this.font.width(logoComp) / 2, 0, 0xFFFFFF, false);
        context.pose().popPose();
        
        String modsText = "MODS";
        Component modsComp = Component.literal(modsText).withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
        int modsWidth = this.font.width(modsComp);
        int btnWidth = 120;
        int btnHeight = 24;
        int btnX = centerX - btnWidth / 2;
        int btnY = centerY - 20;
        
        boolean hoverMods = mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight;
        
        RenderUtils.fillRoundedRect(context, btnX, btnY, btnWidth, btnHeight, btnHeight / 2, hoverMods ? 0x90000000 : 0x60000000);
        context.drawString(this.font, modsComp, centerX - modsWidth / 2, btnY + 8, 0xFFFFFF, false);

        for (HudModule module : HudManager.INSTANCE.getModules()) {
            if (module.enabled) {
                if (module.name.equals("Effect Status")) {
                    net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
                    if (mc.player == null || mc.player.getActiveEffects().isEmpty()) {
                        module.renderDummy(context, delta);
                    } else {
                        module.render(context, delta);
                    }
                } else if (module.name.equals("Toggle Sprint") || module.name.equals("Armor Status")) {
                    module.renderDummy(context, delta);
                } else {
                    module.render(context, delta);
                }
                
                if (module == draggingModule || module.isHovered(mouseX, mouseY) || module == settingsModule) {
                    int c = 0xFF00FFFF;
                    context.fill(module.x - 1, module.y - 1, module.x + module.width + 1, module.y, c);
                    context.fill(module.x - 1, module.y + module.height, module.x + module.width + 1, module.y + module.height + 1, c);
                    context.fill(module.x - 1, module.y, module.x, module.y + module.height, c);
                    context.fill(module.x + module.width, module.y, module.x + module.width + 1, module.y + module.height, c);
                }
            }
        }

        if (settingsModule != null && !settingsModule.getSettings().isEmpty() && settingsModule.enabled) {
            String btnText = "EDIT";
            int textW = this.font.width(btnText);
            int paddingX = 4;
            int paddingY = 2;
            int btnW = textW + paddingX * 2;
            int btnH = this.font.lineHeight + paddingY * 2;
            
            int sBtnX = settingsModule.x + settingsModule.width - btnW;
            int sBtnY = settingsModule.y + settingsModule.height + 4;
            
            boolean hoverBtn = mouseX >= sBtnX && mouseX <= sBtnX + btnW && mouseY >= sBtnY && mouseY <= sBtnY + btnH;
            
            RenderUtils.fillRoundedRect(context, sBtnX, sBtnY, btnW, btnH, btnH / 2, hoverBtn ? 0xCC444444 : 0xAA000000);
            context.drawString(this.font, btnText, sBtnX + paddingX, sBtnY + paddingY + 1, hoverBtn ? 0xFF00FFFF : 0xFFFFFFFF, false);
        }
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            if (settingsModule != null && !settingsModule.getSettings().isEmpty() && settingsModule.enabled) {
                String btnText = "EDIT";
                int textW = this.font.width(btnText);
                int paddingX = 4;
                int paddingY = 2;
                int btnW = textW + paddingX * 2;
                int btnH = this.font.lineHeight + paddingY * 2;
                
                int btnX = settingsModule.x + settingsModule.width - btnW;
                int btnY = settingsModule.y + settingsModule.height + 4;
                
                if (mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= btnY && mouseY <= btnY + btnH) {
                    this.minecraft.setScreen(new ModuleSettingsScreen(this, settingsModule));
                    return true;
                }
            }
            
            int btnWidth = 120;
            int btnHeight = 24;
            int btnX = this.width / 2 - btnWidth / 2;
            int btnY = this.height / 2 - 20;

            if (mouseX >= btnX && mouseX <= btnX + btnWidth && mouseY >= btnY && mouseY <= btnY + btnHeight) {
                this.minecraft.setScreen(new ModuleListScreen(this));
                return true;
            }

            settingsModule = null;

            for (int i = HudManager.INSTANCE.getModules().size() - 1; i >= 0; i--) {
                HudModule module = HudManager.INSTANCE.getModules().get(i);
                if (module.enabled && module.isHovered(mouseX, mouseY)) {
                    draggingModule = module;
                    dragOffsetX = (int) (mouseX - module.x);
                    dragOffsetY = (int) (mouseY - module.y);
                    return true;
                }
            }
        } else if (button == 1) {
            for (int i = HudManager.INSTANCE.getModules().size() - 1; i >= 0; i--) {
                HudModule module = HudManager.INSTANCE.getModules().get(i);
                if (module.enabled && module.isHovered(mouseX, mouseY)) {
                    if (!module.getSettings().isEmpty()) {
                        if (settingsModule == module) {
                            settingsModule = null; 
                        } else {
                            settingsModule = module;
                        }
                        return true;
                    }
                }
            }
            settingsModule = null;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && draggingModule != null) {
            draggingModule = null;
            ConfigManager.save();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (draggingModule != null) {
            draggingModule.x = (int) (mouseX - dragOffsetX);
            draggingModule.y = (int) (mouseY - dragOffsetY);
            
            int centerX = this.width / 2;
            if (Math.abs(draggingModule.x + draggingModule.width / 2 - centerX) < 6) {
                draggingModule.x = centerX - draggingModule.width / 2;
            }
            int centerY = this.height / 2;
            if (Math.abs(draggingModule.y + draggingModule.height / 2 - centerY) < 6) {
                draggingModule.y = centerY - draggingModule.height / 2;
            }
            
            if (draggingModule.x < 0) {
                draggingModule.x = 0;
            } else if (draggingModule.x + draggingModule.width > this.width) {
                draggingModule.x = this.width - draggingModule.width;
            }
            
            if (draggingModule.y < 0) {
                draggingModule.y = 0;
            } else if (draggingModule.y + draggingModule.height > this.height) {
                draggingModule.y = this.height - draggingModule.height;
            }
            
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
