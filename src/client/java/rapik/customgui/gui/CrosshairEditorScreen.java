package rapik.customgui.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import rapik.customgui.hud.setting.GridSetting;
import rapik.customgui.utils.RenderUtils;
import rapik.customgui.utils.CustomFont;
import rapik.customgui.hud.ConfigManager;

public class CrosshairEditorScreen extends Screen {
    private final Screen parent;
    private final GridSetting setting;
    private final int cellSize = 16;
    private boolean mirrorX = true;
    private boolean mirrorY = true;

    public CrosshairEditorScreen(Screen parent, GridSetting setting) {
        super(Component.literal("Crosshair Editor"));
        this.parent = parent;
        this.setting = setting;
    }

    @Override
    public void renderBackground(GuiGraphics context, int mouseX, int mouseY, float delta) {
        context.fill(0, 0, this.width, this.height, 0xBB000000);
    }

    @Override
    public void render(GuiGraphics context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        
        int gridTotalSize = setting.size * cellSize;
        int startX = this.width / 2 - gridTotalSize / 2;
        int startY = this.height / 2 - gridTotalSize / 2 - 20;

        Component titleComp = Component.literal("CROSSHAIR DESIGNER").withStyle(s -> s.withFont(CustomFont.PRODUCT_SANS).withBold(true));
        context.drawString(this.font, titleComp, this.width / 2 - this.font.width(titleComp) / 2, startY - 30, 0xFFFFFF, false);

        RenderUtils.fillRoundedRect(context, startX - 6, startY - 6, gridTotalSize + 12, gridTotalSize + 12, 8, 0xEE1A1A1A);

        int mid = setting.size / 2;
        int vSize = 7; 
        int vStart = mid - (vSize / 2);
        for (int i = 0; i < vSize; i++) {
            drawOverlayPixel(context, startX + (vStart + i) * cellSize, startY + mid * cellSize, 0x15FFFFFF);
            drawOverlayPixel(context, startX + mid * cellSize, startY + (vStart + i) * cellSize, 0x15FFFFFF);
        }

        for (int i = 0; i < setting.size; i++) {
            for (int j = 0; j < setting.size; j++) {
                int cellX = startX + i * cellSize;
                int cellY = startY + j * cellSize;
                
                boolean active = setting.getPixel(i, j);
                boolean hovered = mouseX >= cellX && mouseX <= cellX + cellSize && mouseY >= cellY && mouseY <= cellY + cellSize;

                context.fill(cellX, cellY, cellX + cellSize, cellY + 1, 0x08FFFFFF);
                context.fill(cellX, cellY, cellX + 1, cellY + cellSize, 0x08FFFFFF);

                if (i == mid || j == mid) {
                    context.fill(cellX, cellY, cellX + cellSize, cellY + 1, 0x15FFFFFF);
                    context.fill(cellX, cellY, cellX + 1, cellY + cellSize, 0x08FFFFFF);
                }

                if (active) {
                    context.fill(cellX + 1, cellY + 1, cellX + cellSize - 1, cellY + cellSize - 1, 0xFF00FFFF);
                } else if (hovered) {
                    context.fill(cellX + 1, cellY + 1, cellX + cellSize - 1, cellY + cellSize - 1, 0x3300FFFF);
                }
            }
        }
        
        renderSymmetryButton(context, "Mirror X", startX - 2, startY + gridTotalSize + 15, mirrorX, mouseX, mouseY, 0);
        renderSymmetryButton(context, "Mirror Y", startX + 54, startY + gridTotalSize + 15, mirrorY, mouseX, mouseY, 1);

        int btnW = 40;
        int btnH = 16;
        
        int clearX = startX + gridTotalSize - btnW + 2;
        int clearY = startY + gridTotalSize + 15;
        boolean hoverClear = mouseX >= clearX && mouseX <= clearX + btnW && mouseY >= clearY && mouseY <= clearY + btnH;
        RenderUtils.fillRoundedRect(context, clearX, clearY, btnW, btnH, 4, hoverClear ? 0xFFFF4444 : 0xFFC0392B);
        context.drawCenteredString(this.font, "CLR", clearX + btnW / 2, clearY + 4, 0xFFFFFFFF);

        int doneX = this.width / 2 - 25;
        int doneY = startY + gridTotalSize + 40;
        boolean hoverDone = mouseX >= doneX && mouseX <= doneX + 50 && mouseY >= doneY && mouseY <= doneY + 18;
        RenderUtils.fillRoundedRect(context, doneX, doneY, 50, 18, 6, hoverDone ? 0xFF00FFFF : 0xFF2A2A2A);
        context.drawCenteredString(this.font, "SAVE", doneX + 25, doneY + 5, hoverDone ? 0xFF000000 : 0xFF00FFFF);

        int prevBoxSize = 21;
        int prevX = startX + gridTotalSize + 30;
        int prevY = startY + 20;
        
        RenderUtils.fillRoundedRect(context, prevX, prevY, prevBoxSize, prevBoxSize, 4, 0xBB000000);
        context.drawString(this.font, "PREVIEW", prevX, prevY - 12, 0x88FFFFFF, false);
        
        int pMidX = prevX + (prevBoxSize / 2);
        int pMidY = prevY + (prevBoxSize / 2);

        for (int i = 0; i < setting.size; i++) {
            for (int j = 0; j < setting.size; j++) {
                if (setting.getPixel(i, j)) {
                    int dx = i - mid;
                    int dy = j - mid;
                    context.fill(pMidX + dx, pMidY + dy, pMidX + dx + 1, pMidY + dy + 1, 0xFF00FFFF);
                }
            }
        }
    }

