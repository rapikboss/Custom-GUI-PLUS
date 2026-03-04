package rapik.customgui.hud.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import rapik.customgui.hud.HudModule;
import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.DoubleSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.utils.CustomFont;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class TimeModule extends HudModule {

    private final BooleanSetting backgroundSetting = new BooleanSetting("Background", true);
    private final DoubleSetting opacitySetting = new DoubleSetting("Background Opacity", 128, 0, 255, 1);
    private final BooleanSetting format24h = new BooleanSetting("24 Hour Format", false);
    private final ColorSetting colorSetting = new ColorSetting("Text Color", 0xFFFFFFFF);

    private static final DateTimeFormatter FORMATTER_12H = DateTimeFormatter.ofPattern("hh:mm a");
    private static final DateTimeFormatter FORMATTER_24H = DateTimeFormatter.ofPattern("HH:mm");

    public TimeModule() {
        super("Time", 10, 210);
        this.addSetting(backgroundSetting);
        this.addSetting(opacitySetting);
        this.addSetting(format24h);
        this.addSetting(colorSetting);
    }

    @Override
    public ResourceLocation getIcon() {
        return CustomFont.TIME_ICON;
    }

    @Override
    public void render(GuiGraphics context, float tickDelta) {
        LocalTime now = LocalTime.now();
        String timeText = now.format(format24h.value ? FORMATTER_24H : FORMATTER_12H);
        renderText(context, timeText);
    }

    @Override
    public void renderDummy(GuiGraphics context, float tickDelta) {
        renderText(context, format24h.value ? "13:37" : "01:37 PM");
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
