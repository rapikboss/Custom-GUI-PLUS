package rapik.customgui.hud.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.ResourceLocation;
import rapik.customgui.hud.HudModule;
import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.DoubleSetting;
import rapik.customgui.hud.setting.ModeSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.utils.CustomFont;

public class KeystrokesModule extends HudModule {

    private final BooleanSetting backgroundSetting = new BooleanSetting("Background", true);
    private final DoubleSetting opacitySetting = new DoubleSetting("Background Opacity", 128, 0, 255, 1);
    private final ModeSetting layoutMode = new ModeSetting("Layout", "WASD", "WASD", "Arrows");
    private final ColorSetting pressedBgColor = new ColorSetting("Press BG Color", 0xAAFFFFFF);
    private final ColorSetting pressedTextColor = new ColorSetting("Press Text Color", 0xFF000000);
    private final ColorSetting idleTextColor = new ColorSetting("Idle Text Color", 0xFFFFFFFF);
    private final ColorSetting idleBgColor = new ColorSetting("Idle BG Color", 0x00000000);
    private final BooleanSetting showMouse = new BooleanSetting("Show Mouse", true);

    public KeystrokesModule() {
        super("Keystrokes", 10, 110);
        this.addSetting(backgroundSetting);
        this.addSetting(opacitySetting);
        this.addSetting(layoutMode);
        this.addSetting(showMouse);
        this.addSetting(pressedBgColor);
        this.addSetting(pressedTextColor);
        this.addSetting(idleTextColor);
        this.addSetting(idleBgColor);
    }

    @Override
    public ResourceLocation getIcon() {
        return CustomFont.KEYSTROKES_ICON;
    }

    private void drawKey(GuiGraphics context, int x, int y, int width, int height, KeyMapping key, String name) {
        Minecraft mc = Minecraft.getInstance();
        boolean pressed = key.isDown();

        int opacity = (int) opacitySetting.getValue();
        int bgColor;
        if (pressed) {
            bgColor = pressedBgColor.getColor();
        } else {
            if (idleBgColor.getColor() != 0x00000000) {
                bgColor = idleBgColor.getColor();
            } else {
                bgColor = backgroundSetting.value ? (opacity << 24) : 0x00000000;
            }
        }
        
        int textColor = pressed ? pressedTextColor.getColor() : idleTextColor.getColor();

        if (bgColor != 0x00000000) {
            context.fill(x, y, x + width, y + height, bgColor);
        }
        
        int textWidth = mc.font.width(name);
        context.drawString(mc.font, name, x + (width - textWidth) / 2, y + (height - mc.font.lineHeight) / 2, textColor, false);
    }

    private void drawDummyKey(GuiGraphics context, int x, int y, int width, int height, String name, boolean pressed) {
        Minecraft mc = Minecraft.getInstance();
        int opacity = (int) opacitySetting.getValue();
        int bgColor;
        if (pressed) {
            bgColor = pressedBgColor.getColor();
        } else {
            if (idleBgColor.getColor() != 0x00000000) {
                bgColor = idleBgColor.getColor();
            } else {
                bgColor = backgroundSetting.value ? (opacity << 24) : 0x00000000;
            }
        }
        
        int textColor = pressed ? pressedTextColor.getColor() : idleTextColor.getColor();

        if (bgColor != 0x00000000) {
            context.fill(x, y, x + width, y + height, bgColor);
        }
        
        int textWidth = mc.font.width(name);
        context.drawString(mc.font, name, x + (width - textWidth) / 2, y + (height - mc.font.lineHeight) / 2, textColor, false);
    }

    @Override
    public void render(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.options == null) return;

        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);

        int size = 20;
        int gap = 2;
        boolean isArrows = layoutMode.getMode().equals("Arrows");
        
        drawKey(context, size + gap, 0, size, size, mc.options.keyUp, isArrows ? "↑" : "W");
        drawKey(context, 0, size + gap, size, size, mc.options.keyLeft, isArrows ? "←" : "A");
        drawKey(context, size + gap, size + gap, size, size, mc.options.keyDown, isArrows ? "↓" : "S");
        drawKey(context, (size + gap) * 2, size + gap, size, size, mc.options.keyRight, isArrows ? "→" : "D");
        
        if (showMouse.value) {
            int mouseWidth = (size * 3 + gap * 2 - gap) / 2;
            drawKey(context, 0, (size + gap) * 2, mouseWidth, size, mc.options.keyAttack, "LMB");
            drawKey(context, mouseWidth + gap, (size + gap) * 2, mouseWidth, size, mc.options.keyUse, "RMB");
        }

        int finalHeight = showMouse.value ? (size * 3 + gap * 2) : (size * 2 + gap);
        this.setDimensions((int)((size * 3 + gap * 2) * this.scale), (int)(finalHeight * this.scale));
        context.pose().popPose();
    }

    @Override
    public void renderDummy(GuiGraphics context, float tickDelta) {
        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);

        int size = 20;
        int gap = 2;
        boolean isArrows = layoutMode.getMode().equals("Arrows");
        
        drawDummyKey(context, size + gap, 0, size, size, isArrows ? "↑" : "W", true);
        drawDummyKey(context, 0, size + gap, size, size, isArrows ? "←" : "A", false);
        drawDummyKey(context, size + gap, size + gap, size, size, isArrows ? "↓" : "S", false);
        drawDummyKey(context, (size + gap) * 2, size + gap, size, size, isArrows ? "→" : "D", false);
        
        if (showMouse.value) {
            int mouseWidth = (size * 3 + gap * 2 - gap) / 2;
            drawDummyKey(context, 0, (size + gap) * 2, mouseWidth, size, "LMB", false);
            drawDummyKey(context, mouseWidth + gap, (size + gap) * 2, mouseWidth, size, "RMB", true);
        }

        int finalHeight = showMouse.value ? (size * 3 + gap * 2) : (size * 2 + gap);
        this.setDimensions((int)((size * 3 + gap * 2) * this.scale), (int)(finalHeight * this.scale));
        context.pose().popPose();
    }
}
