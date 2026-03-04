package rapik.customgui.hud.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import rapik.customgui.hud.HudModule;
import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.DoubleSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.utils.CustomFont;

public class CompassModule extends HudModule {

    private final BooleanSetting backgroundSetting = new BooleanSetting("Background", true);
    private final DoubleSetting opacitySetting = new DoubleSetting("Background Opacity", 128, 0, 255, 1);
    private final BooleanSetting showYaw = new BooleanSetting("Show Yaw", false);
    private final ColorSetting colorSetting = new ColorSetting("Text Color", 0xFFFFFFFF);

    public CompassModule() {
        super("Compass", 10, 150);
        this.addSetting(backgroundSetting);
        this.addSetting(opacitySetting);
        this.addSetting(showYaw);
        this.addSetting(colorSetting);
    }

    @Override
    public ResourceLocation getIcon() {
        return CustomFont.COMPASS_ICON;
    }

    @Override
    public void render(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        float yaw = mc.player.getYRot() % 360;
        if (yaw < 0) yaw += 360;
        
        String directionName = getDirection8(yaw);
        
        String text = directionName;
        if (showYaw.value) {
            text += String.format(" (%.1f)", yaw);
        }

        renderText(context, text);
    }

    private String getDirection8(float yaw) {
        if (yaw >= 337.5 || yaw < 22.5) return "South";
        if (yaw >= 22.5 && yaw < 67.5) return "South-West";
        if (yaw >= 67.5 && yaw < 112.5) return "West";
        if (yaw >= 112.5 && yaw < 157.5) return "North-West";
        if (yaw >= 157.5 && yaw < 202.5) return "North";
        if (yaw >= 202.5 && yaw < 247.5) return "North-East";
        if (yaw >= 247.5 && yaw < 292.5) return "East";
        if (yaw >= 292.5 && yaw < 337.5) return "South-East";
        return "Unknown";
    }

    @Override
    public void renderDummy(GuiGraphics context, float tickDelta) {
        String text = "North";
        if (showYaw.value) {
            text += " (0.0)";
        }
        renderText(context, text);
    }

    private void renderText(GuiGraphics context, String text) {
        Minecraft mc = Minecraft.getInstance();
        int textWidth = mc.font.width(text);
        int textHeight = mc.font.lineHeight;

        int padding = 4;
        int width = textWidth + padding * 2;
        int height = textHeight + padding * 2;

        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);

        if (backgroundSetting.value) {
            int opacity = (int) opacitySetting.getValue();
            context.fill(0, 0, width, height, (opacity << 24));
        }

        context.drawString(mc.font, text, padding, padding, colorSetting.getColor(), true);

        this.setDimensions((int)(width * this.scale), (int)(height * this.scale));
        context.pose().popPose();
    }
}
