package rapik.customgui.hud.setting;

public class ColorSetting extends Setting {
    private int color;

    public ColorSetting(String name, int defaultColor) {
        super(name);
        this.color = defaultColor;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }
}
