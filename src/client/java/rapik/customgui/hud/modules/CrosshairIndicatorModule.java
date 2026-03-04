package rapik.customgui.hud.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import rapik.customgui.hud.HudModule;
import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.hud.setting.GridSetting;
import rapik.customgui.utils.CustomFont;
import rapik.customgui.utils.RenderUtils;

public class CrosshairIndicatorModule extends HudModule {
    public final GridSetting drawingSetting = new GridSetting("Drawing", 9);
    public final BooleanSetting playersSetting = new BooleanSetting("Players", true);
    public final BooleanSetting mobsSetting = new BooleanSetting("Mobs", true);
    public final BooleanSetting alwaysShowSetting = new BooleanSetting("Always Show", false);
    public final BooleanSetting adaptiveColorSetting = new BooleanSetting("Adaptive Color", true);
    public final ColorSetting colorSetting = new ColorSetting("Indicator Color", 0xFFFFFFFF);

    public CrosshairIndicatorModule() {
        super("Crosshair Indicator", 0, 0);
        this.addSetting(drawingSetting);
        this.addSetting(playersSetting);
        this.addSetting(mobsSetting);
        this.addSetting(alwaysShowSetting);
        this.addSetting(adaptiveColorSetting);
        this.addSetting(colorSetting);
        
        setupDefaultDesign();
    }

    @Override
    public ResourceLocation getIcon() {
        return CustomFont.CROSSHAIR_ICON;
    }

    private void setupDefaultDesign() {
        int s = drawingSetting.size;
        int mid = s / 2;
        int offset = 3;
        int len = 2;
        
        drawingSetting.setPixel(mid - offset, mid - offset, true);
        drawingSetting.setPixel(mid - offset - 1, mid - offset, true);
        drawingSetting.setPixel(mid - offset, mid - offset - 1, true);
        
        drawingSetting.setPixel(mid + offset, mid - offset, true);
        drawingSetting.setPixel(mid + offset + 1, mid - offset, true);
        drawingSetting.setPixel(mid + offset, mid - offset - 1, true);
        
        drawingSetting.setPixel(mid - offset, mid + offset, true);
        drawingSetting.setPixel(mid - offset - 1, mid + offset, true);
        drawingSetting.setPixel(mid - offset, mid + offset + 1, true);
        
        drawingSetting.setPixel(mid + offset, mid + offset, true);
        drawingSetting.setPixel(mid + offset + 1, mid + offset, true);
        drawingSetting.setPixel(mid + offset, mid + offset + 1, true);
    }

    @Override
    public void render(GuiGraphics context, float tickDelta) {
        this.setDimensions(0, 0);
    }

    @Override
    public void renderDummy(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        int guiWidth = mc.getWindow().getGuiScaledWidth();
        int guiHeight = mc.getWindow().getGuiScaledHeight();
        
        int centerX = (guiWidth - 15) / 2 + 7;
        int centerY = (guiHeight - 15) / 2 + 7;
        
        renderIndicator(context, centerX, centerY, colorSetting.getColor());
        this.setDimensions(0, 0);
    }

    public void renderIndicator(GuiGraphics context, int x, int y, int color) {
        int mid = drawingSetting.size / 2;
        boolean invert = adaptiveColorSetting.value;
        
        if (invert) RenderUtils.enableInversion(true);
        
        for (int i = 0; i < drawingSetting.size; i++) {
            for (int j = 0; j < drawingSetting.size; j++) {
                if (drawingSetting.getPixel(i, j)) {
                    int pX = x + (i - mid);
                    int pY = y + (j - mid);
                    context.fill(pX, pY, pX + 1, pY + 1, invert ? 0xAAFFFFFF : color);
                }
            }
        }
        
        if (invert) RenderUtils.enableInversion(false);
    }
}
