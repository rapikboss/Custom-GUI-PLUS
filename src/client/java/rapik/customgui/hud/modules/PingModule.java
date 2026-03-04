package rapik.customgui.hud.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import rapik.customgui.hud.HudModule;

import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.hud.setting.DoubleSetting;
import rapik.customgui.utils.CustomFont;
import net.minecraft.resources.ResourceLocation;

public class PingModule extends HudModule {
    private final BooleanSetting backgroundSetting = new BooleanSetting("Background", true);
    private final DoubleSetting opacitySetting = new DoubleSetting("Background Opacity", 128, 0, 255, 1);
    private final ColorSetting colorSetting = new ColorSetting("Text Color", 0xFFFFFFFF);

    public PingModule() {
        super("Ping", 10, 50);
        this.addSetting(backgroundSetting);
        this.addSetting(opacitySetting);
        this.addSetting(colorSetting);
    }

    @Override
    public ResourceLocation getIcon() {
        return CustomFont.PING_ICON;
    }

    @Override
    public void render(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        int ping = 0;
        if (mc.player != null && mc.getConnection() != null) {
            PlayerInfo entry = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (entry != null) {
                ping = entry.getLatency();
            }
        }
        
        String text = ping + " ms";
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
        String text = "25 ms";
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
