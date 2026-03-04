package rapik.customgui.hud.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import rapik.customgui.hud.HudModule;

import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.hud.setting.DoubleSetting;
import rapik.customgui.utils.CustomFont;

public class MemoryModule extends HudModule {
    private final BooleanSetting backgroundSetting = new BooleanSetting("Background", true);
    private final DoubleSetting opacitySetting = new DoubleSetting("Background Opacity", 128, 0, 255, 1);
    private final ColorSetting colorSetting = new ColorSetting("Text Color", 0xFFFFFFFF);

    public MemoryModule() {
        super("Memory", 10, 70);
        this.addSetting(backgroundSetting);
        this.addSetting(opacitySetting);
        this.addSetting(colorSetting);
    }

    @Override
    public ResourceLocation getIcon() {
        return CustomFont.MEMORY_ICON;
    }

    @Override
    public void render(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        long maxMemory = Runtime.getRuntime().maxMemory();
        long totalMemory = Runtime.getRuntime().totalMemory();
        long freeMemory = Runtime.getRuntime().freeMemory();
        long usedMemory = totalMemory - freeMemory;
        
        int percent = (int) (usedMemory * 100L / maxMemory);
        
        String text = "Mem: " + percent + "%";
        int textWidth = mc.font.width(text);
        int textHeight = mc.font.lineHeight;
        
        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);
        
        if (backgroundSetting.value) {
            int opacity = (int) opacitySetting.getValue();
            context.fill(0, 0, textWidth + 8, textHeight + 4, (opacity << 24)); 
        }
        context.drawString(mc.font, text, 4, 2, colorSetting.getColor(), true);
        this.setDimensions((int)((textWidth + 8) * this.scale), (int)((textHeight + 4) * this.scale));
        
        context.pose().popPose();
    }

    @Override
    public void renderDummy(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        String text = "Mem: 45%";
        int textWidth = mc.font.width(text);
        int textHeight = mc.font.lineHeight;
        
        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);
        
        if (backgroundSetting.value) {
            int opacity = (int) opacitySetting.getValue();
            context.fill(0, 0, textWidth + 8, textHeight + 4, (opacity << 24)); 
        }
        context.drawString(mc.font, text, 4, 2, colorSetting.getColor(), true);
        this.setDimensions((int)((textWidth + 8) * this.scale), (int)((textHeight + 4) * this.scale));
        
        context.pose().popPose();
    }
}
