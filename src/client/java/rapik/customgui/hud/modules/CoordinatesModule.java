package rapik.customgui.hud.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import rapik.customgui.hud.HudModule;

import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.DoubleSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.hud.setting.ModeSetting;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import rapik.customgui.utils.CustomFont;

public class CoordinatesModule extends HudModule {

    private final BooleanSetting backgroundSetting = new BooleanSetting("Background", true);
    private final DoubleSetting opacitySetting = new DoubleSetting("Background Opacity", 128, 0, 255, 1);
    private final ColorSetting labelColor = new ColorSetting("Label Color", 0xFF00FFFF);
    private final ColorSetting valueColor = new ColorSetting("Value Color", 0xFFFFFFFF);
    private final BooleanSetting showBiome = new BooleanSetting("Show Biome", true);
    private final BooleanSetting showDirection = new BooleanSetting("Show Direction", true);
    private final BooleanSetting showYawPitch = new BooleanSetting("Show Yaw/Pitch", true);
    private final BooleanSetting showDecimals = new BooleanSetting("Show Decimals", false);
    private final DoubleSetting decimalPrecision = new DoubleSetting("Precision", 2, 1, 7, 1);
    private final ModeSetting layoutMode = new ModeSetting("Layout", "Vertical", "Vertical", "Horizontal");
    private final ModeSetting alignment = new ModeSetting("Alignment", "Left", "Left", "Center", "Right");
    
    private int lastWidth = -1;

    public CoordinatesModule() {
        super("Coordinates", 10, 30);
        this.addSetting(backgroundSetting);
        this.addSetting(opacitySetting);
        this.addSetting(layoutMode);
        this.addSetting(alignment);
        this.addSetting(labelColor);
        this.addSetting(valueColor);
        this.addSetting(showBiome);
        this.addSetting(showDirection);
        this.addSetting(showYawPitch);
        this.addSetting(showDecimals);
        this.addSetting(decimalPrecision);
    }

    @Override
    public ResourceLocation getIcon() {
        return CustomFont.COORDS_ICON;
    }

    @Override
    public void render(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        double posX = mc.player.getX();
        double posY = mc.player.getY();
        double posZ = mc.player.getZ();
        
        String format = showDecimals.value ? "%." + (int)decimalPrecision.getValue() + "f" : "%.0f";
        if (!showDecimals.value) {
            posX = Math.floor(posX);
            posY = Math.floor(posY);
            posZ = Math.floor(posZ);
        }

        int maxWidth = 0;
        boolean isHorizontal = layoutMode.getMode().equals("Horizontal");
        String xVal = String.format(format, posX);
        String yVal = String.format(format, posY);
        String zVal = String.format(format, posZ);

        if (isHorizontal) {
            maxWidth = mc.font.width("XYZ: " + xVal + " / " + yVal + " / " + zVal);
        } else {
            maxWidth = Math.max(maxWidth, mc.font.width("X: " + xVal));
            maxWidth = Math.max(maxWidth, mc.font.width("Y: " + yVal));
            maxWidth = Math.max(maxWidth, mc.font.width("Z: " + zVal));
        }
        
        String yawText = "";
        String pitchText = "";
        if (showYawPitch.value) {
            yawText = String.format("Yaw: %.1f", mc.player.getYRot());
            pitchText = String.format("Pitch: %.1f", mc.player.getXRot());
            if (isHorizontal) {
                maxWidth = Math.max(maxWidth, mc.font.width(yawText + "  " + pitchText));
            } else {
                maxWidth = Math.max(maxWidth, mc.font.width(yawText));
                maxWidth = Math.max(maxWidth, mc.font.width(pitchText));
            }
        }

        String biomeText = "";
        if (showBiome.value) {
            String biomeName = mc.level.getBiome(mc.player.blockPosition()).unwrapKey().get().location().getPath();
            biomeName = biomeName.substring(0, 1).toUpperCase() + biomeName.substring(1).replace("_", " ");
            biomeText = "Biome: " + biomeName;
            maxWidth = Math.max(maxWidth, mc.font.width(biomeText));
        }

        String dirText = "";
        if (showDirection.value) {
            float yaw = mc.player.getYRot() % 360;
            if (yaw < 0) yaw += 360;
            dirText = "Direction: " + getDirection8(yaw);
            maxWidth = Math.max(maxWidth, mc.font.width(dirText));
        }

        int totalLines = 0;
        if (isHorizontal) {
            totalLines = 1;
            if (showYawPitch.value) totalLines += 1;
        } else {
            totalLines = 3;
            if (showYawPitch.value) totalLines += 2;
        }
        if (showBiome.value) totalLines += 1;
        if (showDirection.value) totalLines += 1;
        int totalHeight = totalLines * 10;
        int newWidth = maxWidth + 8;

        if (lastWidth != -1 && lastWidth != newWidth) {
            int deltaW = newWidth - lastWidth;
            if (alignment.getMode().equals("Right")) {
                this.x -= Math.round(deltaW * scale);
            } else if (alignment.getMode().equals("Center")) {
                this.x -= Math.round((deltaW * scale) / 2f);
            }
        }
        lastWidth = newWidth;

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        if (this.x < 0) this.x = 0;
        if (this.x + (int)(newWidth * scale) > sw) this.x = sw - (int)(newWidth * scale);
        if (this.y < 0) this.y = 0;
        if (this.y + (int)((totalHeight + 4) * scale) > sh) this.y = sh - (int)((totalHeight + 4) * scale);

        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);

