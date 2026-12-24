package com.sidezbros.double_hotbar.mixin;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;


import com.sidezbros.double_hotbar.DHModConfig;


@Mixin(Hud.class)
public abstract class HudMixin {

    @Final
    @Shadow
    private static Identifier HOTBAR_SPRITE;

    @Shadow
    protected abstract Player getCameraPlayer();

    @Shadow
    protected abstract void extractSlot(GuiGraphicsExtractor context, int x, int y, Player player, ItemStack stack, int seed);


    @Unique
    private boolean reverseShifted = false;

    @Inject(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal = 0))
    private void extractItemHotbar(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (DHModConfig.INSTANCE.displayDoubleHotbar && !DHModConfig.INSTANCE.disableMod) {
            graphics.blitSprite(GuiPipeline.TEXTURED, HOTBAR_SPRITE, graphics.guiWidth() / 2 - 91, graphics.guiHeight() - 22 - DHModConfig.INSTANCE.shift, 182, 22 - DHModConfig.INSTANCE.renderCrop);
        }

    }

    @Inject(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIII)V", ordinal = 1))
    private void shiftHotbarSelector(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (DHModConfig.INSTANCE.displayDoubleHotbar && DHModConfig.INSTANCE.reverseBars && !DHModConfig.INSTANCE.disableMod) {
            graphics.pose().translate(0, -DHModConfig.INSTANCE.shift);
        }

    }

    @Inject(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 0))
    private void returnHotbarSelector(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (DHModConfig.INSTANCE.displayDoubleHotbar && DHModConfig.INSTANCE.reverseBars && !DHModConfig.INSTANCE.disableMod) {
            graphics.pose().translate(0, DHModConfig.INSTANCE.shift);
        }
    }

    @Inject(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;guiHeight()I", ordinal = 4))
    private void shiftHotbarItems(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (DHModConfig.INSTANCE.displayDoubleHotbar && DHModConfig.INSTANCE.reverseBars && !DHModConfig.INSTANCE.disableMod && !reverseShifted) {
            graphics.pose().translate(0, -DHModConfig.INSTANCE.shift);
            reverseShifted = true;
        }
    }

    @Inject(method = "extractItemHotbar", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;isEmpty()Z", ordinal = 1))
    private void extractItemHotbarItems(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        if (DHModConfig.INSTANCE.displayDoubleHotbar && !DHModConfig.INSTANCE.disableMod) {
            if (DHModConfig.INSTANCE.reverseBars) {
                graphics.pose().translate(0, DHModConfig.INSTANCE.shift);
                reverseShifted = false;
            }
            int m = 1;
            for (int n2 = 0; n2 < 9; ++n2) {
                int o = graphics.guiWidth() / 2 - 90 + n2 * 20 + 2;
                int p = graphics.guiHeight() - 16 - 3 - (DHModConfig.INSTANCE.reverseBars ? 0 : DHModConfig.INSTANCE.shift);
                if (getCameraPlayer() != null) {
                    this.extractSlot(graphics, o, p, getCameraPlayer(), getCameraPlayer().getInventory().getNonEquipmentItems().get(n2 + DHModConfig.INSTANCE.inventoryRow * 9), m++);
                }

            }
        }
    }

    @Inject(method = "extractHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;canHurtPlayer()Z"))
    public void shiftStatusBars(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        this.translateDecorations(graphics, -DHModConfig.INSTANCE.shift);
    }

    // Since 26.4 the item hotbar is drawn after the status bars, so undo the shift while it renders.
    @Inject(method = "extractHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractItemHotbar(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void returnBeforeItemHotbar(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        this.translateDecorations(graphics, DHModConfig.INSTANCE.shift);
    }

    @Inject(method = "extractHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;extractSelectedItemName(Lnet/minecraft/client/gui/GuiGraphicsExtractor;)V"))
    private void shiftSelectedItemName(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        this.translateDecorations(graphics, -DHModConfig.INSTANCE.shift);
    }

    @Inject(method = "extractHotbarAndDecorations", at = @At(value = "TAIL"))
    public void returnStatusBars(GuiGraphicsExtractor graphics, CallbackInfo ci) {
        this.translateDecorations(graphics, DHModConfig.INSTANCE.shift);
    }

    @Unique
    private void translateDecorations(GuiGraphicsExtractor graphics, int offset) {
        if (DHModConfig.INSTANCE.displayDoubleHotbar && !DHModConfig.INSTANCE.disableMod && getCameraPlayer() != null && !getCameraPlayer().isSpectator()) {
            graphics.pose().translate(0, offset);
        }
    }

}
