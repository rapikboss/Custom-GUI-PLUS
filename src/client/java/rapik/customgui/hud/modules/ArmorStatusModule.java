package rapik.customgui.hud.modules;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.resources.ResourceLocation;
import rapik.customgui.hud.HudModule;
import rapik.customgui.hud.setting.BooleanSetting;
import rapik.customgui.hud.setting.DoubleSetting;
import rapik.customgui.hud.setting.ModeSetting;
import rapik.customgui.utils.CustomFont;

import java.util.ArrayList;
import java.util.List;

public class ArmorStatusModule extends HudModule {

    private final ModeSetting orientation = new ModeSetting("Orientation", "Vertical", "Vertical", "Horizontal");
    private final BooleanSetting showMainhand = new BooleanSetting("Show Mainhand", true);
    private final BooleanSetting showOffhand = new BooleanSetting("Show Offhand", false);
    private final BooleanSetting showDurability = new BooleanSetting("Show Durability", true);
    private final BooleanSetting backgroundSetting = new BooleanSetting("Background", true);
    private final DoubleSetting opacitySetting = new DoubleSetting("Background Opacity", 128, 0, 255, 1);

    public ArmorStatusModule() {
        super("Armor Status", 10, 200);
        this.addSetting(orientation);
        this.addSetting(showMainhand);
        this.addSetting(showOffhand);
        this.addSetting(showDurability);
        this.addSetting(backgroundSetting);
        this.addSetting(opacitySetting);
    }

    @Override
    public ResourceLocation getIcon() {
        return CustomFont.ARMOR_STATUS_ICON;
    }

    @Override
    public void render(GuiGraphics context, float tickDelta) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        List<ItemStack> itemsToRender = new ArrayList<>();
        
        for (int i = 3; i >= 0; i--) {
            ItemStack stack = mc.player.getInventory().armor.get(i);
            if (!stack.isEmpty()) itemsToRender.add(stack);
        }
        
        if (showMainhand.value) {
            ItemStack main = mc.player.getMainHandItem();
            if (!main.isEmpty()) itemsToRender.add(main);
        }
        if (showOffhand.value) {
            ItemStack off = mc.player.getOffhandItem();
            if (!off.isEmpty()) itemsToRender.add(off);
        }

        if (itemsToRender.isEmpty()) {
            this.setDimensions(0, 0);
            return;
        }

        renderItems(context, itemsToRender);
    }

    @Override
    public void renderDummy(GuiGraphics context, float tickDelta) {
        List<ItemStack> items = new ArrayList<>();
        items.add(new ItemStack(Items.NETHERITE_HELMET));
        items.add(new ItemStack(Items.NETHERITE_CHESTPLATE));
        items.add(new ItemStack(Items.NETHERITE_LEGGINGS));
        items.add(new ItemStack(Items.NETHERITE_BOOTS));
        if (showMainhand.value) items.add(new ItemStack(Items.NETHERITE_SWORD));
        if (showOffhand.value) items.add(new ItemStack(Items.TOTEM_OF_UNDYING));

        renderItems(context, items);
    }

    private void renderItems(GuiGraphics context, List<ItemStack> items) {
        if (items.isEmpty()) return;
        
        Minecraft mc = Minecraft.getInstance();
        context.pose().pushPose();
        context.pose().translate(this.x, this.y, 0);
        context.pose().scale(this.scale, this.scale, 1.0f);

        boolean isVertical = orientation.getMode().equals("Vertical");
        int itemSize = 16;
        int gap = isVertical ? 4 : 12; 
        
        int maxDurWidth = 0;
        if (showDurability.value) {
            for (ItemStack stack : items) {
                if (stack.isDamageableItem()) {
                    String dur = String.valueOf(stack.getMaxDamage() - stack.getDamageValue());
                    maxDurWidth = Math.max(maxDurWidth, mc.font.width(dur));
                }
            }
        }

        int totalWidth = isVertical ? (itemSize + (showDurability.value && maxDurWidth > 0 ? maxDurWidth + 4 : 0)) : (items.size() * (itemSize + gap) - gap);
        int totalHeight = isVertical ? (items.size() * (itemSize + 4) - 4) : (itemSize + (showDurability.value ? mc.font.lineHeight + 2 : 0));
        
        if (backgroundSetting.value) {
            int opacity = (int) opacitySetting.getValue();
            context.fill(-2, -2, totalWidth + 2, totalHeight + 2, (opacity << 24));
        }

        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            int ix = isVertical ? 0 : i * (itemSize + gap);
            int iy = isVertical ? i * (itemSize + gap) : 0;

            context.renderItem(stack, ix, iy);
            
            if (showDurability.value && stack.isDamageableItem()) {
                String dur = String.valueOf(stack.getMaxDamage() - stack.getDamageValue());
                int tx, ty;
                
                if (isVertical) {
                    tx = ix + itemSize + 2;
                    ty = iy + (itemSize - mc.font.lineHeight) / 2 + 1;
                } else {
                    tx = ix + (itemSize - mc.font.width(dur)) / 2;
                    ty = iy + itemSize + 1;
                }
                context.drawString(mc.font, dur, tx, ty, 0xFFFFFFFF, true);
            } 
            else if (stack.getCount() > 1) {
                String countText = String.valueOf(stack.getCount());
                int tx, ty;
                
                if (isVertical) {
                    tx = ix + itemSize + 2;
                    ty = iy + (itemSize - mc.font.lineHeight) / 2 + 1;
                } else {
                    tx = ix + (itemSize - mc.font.width(countText)) / 2;
                    ty = iy + itemSize + 1;
                }
                context.drawString(mc.font, countText, tx, ty, 0xFFFFFFFF, true);
            }
        }

        this.setDimensions((int)((totalWidth + 4) * this.scale), (int)((totalHeight + 4) * this.scale));
        context.pose().popPose();
    }
}