        if (backgroundSetting.value) {
            int opacity = (int) opacitySetting.getValue();
            context.fill(0, 0, newWidth, totalHeight + 4, (opacity << 24)); 
        }

        int yOffset = 2;
        if (isHorizontal) {
            drawAlignedLabelValue(context, mc, "XYZ: ", xVal + " / " + yVal + " / " + zVal, 4, yOffset, newWidth);
            yOffset += 10;

            if (showYawPitch.value) {
                String fullYawPitch = yawText + "  " + pitchText;
                int lineWidth = mc.font.width(fullYawPitch);
                int drawX = getAlignedX(lineWidth, newWidth);
                context.drawString(mc.font, "Yaw: ", drawX, yOffset, labelColor.getColor(), true);
                context.drawString(mc.font, yawText.substring(5), drawX + mc.font.width("Yaw: "), yOffset, valueColor.getColor(), true);
                int pitchStart = drawX + mc.font.width(yawText) + 8;
                context.drawString(mc.font, "Pitch: ", pitchStart, yOffset, labelColor.getColor(), true);
                context.drawString(mc.font, pitchText.substring(7), pitchStart + mc.font.width("Pitch: "), yOffset, valueColor.getColor(), true);
                yOffset += 10;
            }
        } else {
            drawAlignedLabelValue(context, mc, "X: ", xVal, 4, yOffset, newWidth);
            yOffset += 10;
            drawAlignedLabelValue(context, mc, "Y: ", yVal, 4, yOffset, newWidth);
            yOffset += 10;
            drawAlignedLabelValue(context, mc, "Z: ", zVal, 4, yOffset, newWidth);
            yOffset += 10;

            if (showYawPitch.value) {
                drawAlignedLabelValue(context, mc, "Yaw: ", yawText.substring(5), 4, yOffset, newWidth);
                yOffset += 10;
                drawAlignedLabelValue(context, mc, "Pitch: ", pitchText.substring(7), 4, yOffset, newWidth);
                yOffset += 10;
            }
        }

        if (showBiome.value) {
            drawAlignedLabelValue(context, mc, "Biome: ", biomeText.substring(7), 4, yOffset, newWidth);
            yOffset += 10;
        }
        if (showDirection.value) {
            drawAlignedLabelValue(context, mc, "Direction: ", dirText.substring(11), 4, yOffset, newWidth);
        }

