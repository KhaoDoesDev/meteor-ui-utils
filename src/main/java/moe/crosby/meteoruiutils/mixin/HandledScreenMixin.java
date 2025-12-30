package moe.crosby.meteoruiutils.mixin;

import moe.crosby.meteoruiutils.utils.IScreen;
import moe.crosby.meteoruiutils.utils.OverlayContainer;
import moe.crosby.meteoruiutils.utils.ScreenContainer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin extends Screen implements IScreen {
    @Unique private ScreenContainer container;
    private HandledScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void injectConstructor(ScreenHandler handler, PlayerInventory inventory, Text title, CallbackInfo ci) {
        this.container = new OverlayContainer<>(this);
        meteor_ui_utils$setScreenContainer(this.container);
    }

    @Inject(method = "init()V", at = @At("TAIL"))
    private void injectInit(CallbackInfo ci) {
        if (container != null) container.init();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void injectMouseClicked(Click click, boolean doubled, CallbackInfoReturnable<Boolean> cir) {
        if (container == null) return;
        if (container.mouseClicked(click, doubled)) {
            cir.setReturnValue(true);
            cir.cancel();
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void injectMouseReleased(Click click, CallbackInfoReturnable<Boolean> cir) {
        if (container == null) return;
        if (container.mouseReleased(click)) {
            cir.setReturnValue(true);
            cir.cancel();
        }
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (container == null) return;
        container.mouseMoved(mouseX, mouseY);
        super.mouseMoved(mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (container == null) return false;
        if (container.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount)) return true;
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean keyReleased(KeyInput input) {
        if (container == null) return false;
        if (container.keyReleased(input)) return true;
        return super.keyReleased(input);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void injectKeyPressed(KeyInput input, CallbackInfoReturnable<Boolean> cir) {
        if (container == null) return;
        if (container.keyPressed(input)) {
            cir.setReturnValue(true);
            cir.cancel();
        }
    }

    @Override
    public boolean charTyped(CharInput input) {
        if (container == null) return false;
        if (container.charTyped(input)) return true;
        return super.charTyped(input);
    }

    @Override
    public void resize(MinecraftClient client, int width, int height) {
        if (container == null) return;
        container.resize(client, width, height);
        super.resize(client, width, height);
    }

    @Override
    public void removed() {
        if (container == null) return;
        container.removed();
        super.removed();
    }
}
