package rapik.customgui.hud.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import rapik.customgui.hud.HudModule;
import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.DoubleSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.hud.setting.ModeSetting;
import rapik.customgui.utils.CustomFont;

public class FpsModule extends HudModule {
    private final BooleanSetting backgroundSetting = new BooleanSetting("Background", true);
    private final DoubleSetting opacitySetting = new DoubleSetting("Background Opacity", 128, 0, 255, 1);
    private final ModeSetting modeSetting = new ModeSetting("Style", "[120 FPS]", "[120 FPS]", "120 FPS", "120");
    private final ColorSetting colorSetting = new ColorSetting("Text Color", 0xFFFFFFFF);

    public FpsModule() {
        super("FPS", 10, 10);
        this.addSetting(backgroundSetting);
        this.addSetting(opacitySetting);
        this.addSetting(modeSetting);
        this.addSetting(colorSetting);
    }

    @Override
    public ResourceLocation getIcon() {
        return CustomFont.FPS_ICON;
    }

    private String getFormattedText(int fps) {
        String mode = modeSetting.getMode();
        switch (mode) {
            case "120 FPS": return fps + " FPS";
            case "120": return String.valueOf(fps);
            case "[120 FPS]":
            default: return "[" + fps + " FPS]";
        }
    }

    @Override
    public void render(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        renderFps(context, mc.getFps());
    }

    @Override
    public void renderDummy(GuiGraphics context, float tickDelta) {
        renderFps(context, 120);
    }

    private void renderFps(GuiGraphics context, int fpsValue) {
        Minecraft mc = Minecraft.getInstance();
        String text = getFormattedText(fpsValue);
        
        int textWidth = mc.font.width(text);
        int textHeight = mc.font.lineHeight;
        
        int totalWidth = textWidth + 8;
        int totalHeight = textHeight + 4;
        
        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);
        
        if (backgroundSetting.value) {
            int opacity = (int) opacitySetting.getValue();
            context.fill(0, 0, totalWidth, totalHeight, (opacity << 24)); 
        }
        
        context.drawString(mc.font, text, 4, 2, colorSetting.getColor(), true);
        
        this.setDimensions((int)(totalWidth * this.scale), (int)(totalHeight * this.scale));
        context.pose().popPose();
    }
}
