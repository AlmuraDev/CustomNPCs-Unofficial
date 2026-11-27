package noppes.npcs.config;

import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import noppes.npcs.CustomNpcs;
import noppes.npcs.client.gui.config.CustomNpcsConfigGui;

/** The mod list's config button (client only: registered by the client proxy). */
public class CustomNpcsGuiFactory {

    public static final IConfigScreenFactory FACTORY = (container, parentScreen) ->
            new CustomNpcsConfigGui(parentScreen, CustomNpcs.Config.getChildElements(), CustomNpcs.MODNAME);

}
