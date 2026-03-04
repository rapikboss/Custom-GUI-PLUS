package rapik.customgui.hud.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.MobEffectTextureManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.core.Holder;
import rapik.customgui.hud.HudModule;
import rapik.customgui.utils.CustomFont;
import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.ColorSetting;
import rapik.customgui.hud.setting.DoubleSetting;

import java.util.Collection;
import java.util.function.Function;

public class EffectStatusModule extends HudModule {

    private final BooleanSetting backgroundSetting = new BooleanSetting("Background", true);
    private final DoubleSetting opacitySetting = new DoubleSetting("Background Opacity", 128, 0, 255, 1);
    public final BooleanSetting hideDefaultSetting = new BooleanSetting("Hide Default Effects", true);
    public final ColorSetting nameColorSetting = new ColorSetting("Name Color", 0xFFFFFFFF);
    public final ColorSetting durationColorSetting = new ColorSetting("Duration Color", 0xFFAAAAAA);

    public EffectStatusModule() {
        super("Effect Status", 10, 150);
        this.addSetting(backgroundSetting);
        this.addSetting(opacitySetting);
        this.addSetting(hideDefaultSetting);
        this.addSetting(nameColorSetting);
        this.addSetting(durationColorSetting);
    }

    @Override
    public ResourceLocation getIcon() {
        return CustomFont.EFFECT_STATUS_ICON;
    }

    @Override
    public void render(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;

        Collection<MobEffectInstance> effects = mc.player.getActiveEffects();
        if (effects.isEmpty()) {
            this.setDimensions(0, 0);
            return;
        }

        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);

        int yOffset = 0;
        int maxWidth = 0;

        MobEffectTextureManager spriteManager = mc.getMobEffectTextures();

        for (MobEffectInstance effect : effects) {
            MobEffect effectType = effect.getEffect().value();
            
            TextureAtlasSprite sprite = mc.getMobEffectTextures().get(effect.getEffect());
            context.blitSprite(loc -> RenderType.guiTextured(loc), sprite, 0, yOffset, 18, 18);

            String name = Component.translatable(effectType.getDescriptionId()).getString() + getLevelString(effect.getAmplifier());
            int nameWidth = mc.font.width(name);

            String duration = MobEffectUtil.formatDuration(effect, 1.0f, mc.level.tickRateManager().tickrate()).getString();
            int durationWidth = mc.font.width(duration);
            
            int textWidth = Math.max(nameWidth, durationWidth);
            
            if (backgroundSetting.value) {
                int opacity = (int) opacitySetting.getValue();
                context.fill(20, yOffset - 1, 24 + textWidth, yOffset + 19, (opacity << 24));
            }

            context.drawString(mc.font, name, 22, yOffset, nameColorSetting.getColor(), true);
            context.drawString(mc.font, duration, 22, yOffset + 10, durationColorSetting.getColor(), true);

            maxWidth = Math.max(maxWidth, 24 + textWidth);
            yOffset += 24;
        }

        this.setDimensions((int)(maxWidth * this.scale), (int)(yOffset * this.scale));
        context.pose().popPose();
    }

    private String getLevelString(int amplifier) {
        return switch (amplifier) {
            case 0 -> "";
            case 1 -> " II";
            case 2 -> " III";
            case 3 -> " IV";
            case 4 -> " V";
            default -> " " + (amplifier + 1);
        };
    }

    @Override
    public void renderDummy(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        
        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);

        String name = "Strength II";
        String duration = "1:10";
        int nameWidth = mc.font.width(name);
        int durationWidth = mc.font.width(duration);
        int textWidth = Math.max(nameWidth, durationWidth);
        
        if (backgroundSetting.value) {
            int opacity = (int) opacitySetting.getValue();
            context.fill(20, -1, 24 + textWidth, 19, (opacity << 24));
        }
        
        if (mc.player != null) {
            try {
                mc.player.registryAccess().lookupOrThrow(Registries.MOB_EFFECT)
                    .get(ResourceKey.create(Registries.MOB_EFFECT, ResourceLocation.withDefaultNamespace("strength")))
                    .ifPresent(strength -> {
                        TextureAtlasSprite sprite = mc.getMobEffectTextures().get(strength);
                        context.blitSprite(loc -> RenderType.guiTextured(loc), sprite, 0, 0, 18, 18);
                    });
            } catch (Exception ignored) {}
        }
        context.drawString(mc.font, name, 22, 0, nameColorSetting.getColor(), true);
        context.drawString(mc.font, duration, 22, 10, durationColorSetting.getColor(), true);

        this.setDimensions((int)((24 + textWidth) * this.scale), (int)(24 * this.scale));
        context.pose().popPose();
    }
}
