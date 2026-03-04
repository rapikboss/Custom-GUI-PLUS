package rapik.customgui.hud.setting;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting {
    private final List<String> modes;
    private int index;

    public ModeSetting(String name, String defaultMode, String... modes) {
        super(name);
        this.modes = Arrays.asList(modes);
        this.index = this.modes.indexOf(defaultMode);
        if (this.index == -1) {
            this.index = 0;
        }
    }

    public String getMode() {
        return modes.get(index);
    }

    public void cycle() {
        index++;
        if (index >= modes.size()) {
            index = 0;
        }
    }

    public void setMode(String mode) {
        int i = modes.indexOf(mode);
        if (i != -1) {
            this.index = i;
        }
    }

    public List<String> getModes() {
        return modes;
    }
}
