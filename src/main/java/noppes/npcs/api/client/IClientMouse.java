package noppes.npcs.api.client;

import net.neoforged.api.distmarker.Dist;
import noppes.npcs.api.interfaces.ParamName;

public interface IClientMouse {

    int getX();

    int getY();

    boolean isLeftPressed();

    boolean isRightPressed();

    boolean isPressed(@ParamName("buttonId") int buttonId);

}

