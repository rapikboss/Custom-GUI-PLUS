package rapik.customgui.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.CoreShaders;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

public class RenderUtils {

    public static void fillRoundedRect(GuiGraphics context, int x, int y, int width, int height, int radius, int color) {
        if (radius <= 0) {
            context.fill(x, y, x + width, y + height, color);
            return;
        }

        radius = Math.min(radius, Math.min(width / 2, height / 2));

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        
        float f3 = (float)(color >> 24 & 255) / 255.0F;
        float f = (float)(color >> 16 & 255) / 255.0F;
        float f1 = (float)(color >> 8 & 255) / 255.0F;
        float f2 = (float)(color & 255) / 255.0F;

        Tesselator tesselator = Tesselator.getInstance();
        RenderSystem.setShader(CoreShaders.POSITION_COLOR);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        BufferBuilder bufferbuilder = tesselator.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        
        Matrix4f matrix = context.pose().last().pose();

        float centerX = x + width / 2.0f;
        float centerY = y + height / 2.0f;
        bufferbuilder.addVertex(matrix, centerX, centerY, 0.0F).setColor(f, f1, f2, f3);

        int pointsPerCorner = 30;

        for (int i = 0; i <= pointsPerCorner; i++) {
            double angle = Math.PI + (Math.PI / 2.0) * (i / (double)pointsPerCorner);
            bufferbuilder.addVertex(matrix, (float)(x + radius + Math.cos(angle) * radius), (float)(y + radius + Math.sin(angle) * radius), 0.0F).setColor(f, f1, f2, f3);
        }

        for (int i = 0; i <= pointsPerCorner; i++) {
            double angle = Math.PI * 1.5 + (Math.PI / 2.0) * (i / (double)pointsPerCorner);
            bufferbuilder.addVertex(matrix, (float)(x + width - radius + Math.cos(angle) * radius), (float)(y + radius + Math.sin(angle) * radius), 0.0F).setColor(f, f1, f2, f3);
        }

        for (int i = 0; i <= pointsPerCorner; i++) {
            double angle = 0 + (Math.PI / 2.0) * (i / (double)pointsPerCorner);
            bufferbuilder.addVertex(matrix, (float)(x + width - radius + Math.cos(angle) * radius), (float)(y + height - radius + Math.sin(angle) * radius), 0.0F).setColor(f, f1, f2, f3);
        }

        for (int i = 0; i <= pointsPerCorner; i++) {
            double angle = Math.PI / 2.0 + (Math.PI / 2.0) * (i / (double)pointsPerCorner);
            bufferbuilder.addVertex(matrix, (float)(x + radius + Math.cos(angle) * radius), (float)(y + height - radius + Math.sin(angle) * radius), 0.0F).setColor(f, f1, f2, f3);
        }

        bufferbuilder.addVertex(matrix, (float)(x + radius + Math.cos(Math.PI) * radius), (float)(y + radius + Math.sin(Math.PI) * radius), 0.0F).setColor(f, f1, f2, f3);

        BufferUploader.drawWithShader(bufferbuilder.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static float[] RGBtoHSB(int r, int g, int b, float[] hsbvals) {
        if (hsbvals == null) hsbvals = new float[3];
        int cmax = (r > g) ? r : g;
        if (b > cmax) cmax = b;
        int cmin = (r < g) ? r : g;
        if (b < cmin) cmin = b;

        float brightness = ((float) cmax) / 255.0f;
        float saturation = 0;
        if (cmax != 0)
            saturation = ((float) (cmax - cmin)) / ((float) cmax);
            
        float hue = 0;
        if (saturation == 0) {
            hue = 0;
        } else {
            float redc = ((float) (cmax - r)) / ((float) (cmax - cmin));
            float greenc = ((float) (cmax - g)) / ((float) (cmax - cmin));
            float bluec = ((float) (cmax - b)) / ((float) (cmax - cmin));
            if (r == cmax)
                hue = bluec - greenc;
            else if (g == cmax)
                hue = 2.0f + redc - bluec;
            else
                hue = 4.0f + greenc - redc;
            hue = hue / 6.0f;
            if (hue < 0)
                hue = hue + 1.0f;
        }
        hsbvals[0] = hue;
        hsbvals[1] = saturation;
        hsbvals[2] = brightness;
        return hsbvals;
    }

    public static int HSBtoRGB(float hue, float saturation, float brightness) {
        int r = 0, g = 0, b = 0;
        if (saturation == 0) {
            r = g = b = (int) (brightness * 255.0f + 0.5f);
        } else {
            float h = (hue - (float)Math.floor(hue)) * 6.0f;
            float f = h - (float)Math.floor(h);
            float p = brightness * (1.0f - saturation);
            float q = brightness * (1.0f - saturation * f);
            float t = brightness * (1.0f - (saturation * (1.0f - f)));
            switch ((int) h) {
            case 0: r = (int) (brightness * 255.0f + 0.5f); g = (int) (t * 255.0f + 0.5f); b = (int) (p * 255.0f + 0.5f); break;
            case 1: r = (int) (q * 255.0f + 0.5f); g = (int) (brightness * 255.0f + 0.5f); b = (int) (p * 255.0f + 0.5f); break;
            case 2: r = (int) (p * 255.0f + 0.5f); g = (int) (brightness * 255.0f + 0.5f); b = (int) (t * 255.0f + 0.5f); break;
            case 3: r = (int) (p * 255.0f + 0.5f); g = (int) (q * 255.0f + 0.5f); b = (int) (brightness * 255.0f + 0.5f); break;
            case 4: r = (int) (t * 255.0f + 0.5f); g = (int) (p * 255.0f + 0.5f); b = (int) (brightness * 255.0f + 0.5f); break;
            case 5: r = (int) (brightness * 255.0f + 0.5f); g = (int) (p * 255.0f + 0.5f); b = (int) (q * 255.0f + 0.5f); break;
            }
        }
        return 0xff000000 | (r << 16) | (g << 8) | (b << 0);
    }

    public static void fillGradientHorizontal(GuiGraphics context, int x, int y, int width, int height, int leftColor, int rightColor) {
        float a1 = (leftColor >> 24 & 255) / 255.0F;
        float r1 = (leftColor >> 16 & 255) / 255.0F;
        float g1 = (leftColor >> 8 & 255) / 255.0F;
        float b1 = (leftColor & 255) / 255.0F;

        float a2 = (rightColor >> 24 & 255) / 255.0F;
        float r2 = (rightColor >> 16 & 255) / 255.0F;
        float g2 = (rightColor >> 8 & 255) / 255.0F;
        float b2 = (rightColor & 255) / 255.0F;

        for (int i = 0; i < width; i++) {
            float ratio = (float) i / (float) width;
            int a = (int) ((a1 + (a2 - a1) * ratio) * 255.0F);
            int r = (int) ((r1 + (r2 - r1) * ratio) * 255.0F);
            int g = (int) ((g1 + (g2 - g1) * ratio) * 255.0F);
            int b = (int) ((b1 + (b2 - b1) * ratio) * 255.0F);
            int color = (a << 24) | (r << 16) | (g << 8) | b;
            context.fill(x + i, y, x + i + 1, y + height, color);
        }
    }

    public static void drawHsbBox(GuiGraphics context, int x, int y, int width, int height, float hue) {
        boolean wasSmooth = GL11.glGetBoolean(GL11.GL_POLYGON_SMOOTH);
        if (wasSmooth) {
            GL11.glDisable(GL11.GL_POLYGON_SMOOTH);
        }

        for (int px = 0; px < width; px++) {
            float sat = (float) px / width;
            int colSat = HSBtoRGB(hue, sat, 1.0f);
            context.fillGradient(x + px, y, x + px + 1, y + height, colSat, 0xFF000000);
        }

        if (wasSmooth) {
            GL11.glEnable(GL11.GL_POLYGON_SMOOTH);
        }
    }

    public static void drawHueSlider(GuiGraphics context, int x, int y, int width, int height) {
        int[] colors = {
            0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF, 0xFF0000FF, 0xFFFF00FF, 0xFFFF0000
        };
        float step = width / 6.0f;
        for (int i = 0; i < 6; i++) {
            fillGradientHorizontal(context, x + (int)(i * step), y, (int)step + 1, height, colors[i], colors[i+1]);
        }
    }
    public static void drawRoundedOutline(GuiGraphics context, int x, int y, int width, int height, int radius, int thickness, int color) {
        if (radius <= 0) {
            context.fill(x, y, x + width, y + thickness, color);
            context.fill(x, y + height - thickness, x + width, y + height, color);
            context.fill(x, y + thickness, x + thickness, y + height - thickness, color);
            context.fill(x + width - thickness, y + thickness, x + width, y + height - thickness, color);
            return;
        }

        radius = Math.min(radius, Math.min(width / 2, height / 2));

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        
        float f3 = (float)(color >> 24 & 255) / 255.0F;
        float f = (float)(color >> 16 & 255) / 255.0F;
        float f1 = (float)(color >> 8 & 255) / 255.0F;
        float f2 = (float)(color & 255) / 255.0F;

        Tesselator tesselator = Tesselator.getInstance();
        RenderSystem.setShader(CoreShaders.POSITION_COLOR);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        
        BufferBuilder bufferbuilder = tesselator.begin(VertexFormat.Mode.DEBUG_LINE_STRIP, DefaultVertexFormat.POSITION_COLOR);
        Matrix4f matrix = context.pose().last().pose();

        int pointsPerCorner = 20;

        for (int i = 0; i <= pointsPerCorner; i++) {
            double angle = Math.PI + (Math.PI / 2.0) * (i / (double)pointsPerCorner);
            bufferbuilder.addVertex(matrix, (float)(x + radius + Math.cos(angle) * radius), (float)(y + radius + Math.sin(angle) * radius), 0.0F).setColor(f, f1, f2, f3);
        }
        for (int i = 0; i <= pointsPerCorner; i++) {
            double angle = Math.PI * 1.5 + (Math.PI / 2.0) * (i / (double)pointsPerCorner);
            bufferbuilder.addVertex(matrix, (float)(x + width - radius + Math.cos(angle) * radius), (float)(y + radius + Math.sin(angle) * radius), 0.0F).setColor(f, f1, f2, f3);
        }
        for (int i = 0; i <= pointsPerCorner; i++) {
            double angle = 0 + (Math.PI / 2.0) * (i / (double)pointsPerCorner);
            bufferbuilder.addVertex(matrix, (float)(x + width - radius + Math.cos(angle) * radius), (float)(y + height - radius + Math.sin(angle) * radius), 0.0F).setColor(f, f1, f2, f3);
        }
        for (int i = 0; i <= pointsPerCorner; i++) {
            double angle = Math.PI / 2.0 + (Math.PI / 2.0) * (i / (double)pointsPerCorner);
            bufferbuilder.addVertex(matrix, (float)(x + radius + Math.cos(angle) * radius), (float)(y + height - radius + Math.sin(angle) * radius), 0.0F).setColor(f, f1, f2, f3);
        }
        double startAngle = Math.PI;
        bufferbuilder.addVertex(matrix, (float)(x + radius + Math.cos(startAngle) * radius), (float)(y + radius + Math.sin(startAngle) * radius), 0.0F).setColor(f, f1, f2, f3);

        BufferUploader.drawWithShader(bufferbuilder.buildOrThrow());

        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    public static void enableInversion(boolean enable) {
        if (enable) {
            RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(
                com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE_MINUS_DST_COLOR, 
                com.mojang.blaze3d.platform.GlStateManager.DestFactor.ONE_MINUS_SRC_COLOR, 
                com.mojang.blaze3d.platform.GlStateManager.SourceFactor.ONE, 
                com.mojang.blaze3d.platform.GlStateManager.DestFactor.ZERO
            );
        } else {
            RenderSystem.defaultBlendFunc();
            RenderSystem.disableBlend();
        }
    }
}
