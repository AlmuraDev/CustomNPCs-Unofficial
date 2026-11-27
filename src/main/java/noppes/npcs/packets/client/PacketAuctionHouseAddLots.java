package noppes.npcs.packets.client;

import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.CustomNpcs;
import noppes.npcs.client.gui.player.GuiNpcAuction;
import noppes.npcs.controllers.AuctionController;
import noppes.npcs.controllers.data.AuctionHouse;
import noppes.npcs.shared.common.PacketBasic;

public class PacketAuctionHouseAddLots extends PacketBasic {

    protected static int channelId;
    protected final int auctionId;
    protected final CompoundTag compound;

    public PacketAuctionHouseAddLots(int auctionIdIn, CompoundTag compoundIn) {
        auctionId = auctionIdIn;
        compound = compoundIn;
    }

    public static void encode(PacketAuctionHouseAddLots msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.auctionId);
        buf.writeNbt(msg.compound);
    }

    public static PacketAuctionHouseAddLots decode(FriendlyByteBuf buf) {
        return new PacketAuctionHouseAddLots(buf.readInt(), buf.readNbt());
    }

    @Override
    public int getChannelId() {
        return channelId;
    }

    protected void handle() { new Client().run(); }

    /** Client-only handling, in its own class so a dedicated server never loads or verifies it (1.20 stripped it with @OnlyIn). */
    private final class Client {
        void run() {
            CustomNpcs.debugData.start("Packets");
            AuctionHouse auction = AuctionController.getInstance().getAuction(auctionId);
            if (auction != null) {
                GuiNpcAuction gui = null;
                if (Minecraft.getInstance().gui.screen() instanceof GuiNpcAuction) { gui = (GuiNpcAuction) Minecraft.getInstance().gui.screen(); }
                ListTag list = compound.getListOrEmpty("Lots");
                for (int i = 0; i < list.size(); i++) {
                    PacketAuctionLotUpdate.Lots.processUpdateAuctionLot(gui, auction, list.getCompoundOrEmpty(i));
                }
            }
            CustomNpcs.debugData.end("Packets");
        }
    }

}