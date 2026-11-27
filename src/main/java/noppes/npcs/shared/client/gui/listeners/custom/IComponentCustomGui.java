package noppes.npcs.shared.client.gui.listeners.custom;

import noppes.npcs.api.gui.ICustomGuiComponent;
import noppes.npcs.shared.client.gui.listeners.IComponentGui;

public interface IComponentCustomGui extends IComponentGui {

    void init();

    ICustomGuiComponent component();

    /**
     * 1.20 Renderable.render: custom GUI components check hovering around their drawing here. 26.3 widgets draw
     * through extractRenderState, which can't be overridden; the custom GUI calls this instead.
     */
    default void render(net.minecraft.client.gui.GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
        if (this instanceof net.minecraft.client.gui.components.Renderable renderable) { renderable.extractRenderState(graphics, mouseX, mouseY, partialTicks); }
    }

}
