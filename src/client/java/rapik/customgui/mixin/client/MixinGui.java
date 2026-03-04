package rapik.customgui.mixin.client;

import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import rapik.customgui.hud.HudManager;
import rapik.customgui.hud.modules.CrosshairIndicatorModule;
import rapik.customgui.hud.modules.EffectStatusModule;

@Mixin(Gui.class)
public class MixinGui {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
    private void onRenderEffects(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        EffectStatusModule module = HudManager.INSTANCE.getModule(EffectStatusModule.class);
        if (module != null && module.enabled && module.hideDefaultSetting.value) {
            ci.cancel();
        }
    }

    @Inject(method = "renderCrosshair", at = @At("TAIL"))
    private void onRenderCrosshair(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        CrosshairIndicatorModule module = HudManager.INSTANCE.getModule(CrosshairIndicatorModule.class);
        if (module != null && module.enabled) {
                boolean shouldRender = false;
                if (module.alwaysShowSetting.value) {
                    shouldRender = true;
                } else {
                    HitResult target = minecraft.hitResult;
                    if (target != null && target.getType() == HitResult.Type.ENTITY) {
                        Entity entity = ((EntityHitResult) target).getEntity();
                        boolean isPlayer = entity instanceof Player;
                        boolean isMob = !isPlayer && entity != null;

                        if ((isPlayer && module.playersSetting.value) || (isMob && module.mobsSetting.value)) {
                            shouldRender = true;
                        }
                    }
                }

                if (shouldRender) {
                    int guiWidth = minecraft.getWindow().getGuiScaledWidth();
                    int guiHeight = minecraft.getWindow().getGuiScaledHeight();
                    
                    int centerX = (guiWidth - 15) / 2 + 7;
                    int centerY = (guiHeight - 15) / 2 + 7;
                    
                    module.renderIndicator(guiGraphics, centerX, centerY, module.colorSetting.getColor());
                }
        }
    }
}
