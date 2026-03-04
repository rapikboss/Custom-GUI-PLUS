package rapik.customgui.hud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.hud.setting.DoubleSetting;
import rapik.customgui.hud.setting.GridSetting;
import rapik.customgui.hud.setting.ModeSetting;
import rapik.customgui.hud.setting.Setting;

public class ConfigManager {
    private static final File FILE = new File(FabricLoader.getInstance().getConfigDir().toFile(), "customgui.json");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    public static void save() {
        JsonObject root = new JsonObject();
        for (HudModule module : HudManager.INSTANCE.getModules()) {
            JsonObject obj = new JsonObject();
            obj.addProperty("x", module.x);
            obj.addProperty("y", module.y);
            obj.addProperty("enabled", module.enabled);
            obj.addProperty("scale", module.scale);
            
            for (Setting setting : module.getSettings()) {
                if (setting instanceof BooleanSetting) {
                    obj.addProperty(setting.name, ((BooleanSetting) setting).value);
                } else if (setting instanceof ModeSetting) {
                    obj.addProperty(setting.name, ((ModeSetting) setting).getMode());
                } else if (setting instanceof ColorSetting) {
                    obj.addProperty(setting.name, ((ColorSetting) setting).getColor());
                } else if (setting instanceof DoubleSetting) {
                    obj.addProperty(setting.name, ((DoubleSetting) setting).getValue());
                } else if (setting instanceof GridSetting) {
                    GridSetting gs = (GridSetting) setting;
                    com.google.gson.JsonArray array = new com.google.gson.JsonArray();
                    for (int i = 0; i < gs.size; i++) {
                        int rowVal = 0;
                        for (int j = 0; j < gs.size; j++) {
                            if (gs.getPixel(i, j)) rowVal |= (1 << j);
                        }
                        array.add(rowVal);
                    }
                    obj.add(setting.name, array);
                }
            }
            
            root.add(module.name, obj);
        }

        try (FileWriter writer = new FileWriter(FILE)) {
            GSON.toJson(root, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void load() {
        if (!FILE.exists()) {
            save(); 
            return;
        }

        try (FileReader reader = new FileReader(FILE)) {
            JsonObject root = JsonParser.parseReader(reader).getAsJsonObject();
            for (HudModule module : HudManager.INSTANCE.getModules()) {
                if (root.has(module.name)) {
                    JsonObject obj = root.getAsJsonObject(module.name);
                    if (obj.has("x")) module.x = obj.get("x").getAsInt();
                    if (obj.has("y")) module.y = obj.get("y").getAsInt();
                    if (obj.has("enabled")) module.enabled = obj.get("enabled").getAsBoolean();
                    if (obj.has("scale")) module.scale = obj.get("scale").getAsFloat();
                    
                    for (Setting setting : module.getSettings()) {
                        if (obj.has(setting.name)) {
                            if (setting instanceof BooleanSetting) {
                                ((BooleanSetting) setting).value = obj.get(setting.name).getAsBoolean();
                            } else if (setting instanceof ModeSetting) {
                                ((ModeSetting) setting).setMode(obj.get(setting.name).getAsString());
                            } else if (setting instanceof ColorSetting) {
                                ((ColorSetting) setting).setColor(obj.get(setting.name).getAsInt());
                            } else if (setting instanceof DoubleSetting) {
                                ((DoubleSetting) setting).setValue(obj.get(setting.name).getAsDouble());
                            } else if (setting instanceof GridSetting) {
                                GridSetting gs = (GridSetting) setting;
                                com.google.gson.JsonArray array = obj.getAsJsonArray(setting.name);
                                for (int i = 0; i < gs.size && i < array.size(); i++) {
                                    int rowVal = array.get(i).getAsInt();
                                    for (int j = 0; j < gs.size; j++) {
                                        gs.setPixel(i, j, (rowVal & (1 << j)) != 0);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
