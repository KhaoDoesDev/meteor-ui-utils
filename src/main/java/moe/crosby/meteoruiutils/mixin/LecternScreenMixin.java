package moe.crosby.meteoruiutils.mixin;

import moe.crosby.meteoruiutils.utils.IScreen;
import moe.crosby.meteoruiutils.utils.OverlayContainer;
import moe.crosby.meteoruiutils.utils.ScreenContainer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.ingame.BookScreen;
import net.minecraft.client.gui.screen.ingame.LecternScreen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.LecternScreenHandler;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(LecternScreen.class)
public abstract class LecternScreenMixin extends BookScreen implements IScreen {
    @Unique private ScreenContainer container;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void injectConstructor(LecternScreenHandler handler, PlayerInventory inventory, Text title, CallbackInfo ci) {
        this.container = new OverlayContainer<>(this);
        meteor_ui_utils$setScreenContainer(this.container);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void injectInit(CallbackInfo ci) {
        if (container != null) container.init();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (container == null) return false;
        if (container.mouseClicked(click, doubled)) return true;
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (container == null) return false;
        if (container.mouseReleased(click)) return true;
        return super.mouseReleased(click);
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

    @Override
    public boolean keyPressed(KeyInput input) {
        if (container == null) return false;
        if (container.keyPressed(input)) return true;
        return super.keyPressed(input);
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