    private void drawOverlayPixel(GuiGraphics context, int x, int y, int color) {
        context.fill(x + 1, y + 1, x + cellSize - 1, y + cellSize - 1, color);
    }

    private void renderSymmetryButton(GuiGraphics context, String name, int x, int y, boolean active, int mx, int my, int id) {
        int w = 52;
        int h = 16;
        boolean hovered = mx >= x && mx <= x + w && my >= y && my <= y + h;
        RenderUtils.fillRoundedRect(context, x, y, w, h, 4, active ? (hovered ? 0xFF353535 : 0xFF252525) : (hovered ? 0xFF222222 : 0xFF151515));
        RenderUtils.drawRoundedOutline(context, x, y, w, h, 4, 1, active ? 0xFF00FFFF : 0x33FFFFFF);
        context.drawCenteredString(this.font, (id == 0 ? "Mir X" : "Mir Y"), x + w / 2, y + 4, active ? 0xFFFFFFFF : 0x88FFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int gridTotalSize = setting.size * cellSize;
        int startX = this.width / 2 - gridTotalSize / 2;
        int startY = this.height / 2 - gridTotalSize / 2 - 20;

        if (mouseX >= startX && mouseX <= startX + gridTotalSize && mouseY >= startY && mouseY <= startY + gridTotalSize) {
            paintPixel((int)mouseX, (int)mouseY, startX, startY, !isMouseOverPixelActive((int)mouseX, (int)mouseY, startX, startY));
            return true;
        }

        if (mouseY >= startY + gridTotalSize + 15 && mouseY <= startY + gridTotalSize + 15 + 16) {
            if (mouseX >= startX - 2 && mouseX <= startX - 2 + 52) {
                mirrorX = !mirrorX;
                return true;
            }
            if (mouseX >= startX + 54 && mouseX <= startX + 54 + 52) {
                mirrorY = !mirrorY;
                return true;
            }
        }

        if (mouseX >= startX + gridTotalSize - 38 && mouseX <= startX + gridTotalSize + 2 && mouseY >= startY + gridTotalSize + 15 && mouseY <= startY + gridTotalSize + 31) {
            setting.clear();
            return true;
        }
        
        if (mouseX >= this.width / 2 - 30 && mouseX <= this.width / 2 + 30 && mouseY >= startY + gridTotalSize + 45 && mouseY <= startY + gridTotalSize + 65) {
            ConfigManager.save();
            this.minecraft.setScreen(parent);
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean isMouseOverPixelActive(int mx, int my, int sx, int sy) {
        int gx = (mx - sx) / cellSize;
        int gy = (my - sy) / cellSize;
        return setting.getPixel(gx, gy);
    }

    private void paintPixel(int mx, int my, int sx, int sy, boolean value) {
        int gx = (mx - sx) / cellSize;
        int gy = (my - sy) / cellSize;
        
        setting.setPixel(gx, gy, value);
        
        if (mirrorX) {
            setting.setPixel(setting.size - 1 - gx, gy, value);
        }
        if (mirrorY) {
            setting.setPixel(gx, setting.size - 1 - gy, value);
        }
        if (mirrorX && mirrorY) {
            setting.setPixel(setting.size - 1 - gx, setting.size - 1 - gy, value);
        }
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        int gridTotalSize = setting.size * cellSize;
        int startX = this.width / 2 - gridTotalSize / 2;
        int startY = this.height / 2 - gridTotalSize / 2 - 20;

        if (mouseX >= startX && mouseX <= startX + gridTotalSize && mouseY >= startY && mouseY <= startY + gridTotalSize) {
            paintPixel((int)mouseX, (int)mouseY, startX, startY, button == 0);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
