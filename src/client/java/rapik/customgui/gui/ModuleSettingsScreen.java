package rapik.customgui.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import rapik.customgui.hud.HudModule;
import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.hud.setting.DoubleSetting;
import rapik.customgui.hud.setting.GridSetting;
import rapik.customgui.hud.setting.ModeSetting;
import rapik.customgui.hud.setting.Setting;
import rapik.customgui.hud.ConfigManager;
import rapik.customgui.utils.RenderUtils;
import rapik.customgui.utils.CustomFont;

public class ModuleSettingsScreen extends Screen {
    private final Screen parent;
    private final HudModule module;
    private ColorSetting activeColorPicker = null;
    private boolean draggingPicker = false;
    private boolean draggingHue = false;
    private float[] activeHsb = new float[3];
    private boolean typingHex = false;
    private String hexInput = "";
    private DoubleSetting activeSlider = null;
    private float scrollOffset = 0;

    public ModuleSettingsScreen(Screen parent, HudModule module) {
        super(Component.literal(module.name + " Settings"));
        this.parent = parent;
        this.module = module;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int settingsCount = module.getSettings().size();
        int contentHeight = settingsCount * 24;
        int viewHeight = 160 - 45 - 30; 
        
        if (contentHeight > viewHeight) {
            scrollOffset += (float) (verticalAmount * 15);
            float maxScroll = contentHeight - viewHeight;
            if (scrollOffset > 0) scrollOffset = 0;
            if (scrollOffset < -maxScroll) scrollOffset = -maxScroll;
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0x99000000);
        
        int boxWidth = 280;
        int boxHeight = 160;
        int x = this.width / 2 - boxWidth / 2;
        int y = this.height / 2 - boxHeight / 2;
        
        RenderUtils.fillRoundedRect(context, x, y, boxWidth, boxHeight, 10, 0xEE101010);
        
        Component titleComp = Component.literal(module.name.toUpperCase() + " SETTINGS").withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
        context.drawString(this.font, titleComp, this.width / 2 - this.font.width(titleComp) / 2, y + 10, 0xFFFFFF, false);
        context.fill(x + 10, y + 25, x + boxWidth - 10, y + 26, 0x33FFFFFF);
        
        int backW = 60;
        int backH = 16;
        int backX = this.width / 2 - backW / 2;
        int backY = y + boxHeight - 24;
        boolean hoverBack = mouseX >= backX && mouseX <= backX + backW && mouseY >= backY && mouseY <= backY + backH;
        
        RenderUtils.fillRoundedRect(context, backX, backY, backW, backH, backH / 2, hoverBack ? 0xFF444444 : 0xFF222222);
        Component backText = Component.literal("BACK").withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
        context.drawString(this.font, backText, this.width / 2 - this.font.width(backText) / 2, backY + 4, hoverBack ? 0xFF00FFFF : 0xFFFFFFFF, false);

        context.enableScissor(x, y + 27, x + boxWidth, y + boxHeight - 27);
        
        int sY = y + 35 + (int)scrollOffset;
        for (Setting setting : module.getSettings()) {
            if (setting instanceof BooleanSetting) {
                BooleanSetting bs = (BooleanSetting) setting;
                int boxSize = 14;
                int btnX = x + 15;
                int textWidth = this.font.width(bs.name); 
                
                boolean hoverToggle = mouseX >= btnX && mouseX <= btnX + boxSize + 8 + textWidth && mouseY >= sY && mouseY <= sY + 16;
                
                RenderUtils.fillRoundedRect(context, btnX, sY + 1, boxSize, boxSize, 4, hoverToggle ? 0xFF555555 : 0xFF353535); 
                RenderUtils.fillRoundedRect(context, btnX + 1, sY + 2, boxSize - 2, boxSize - 2, 3, 0xFF141414);
                
                if (bs.value) {
                    context.pose().pushPose();
                    float scale = 1.2f;
                    context.pose().translate(btnX + 3.0f, sY + 3.0f, 0);
                    context.pose().scale(scale, scale, 1.0f);
                    context.drawString(this.font, "\u2714", 0, 0, 0xFF00FFFF, false);
                    context.pose().popPose();
                }
                
                Component labelComp = Component.literal(bs.name).withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
                context.drawString(this.font, labelComp, btnX + boxSize + 8, sY + 4, hoverToggle ? 0xFFFFFFFF : 0xFFE0E0E0, false);
            } else if (setting instanceof ModeSetting) {
                ModeSetting ms = (ModeSetting) setting;
                String currentMode = ms.getMode();
                int modeW = 80;
                int modeH = 16;
                int btnX = x + boxWidth - 15 - modeW;
                boolean hoverMode = mouseX >= btnX && mouseX <= btnX + modeW && mouseY >= sY && mouseY <= sY + modeH;
                
                Component labelComp = Component.literal(ms.name).withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
                context.drawString(this.font, labelComp, x + 15, sY + 4, 0xFFE0E0E0, false);
                
                RenderUtils.fillRoundedRect(context, btnX, sY, modeW, modeH, 4, hoverMode ? 0xFF444444 : 0xFF2A2A2A);
                Component modeComp = Component.literal(currentMode).withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
                context.drawString(this.font, modeComp, btnX + (modeW - this.font.width(modeComp)) / 2, sY + 4, 0xFF00FFFF, false);
                
            } else if (setting instanceof ColorSetting) {
                ColorSetting cs = (ColorSetting) setting;
                int boxSize = 14;
                int btnX = x + boxWidth - 15 - boxSize;
                boolean hoverColor = mouseX >= btnX && mouseX <= btnX + boxSize && mouseY >= sY + 1 && mouseY <= sY + 15;
                boolean isActive = (activeColorPicker == cs);
                
                Component labelComp = Component.literal(cs.name).withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS).withColor(isActive ? 0xFF00FFFF : 0xFFE0E0E0));
                context.drawString(this.font, labelComp, x + 15, sY + 4, 0xFFFFFFFF, false);

                RenderUtils.fillRoundedRect(context, btnX, sY + 1, boxSize, boxSize, 4, cs.getColor() | 0xFF000000);
                if (isActive || hoverColor) {
                    RenderUtils.fillRoundedRect(context, btnX - 1, sY, boxSize + 2, boxSize + 2, 5, isActive ? 0xFFFFFFFF : 0x88FFFFFF);
                    RenderUtils.fillRoundedRect(context, btnX, sY + 1, boxSize, boxSize, 4, cs.getColor() | 0xFF000000);
                }
            } else if (setting instanceof DoubleSetting) {
                DoubleSetting ds = (DoubleSetting) setting;
                int sliderW = 100;
                int sliderH = 4;
                int btnX = x + boxWidth - 15 - sliderW;
                
                Component labelComp = Component.literal(ds.name).withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
                context.drawString(this.font, labelComp, x + 15, sY + 4, 0xFFE0E0E0, false);
                
                int renderY = sY + 8;
                RenderUtils.fillRoundedRect(context, btnX, renderY, sliderW, sliderH, 2, 0xFF353535);
                double pct = (ds.getValue() - ds.getMin()) / (ds.getMax() - ds.getMin());
                int knobX = btnX + (int)(pct * sliderW);
                
                int labelW = this.font.width(labelComp);
                int resetX = x + 15 + labelW + 6;
                boolean hoverReset = mouseX >= resetX - 2 && mouseX <= resetX + 12 && mouseY >= sY && mouseY <= sY + 14;
                
                context.pose().pushPose();
                context.pose().translate(resetX, sY + 2, 0);
                context.pose().scale(1.4f, 1.4f, 1.0f);
                context.drawString(this.font, "\u21BB", 0, 0, hoverReset ? 0xFF00FFFF : 0x8800FFFF, false);
                context.pose().popPose();

                RenderUtils.fillRoundedRect(context, btnX, renderY, (int)(pct * sliderW), sliderH, 2, 0xFF00FFFF);
                RenderUtils.fillRoundedRect(context, knobX - 2, renderY - 4, 4, 12, 2, 0xFFFFFFFF);
                
                String valText = String.format("%.1f", ds.getValue());
                Component valComp = Component.literal(valText).withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
                context.drawString(this.font, valComp, btnX - 4 - this.font.width(valComp), sY + 4, 0xFFAAAAAA, false);
            } else if (setting instanceof GridSetting) {
                GridSetting gs = (GridSetting) setting;
                int btnW = 80;
                int btnH = 16;
                int btnX = x + boxWidth - 15 - btnW;
                boolean hoverEdit = mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= sY && mouseY <= sY + btnH;
                
                Component labelComp = Component.literal(gs.name).withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
                context.drawString(this.font, labelComp, x + 15, sY + 4, 0xFFE0E0E0, false);
                
                RenderUtils.fillRoundedRect(context, btnX, sY, btnW, btnH, 4, hoverEdit ? 0xFF00FFFF : 0xFF2A2A2A);
                Component editComp = Component.literal("EDIT").withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
                context.drawString(this.font, editComp, btnX + (btnW - this.font.width(editComp)) / 2, sY + 4, hoverEdit ? 0xFF000000 : 0xFF00FFFF, false);
            }
            sY += 24;
        }
        context.disableScissor();

        int settingsCount = module.getSettings().size();
        int contentHeight = settingsCount * 24;
        int viewHeight = boxHeight - 45 - 30;
        if (contentHeight > viewHeight) {
            int barWidth = 2;
            int barX = x + boxWidth - 6;
            int barHeight = (int) ((float) viewHeight / contentHeight * viewHeight);
            int barY = y + 35 + (int) ((-scrollOffset / (contentHeight - viewHeight)) * (viewHeight - barHeight));
            RenderUtils.fillRoundedRect(context, barX, barY, barWidth, barHeight, 1, 0xAAFFFFFF);
        }

        if (activeColorPicker != null) {
            int pickerW = 120;
            int pickerH = 175;
            int pX = x + boxWidth + 10;
            int pY = y;
            
            RenderUtils.fillRoundedRect(context, pX, pY, pickerW, pickerH, 10, 0xEE101010);
            Component pickerTitle = Component.literal("COLOR PICKER").withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
            context.drawString(this.font, pickerTitle, pX + (pickerW - this.font.width(pickerTitle)) / 2, pY + 8, 0xFFFFFF, false);
            
            int boxX = pX + 10;
            int boxY = pY + 25;
            RenderUtils.drawHsbBox(context, boxX, boxY, 100, 100, activeHsb[0]);
            
            float sat = activeHsb[1];
            float bri = activeHsb[2];
            int cursorX = boxX + (int)(sat * 100);
            int cursorY = boxY + (int)((1.0f - bri) * 100);
            RenderUtils.fillRoundedRect(context, cursorX - 1, boxY, 2, 100, 0, 0x44FFFFFF);
            RenderUtils.fillRoundedRect(context, boxX, cursorY - 1, 100, 2, 0, 0x44FFFFFF);
            context.fill(cursorX - 2, cursorY - 2, cursorX + 2, cursorY + 2, 0xFFFFFFFF);
            
            int hueY = pY + 130;
            RenderUtils.drawHueSlider(context, boxX, hueY, 100, 10);
            int hueCursorX = boxX + (int)(activeHsb[0] * 100);
            RenderUtils.fillRoundedRect(context, hueCursorX - 2, hueY - 2, 4, 14, 2, 0xFFFFFFFF);
            
            int hexY = pY + 150;
            RenderUtils.fillRoundedRect(context, boxX, hexY, 100, 16, 4, typingHex ? 0xFF333333 : 0xFF222222);
            context.drawString(this.font, "#", boxX + 4, hexY + 4, 0xFF888888, false);
            context.drawString(this.font, hexInput + (typingHex && (System.currentTimeMillis() / 500 % 2 == 0) ? "_" : ""), boxX + 12, hexY + 4, 0xFFFFFFFF, false);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int boxWidth = 280;
            int boxHeight = 160;
            int x = this.width / 2 - boxWidth / 2;
            int y = this.height / 2 - boxHeight / 2;
            
            typingHex = false;
            
            int backW = 60;
            int backH = 16;
            int backX = this.width / 2 - backW / 2;
            int backY = y + boxHeight - 24;
            
            if (mouseX >= backX && mouseX <= backX + backW && mouseY >= backY && mouseY <= backY + backH) {
                this.minecraft.setScreen(parent);
                ConfigManager.save();
                return true;
            }
            
            int sY = y + 35 + (int)scrollOffset;
            for (Setting setting : module.getSettings()) {
                if (mouseY >= y + 27 && mouseY <= y + boxHeight - 27) {
                    if (setting instanceof BooleanSetting) {
                        BooleanSetting bs = (BooleanSetting) setting;
                        int boxSize = 14;
                        int btnX = x + 15;
                        Component labelComp = Component.literal(bs.name).withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
                        int textWidth = this.font.width(labelComp);
                        
                        if (mouseX >= btnX && mouseX <= btnX + boxSize + 8 + textWidth && mouseY >= sY && mouseY <= sY + 16) {
                            bs.toggle();
                            ConfigManager.save();
                            return true;
                        }
                    } else if (setting instanceof ModeSetting) {
                        ModeSetting ms = (ModeSetting) setting;
                        int modeW = 80;
                        int modeH = 16;
                        int btnX = x + boxWidth - 15 - modeW;
                        
                        if (mouseX >= btnX && mouseX <= btnX + modeW && mouseY >= sY && mouseY <= sY + modeH) {
                            ms.cycle();
                            ConfigManager.save();
                            return true;
                        }
                    } else if (setting instanceof ColorSetting) {
                        ColorSetting cs = (ColorSetting) setting;
                        int boxSize = 14;
                        int btnX = x + boxWidth - 15 - boxSize;
                        int boxY = sY + 1;
                        if (mouseX >= x + 10 && mouseX <= btnX + boxSize && mouseY >= boxY && mouseY <= boxY + boxSize) {
                            if (activeColorPicker == cs) {
                                activeColorPicker = null;
                            } else {
                                activeColorPicker = cs;
                                int c = cs.getColor();
                                int r = (c >> 16) & 255;
                                int g = (c >> 8) & 255;
                                int b = c & 255;
                                RenderUtils.RGBtoHSB(r, g, b, activeHsb);
                                hexInput = String.format("%06X", c & 0xFFFFFF);
                            }
                            return true;
                        }
                    } else if (setting instanceof DoubleSetting) {
                        DoubleSetting ds = (DoubleSetting) setting;
                        int sliderW = 100;
                        int btnX = x + boxWidth - 15 - sliderW;
                        
                        Component labelComp = Component.literal(ds.name).withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS));
                        int labelW = this.font.width(labelComp);
                        int resetX = x + 15 + labelW + 6;
                        if (mouseX >= resetX - 2 && mouseX <= resetX + 12 && mouseY >= sY && mouseY <= sY + 14) {
                            ds.reset();
                            ConfigManager.save();
                            return true;
                        }

                        if (mouseX >= btnX - 5 && mouseX <= btnX + sliderW + 5 && mouseY >= sY && mouseY <= sY + 16) {
                            activeSlider = ds;
                            updateSliderValue(mouseX, btnX, sliderW);
                            return true;
                        }
                    } else if (setting instanceof GridSetting) {
                        GridSetting gs = (GridSetting) setting;
                        int btnW = 80;
                        int btnH = 16;
                        int btnX = x + boxWidth - 15 - btnW;

                        if (mouseX >= btnX && mouseX <= btnX + btnW && mouseY >= sY && mouseY <= sY + btnH) {
                            this.minecraft.setScreen(new CrosshairEditorScreen(this, gs));
                            return true;
                        }
                    }
                }
                sY += 24;
            }

            if (activeColorPicker != null) {
                int pX = x + boxWidth + 10;
                int pY = y;
                int boxX = pX + 10;
                int hsbY = pY + 25;
                if (mouseX >= boxX && mouseX <= boxX + 100 && mouseY >= hsbY && mouseY <= hsbY + 100) {
                    draggingPicker = true;
                    updateColorFromHSB(mouseX, mouseY, boxX, hsbY);
                    return true;
                }
                int hueY = pY + 130;
                if (mouseX >= boxX && mouseX <= boxX + 100 && mouseY >= hueY && mouseY <= hueY + 10) {
                    draggingHue = true;
                    updateHueFromSlider(mouseX, boxX);
                    return true;
                }
                int hexY = pY + 150;
                if (mouseX >= boxX && mouseX <= boxX + 100 && mouseY >= hexY && mouseY <= hexY + 16) {
                    typingHex = true;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && (draggingPicker || draggingHue || activeSlider != null)) {
            draggingPicker = false;
            draggingHue = false;
            activeSlider = null;
            ConfigManager.save();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (activeColorPicker != null) {
            int boxWidth = 280;
            int x = this.width / 2 - boxWidth / 2;
            int pX = x + boxWidth + 10;
            int pY = this.height / 2 - 160 / 2;
            int boxX = pX + 10;

            if (draggingPicker) {
                updateColorFromHSB(mouseX, mouseY, boxX, pY + 25);
                return true;
            } else if (draggingHue) {
                updateHueFromSlider(mouseX, boxX);
                return true;
            }
        }
        
        if (activeSlider != null) {
            int boxWidth = 280;
            int x = this.width / 2 - boxWidth / 2;
            int sliderW = 100;
            int btnX = x + boxWidth - 15 - sliderW;
            updateSliderValue(mouseX, btnX, sliderW);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    private void updateColorFromHSB(double mouseX, double mouseY, int boxX, int boxY) {
        if (activeColorPicker == null) return;
        float satPct = (float) (mouseX - boxX) / 100.0f;
        float briPct = 1.0f - ((float) (mouseY - boxY) / 100.0f);
        satPct = Math.max(0, Math.min(1, satPct));
        briPct = Math.max(0, Math.min(1, briPct));
        activeHsb[1] = satPct;
        activeHsb[2] = briPct;
        int newColor = RenderUtils.HSBtoRGB(activeHsb[0], activeHsb[1], activeHsb[2]);
        activeColorPicker.setColor(newColor);
        if (!typingHex) hexInput = String.format("%06X", newColor & 0xFFFFFF);
    }

    private void updateHueFromSlider(double mouseX, int sliderX) {
        if (activeColorPicker == null) return;
        float huePct = (float) (mouseX - sliderX) / 100.0f;
        huePct = Math.max(0, Math.min(1, huePct));
        activeHsb[0] = huePct;
        int newColor = RenderUtils.HSBtoRGB(activeHsb[0], activeHsb[1], activeHsb[2]);
        activeColorPicker.setColor(newColor);
        if (!typingHex) hexInput = String.format("%06X", newColor & 0xFFFFFF);
    }
    
    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (typingHex && activeColorPicker != null) {
            if (hexInput.length() < 6 && String.valueOf(codePoint).matches("[0-9a-fA-F]")) {
                hexInput += Character.toUpperCase(codePoint);
                applyHexColor();
                return true;
            }
        }
        return super.charTyped(codePoint, modifiers);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (typingHex && activeColorPicker != null) {
            if (keyCode == 259) { 
                if (!hexInput.isEmpty()) {
                    hexInput = hexInput.substring(0, hexInput.length() - 1);
                    applyHexColor();
                }
                return true;
            } else if (keyCode == 257 || keyCode == 284) { 
                typingHex = false;
                return true;
            }
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void applyHexColor() {
        if (hexInput.length() == 6) {
            try {
                int rgb = Integer.parseInt(hexInput, 16);
                activeColorPicker.setColor(rgb);
                int r = (rgb >> 16) & 255;
                int g = (rgb >> 8) & 255;
                int b = rgb & 255;
                RenderUtils.RGBtoHSB(r, g, b, activeHsb);
                ConfigManager.save();
            } catch (NumberFormatException ignored) {}
        }
    }

    private void updateSliderValue(double mouseX, int x, int width) {
        if (activeSlider == null) return;
        double pct = (mouseX - x) / (double) width;
        pct = Math.max(0, Math.min(1, pct));
        double val = activeSlider.getMin() + (activeSlider.getMax() - activeSlider.getMin()) * pct;
        activeSlider.setValue(val);
    }
}
