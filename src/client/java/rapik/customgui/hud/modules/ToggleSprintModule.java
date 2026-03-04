package rapik.customgui.hud.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import rapik.customgui.hud.HudModule;
import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.DoubleSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.utils.CustomFont;

public class ToggleSprintModule extends HudModule {

    private final BooleanSetting backgroundSetting = new BooleanSetting("Background", true);
    private final DoubleSetting opacitySetting = new DoubleSetting("Background Opacity", 128, 0, 255, 1);
    private final ColorSetting colorSetting = new ColorSetting("Text Color", 0xFFFFFFFF);

    public ToggleSprintModule() {
        super("Toggle Sprint", 10, 180);
        this.addSetting(backgroundSetting);
        this.addSetting(opacitySetting);
        this.addSetting(colorSetting);
    }

    @Override
    public ResourceLocation getIcon() {
        return CustomFont.TOGGLE_SPRINT_ICON;
    }

    @Override
    public void render(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        String text = "";
        
        boolean isSprinting = mc.player.isSprinting();
        boolean isSneaking = mc.player.isShiftKeyDown();
        boolean isSprintToggled = mc.options.toggleSprint().get();
        boolean isSneakToggled = mc.options.toggleCrouch().get();

        if (isSprinting) {
            text = "Sprinting (" + (isSprintToggled ? "Toggled" : "Held") + ")";
        } else if (isSneaking) {
            text = "Sneaking (" + (isSneakToggled ? "Toggled" : "Held") + ")";
        }

        if (text.isEmpty()) {
            this.setDimensions(0, 0);
            return;
        }

        renderText(context, text);
    }

    @Override
    public void renderDummy(GuiGraphics context, float tickDelta) {
        renderText(context, "Sprinting (Toggled)");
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
