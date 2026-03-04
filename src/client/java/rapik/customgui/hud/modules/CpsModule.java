package rapik.customgui.hud.modules;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import rapik.customgui.hud.HudModule;
import rapik.customgui.utils.CustomFont;

import java.util.ArrayList;
import java.util.List;
import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.DoubleSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.hud.setting.ModeSetting;

public class CpsModule extends HudModule {

    private final List<Long> leftClicks = new ArrayList<>();
    private final List<Long> rightClicks = new ArrayList<>();
    private final BooleanSetting backgroundSetting = new BooleanSetting("Background", true);
    private final DoubleSetting opacitySetting = new DoubleSetting("Background Opacity", 128, 0, 255, 1);
    private final ColorSetting textColorSetting = new ColorSetting("Text Color", 0xFFFFFFFF);
    private final BooleanSetting showLeft = new BooleanSetting("Show Left", true);
    private final BooleanSetting showRight = new BooleanSetting("Show Right", true);
    private final ModeSetting styleSetting = new ModeSetting("Style", "[8 | 12 CPS]", "[8 | 12 CPS]", "8 | 12 CPS");
    private boolean wasLeftPressed = false;
    private boolean wasRightPressed = false;

    public CpsModule() {
        super("CPS", 10, 90);
        this.addSetting(backgroundSetting);
        this.addSetting(opacitySetting);
        this.addSetting(textColorSetting);
        this.addSetting(showLeft);
        this.addSetting(showRight);
        this.addSetting(styleSetting);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.options == null) return;
            boolean isLeftPressed = client.options.keyAttack.isDown();
            boolean isRightPressed = client.options.keyUse.isDown();

            long time = System.currentTimeMillis();

            if (isLeftPressed && !wasLeftPressed) leftClicks.add(time);
            if (isRightPressed && !wasRightPressed) rightClicks.add(time);

            wasLeftPressed = isLeftPressed;
            wasRightPressed = isRightPressed;
        });
    }

    @Override
    public ResourceLocation getIcon() {
        return CustomFont.CPS_ICON;
    }

    private int getCps(List<Long> clicks) {
        long time = System.currentTimeMillis();
        clicks.removeIf(t -> time - t > 1000);
        return clicks.size();
    }

    private String getFormattedText(int left, int right) {
        if (!showLeft.value && !showRight.value) return "";

        String base;
        if (showLeft.value && showRight.value) {
            base = left + " | " + right + " CPS";
        } else if (showLeft.value) {
            base = left + " CPS";
        } else {
            base = right + " CPS";
        }

        if (styleSetting.getMode().equals("[8 | 12 CPS]")) {
            return "[" + base + "]";
        }
        return base;
    }

    @Override
    public void render(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        int lCps = getCps(leftClicks);
        int rCps = getCps(rightClicks);
        
        String text = getFormattedText(lCps, rCps);
        if (text.isEmpty()) {
            this.setDimensions(0, 0);
            return;
        }

        int textWidth = mc.font.width(text);
        int textHeight = mc.font.lineHeight;
        
        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);
        
        if (backgroundSetting.value) {
            int opacity = (int) opacitySetting.getValue();
            context.fill(0, 0, textWidth + 8, textHeight + 4, (opacity << 24)); 
        }
        context.drawString(mc.font, text, 4, 2, textColorSetting.getColor(), true);
        this.setDimensions((int)((textWidth + 8) * this.scale), (int)((textHeight + 4) * this.scale));
        
        context.pose().popPose();
    }

    @Override
    public void renderDummy(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        
        String text = getFormattedText(8, 12);
        if (text.isEmpty()) {
            this.setDimensions(0, 0);
            return;
        }

        int textWidth = mc.font.width(text);
        int textHeight = mc.font.lineHeight;
        
        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);
        
        if (backgroundSetting.value) {
            int opacity = (int) opacitySetting.getValue();
            context.fill(0, 0, textWidth + 8, textHeight + 4, (opacity << 24)); 
        }
        context.drawString(mc.font, text, 4, 2, textColorSetting.getColor(), true);
        this.setDimensions((int)((textWidth + 8) * this.scale), (int)((textHeight + 4) * this.scale));
        
        context.pose().popPose();
    }
}