        this.setDimensions((int)(newWidth * this.scale), (int)((totalHeight + 4) * this.scale));
        context.pose().popPose();
    }

    private int getAlignedX(int lineWidth, int totalWidth) {
        return switch (alignment.getMode()) {
            case "Center" -> (totalWidth / 2) - (lineWidth / 2);
            case "Right" -> totalWidth - 4 - lineWidth;
            default -> 4;
        };
    }

    private void drawAlignedLabelValue(GuiGraphics context, Minecraft mc, String label, String value, int x, int y, int totalWidth) {
        int lineWidth = mc.font.width(label + value);
        int drawX = getAlignedX(lineWidth, totalWidth);
        context.drawString(mc.font, label, drawX, y, labelColor.getColor(), true);
        context.drawString(mc.font, value, drawX + mc.font.width(label), y, valueColor.getColor(), true);
    }

    @Override
    public void renderDummy(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        
        String format = showDecimals.value ? "%." + (int)decimalPrecision.getValue() + "f" : "%.0f";
        String dummyX = String.format(format, 100.0);
        String dummyY = String.format(format, 60.0);
        String dummyZ = String.format(format, -100.0);

        int maxWidth = 0;
        boolean isHorizontal = layoutMode.getMode().equals("Horizontal");
        if (isHorizontal) {
            maxWidth = mc.font.width("XYZ: " + dummyX + " / " + dummyY + " / " + dummyZ);
            if (showYawPitch.value) maxWidth = Math.max(maxWidth, mc.font.width("Yaw: 90.0  Pitch: 0.0"));
        } else {
            maxWidth = mc.font.width("X: " + dummyX);
            maxWidth = Math.max(maxWidth, mc.font.width("Y: " + dummyY));
            maxWidth = Math.max(maxWidth, mc.font.width("Z: " + dummyZ));
            if (showYawPitch.value) {
                maxWidth = Math.max(maxWidth, mc.font.width("Yaw: 90.0"));
                maxWidth = Math.max(maxWidth, mc.font.width("Pitch: 0.0"));
            }
        }
        if (showBiome.value) maxWidth = Math.max(maxWidth, mc.font.width("Biome: Plains"));
        if (showDirection.value) maxWidth = Math.max(maxWidth, mc.font.width("Direction: South-West"));

        int totalLines = 0;
        if (isHorizontal) {
            totalLines = 1;
            if (showYawPitch.value) totalLines += 1;
        } else {
            totalLines = 3;
            if (showYawPitch.value) totalLines += 2;
        }
        if (showBiome.value) totalLines += 1;
        if (showDirection.value) totalLines += 1;
        int totalHeight = totalLines * 10;
        int newWidth = maxWidth + 8;

        if (lastWidth != -1 && lastWidth != newWidth) {
            int deltaW = newWidth - lastWidth;
            if (alignment.getMode().equals("Right")) {
                this.x -= Math.round(deltaW * scale);
            } else if (alignment.getMode().equals("Center")) {
                this.x -= Math.round((deltaW * scale) / 2f);
            }
        }
        lastWidth = newWidth;

        int sw = mc.getWindow().getGuiScaledWidth();
        int sh = mc.getWindow().getGuiScaledHeight();
        if (this.x < 0) this.x = 0;
        if (this.x + (int)(newWidth * scale) > sw) this.x = sw - (int)(newWidth * scale);
        if (this.y < 0) this.y = 0;
        if (this.y + (int)((totalHeight + 4) * scale) > sh) this.y = sh - (int)((totalHeight + 4) * scale);

        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);

        if (backgroundSetting.value) {
            int opacity = (int) opacitySetting.getValue();
            context.fill(0, 0, newWidth, totalHeight + 4, (opacity << 24)); 
        }

        int yOffset = 2;
        if (isHorizontal) {
            drawAlignedLabelValue(context, mc, "XYZ: ", dummyX + " / " + dummyY + " / " + dummyZ, 4, yOffset, newWidth);
            yOffset += 10;
            if (showYawPitch.value) {
                String fullYawPitch = "Yaw: 90.0  Pitch: 0.0";
                int lineWidth = mc.font.width(fullYawPitch);
                int drawX = getAlignedX(lineWidth, newWidth);
                
                context.drawString(mc.font, "Yaw: ", drawX, yOffset, labelColor.getColor(), true);
                context.drawString(mc.font, "90.0", drawX + mc.font.width("Yaw: "), yOffset, valueColor.getColor(), true);
                
                int pitchStart = drawX + mc.font.width("Yaw: 90.0") + 8;
                context.drawString(mc.font, "Pitch: ", pitchStart, yOffset, labelColor.getColor(), true);
                context.drawString(mc.font, "0.0", pitchStart + mc.font.width("Pitch: "), yOffset, valueColor.getColor(), true);
                yOffset += 10;
            }
        } else {
            drawAlignedLabelValue(context, mc, "X: ", dummyX, 4, yOffset, newWidth);
            yOffset += 10;
            drawAlignedLabelValue(context, mc, "Y: ", dummyY, 4, yOffset, newWidth);
            yOffset += 10;
            drawAlignedLabelValue(context, mc, "Z: ", dummyZ, 4, yOffset, newWidth);
            yOffset += 10;
            if (showYawPitch.value) {
                drawAlignedLabelValue(context, mc, "Yaw: ", "90.0", 4, yOffset, newWidth);
                yOffset += 10;
                drawAlignedLabelValue(context, mc, "Pitch: ", "0.0", 4, yOffset, newWidth);
                yOffset += 10;
            }
        }

        if (showBiome.value) {
            drawAlignedLabelValue(context, mc, "Biome: ", "Plains", 4, yOffset, newWidth);
            yOffset += 10;
        }

        if (showDirection.value) {
            drawAlignedLabelValue(context, mc, "Direction: ", "North", 4, yOffset, newWidth);
        }

        this.setDimensions((int)(newWidth * this.scale), (int)((totalHeight + 4) * this.scale));
        context.pose().popPose();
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
}
