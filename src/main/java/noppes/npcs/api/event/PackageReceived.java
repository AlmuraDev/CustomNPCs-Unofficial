package noppes.npcs.api.event;

import net.neoforged.bus.api.ICancellableEvent;

import net.minecraft.network.PacketListener;
import net.minecraft.network.protocol.Packet;
import noppes.npcs.api.interfaces.EventName;
import noppes.npcs.constants.EnumScriptType;

@EventName(EnumScriptType.PACKAGE_RECEIVED)
public class PackageReceived extends CustomNPCsEvent implements ICancellableEvent {

    public final Packet<PacketListener> message;

    public PackageReceived(Packet<PacketListener> msg) {
        super();
        message = msg;
    }

}
