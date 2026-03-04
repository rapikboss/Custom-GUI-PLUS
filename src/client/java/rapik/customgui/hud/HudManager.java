package rapik.customgui.hud;

import rapik.customgui.hud.modules.*;

import java.util.ArrayList;
import java.util.List;

public class HudManager {
    public static final HudManager INSTANCE = new HudManager();
    private final List<HudModule> modules = new ArrayList<>();

    private HudManager() {
        addModule(new FpsModule());
        addModule(new CoordinatesModule());
        addModule(new PingModule());
        addModule(new MemoryModule());
        addModule(new CpsModule());
        addModule(new KeystrokesModule());
        addModule(new EffectStatusModule());
        addModule(new ArmorStatusModule());
        addModule(new CompassModule());
        addModule(new ToggleSprintModule());
        addModule(new TimeModule());
        addModule(new CrosshairIndicatorModule());
    }

    public void addModule(HudModule module) {
        modules.add(module);
    }

    public List<HudModule> getModules() {
        return modules;
    }

    public HudModule getModuleByName(String name) {
        for (HudModule module : modules) {
            if (module.name.equalsIgnoreCase(name)) {
                return module;
            }
        }
        return null;
    }

    public <T extends HudModule> T getModule(Class<T> clazz) {
        for (HudModule module : modules) {
            if (clazz.isInstance(module)) {
                return (T) module;
            }
        }
        return null;
    }
}
