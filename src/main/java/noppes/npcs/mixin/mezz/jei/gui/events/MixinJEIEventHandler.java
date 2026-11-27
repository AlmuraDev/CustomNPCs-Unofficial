package noppes.npcs.mixin.mezz.jei.gui.events;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import noppes.npcs.client.gui.custom.GuiCustom;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = {"mezz.jei.gui.events.GuiEventHandler"}, priority = 498, remap = false)
public class MixinJEIEventHandler {

    // JEI 26.3 draws its overlays from drawForScreenBackground/drawForScreenForeground; custom GUIs hide them
    @Inject(method = {"drawForScreenBackground"}, at = {@At("HEAD")}, remap = false, cancellable = true, require = 0)
    public void npcs$background(Screen screen, GuiGraphicsExtractor guiGraphics, CallbackInfo ci) {
        if (screen instanceof GuiCustom) { ci.cancel(); }
    }

    @Inject(method = {"drawForScreenForeground"}, at = {@At("HEAD")}, remap = false, cancellable = true, require = 0)
    public void npcs$foreground(Screen screen, GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, CallbackInfo ci) {
        if (screen instanceof GuiCustom) { ci.cancel(); }
    }

}
