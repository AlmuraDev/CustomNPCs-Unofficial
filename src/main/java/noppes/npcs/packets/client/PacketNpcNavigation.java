package noppes.npcs.packets.client;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.Target;
import noppes.npcs.CustomNpcs;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.shared.common.PacketBasic;

import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;

public class PacketNpcNavigation extends PacketBasic {

    protected static int channelId;
    private final int entityId;
    private final Path path;

    public PacketNpcNavigation(int entityIdIn, Path pathIn) {
        entityId = entityIdIn;
        path = pathIn;
    }

    public static void encode(PacketNpcNavigation msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.entityId);
        buf.writeBoolean(msg.path != null);
        if (msg.path != null) {
            // the route only: 26.3 keeps open/closed sets in debug data that NPC paths don't have
            buf.writeBoolean(msg.path.canReach());
            buf.writeInt(msg.path.getNextNodeIndex());
            buf.writeBlockPos(msg.path.getTarget());
            buf.writeInt(msg.path.getNodeCount());
            for (int i = 0; i < msg.path.getNodeCount(); i++) { Node.DEBUG_STREAM_CODEC.encode(buf, msg.path.getNode(i)); }
        }
    }

    public static PacketNpcNavigation decode(FriendlyByteBuf buf) {
        int id = buf.readInt();
        Path path = null;
        if (buf.readBoolean()) {
            boolean reached = buf.readBoolean();
            int next = buf.readInt();
            BlockPos target = buf.readBlockPos();
            int size = buf.readInt();
            List<Node> nodes = new ArrayList<>();
            for (int i = 0; i < size; i++) { nodes.add(Node.DEBUG_STREAM_CODEC.decode(buf)); }
            path = new Path(nodes, target, reached);
            path.setNextNodeIndex(next);
        }
        return new PacketNpcNavigation(id, path);
    }

    @Override
    public int getChannelId() { return channelId; }

    @Override
    protected void handle() {
        CustomNpcs.debugData.start("Packets");
        Entity entity = player.level().getEntity(entityId);
        if (entity instanceof EntityNPCInterface npc) {
            npc.navigating = path;
            if (path == null) { npc.getNavigation().stop(); }
        }
        CustomNpcs.debugData.end("Packets");
    }

}