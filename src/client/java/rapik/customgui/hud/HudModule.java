package rapik.customgui.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import rapik.customgui.hud.setting.Setting;

import java.util.ArrayList;
import java.util.List;

public abstract class HudModule {
    public String name;
    public boolean enabled = true;
    public int x;
    public int y;
    public int width;
    public int height;
    public float scale = 1.0f;
    
    private final List<Setting> settings = new ArrayList<>();

    public HudModule(String name, int defaultX, int defaultY) {
        this.name = name;
        this.x = defaultX;
        this.y = defaultY;
    }

    public abstract void render(GuiGraphics context, float tickDelta);
    public abstract void renderDummy(GuiGraphics context, float tickDelta);

    public void setDimensions(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public List<Setting> getSettings() {
        return settings;
    }
    
    protected void addSetting(Setting setting) {
        this.settings.add(setting);
    }

    public void setEnabled(boolean enabled) {
        if (this.enabled != enabled) {
            this.enabled = enabled;
            if (enabled) {
                onEnable();
            } else {
                onDisable();
            }
        }
    }

    public void onEnable() {}
    public void onDisable() {}

    public boolean isHovered(double mouseX, double mouseY) {
        return mouseX >= x && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    public ResourceLocation getIcon() {
        return null;
    }
}
