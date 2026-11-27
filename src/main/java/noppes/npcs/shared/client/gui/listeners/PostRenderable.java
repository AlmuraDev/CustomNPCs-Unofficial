package noppes.npcs.shared.client.gui.listeners;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.neoforged.api.distmarker.Dist;

import javax.annotation.Nonnull;

public interface PostRenderable {

    void postRender(@Nonnull GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks);

}
