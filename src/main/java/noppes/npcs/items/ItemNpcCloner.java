package noppes.npcs.items;

import noppes.npcs.NBTTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.api.item.INPCToolItem;
import noppes.npcs.client.NoppesUtil;
import noppes.npcs.client.gui.GuiNpcMobSpawnerAdd;
import noppes.npcs.constants.EnumGuiType;
import noppes.npcs.controllers.ServerCloneController;
import noppes.npcs.controllers.data.PlayerData;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.packets.Packets;
import noppes.npcs.packets.server.SPacketCloneSet;
import noppes.npcs.packets.server.SPacketGuiOpen;
import noppes.npcs.packets.server.SPacketToolMobSpawner;
import noppes.npcs.shared.common.util.LogWriter;
import noppes.npcs.util.Util;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public class ItemNpcCloner extends Item implements INPCToolItem {

   public ItemNpcCloner() {
      super((noppes.npcs.util.Reg.itemProps()).stacksTo(1));
   }

   @Override
   public @Nonnull InteractionResult useOn(UseOnContext context) {
      if (context.getLevel().isClientSide() && context.getPlayer() != null) {
         Player player = context.getPlayer();
         PlayerData data = PlayerData.get(player);
         boolean summon = false;
         ItemStack stackCloner = player.getMainHandItem();
         if (data.overlay.isPressedShift()) {
            CompoundTag nbt = noppes.npcs.util.Compat.getTag(stackCloner);
            if (nbt != null && NBTTags.has(nbt, "Settings", 10)) {
               CompoundTag nbtData = nbt.getCompoundOrEmpty("Settings");
               if (nbtData.getBooleanOr("isServerClone", false)) {
                  Packets.sendServer(new SPacketToolMobSpawner(true, false, context.getClickedPos().above(),
                          nbtData.getStringOr("Name", ""), nbtData.getIntOr("Tab", 0), new CompoundTag()));
               } else {
                  Packets.sendServer(new SPacketToolMobSpawner(false, false,
                       context.getClickedPos().above(), "", -1, nbtData.getCompoundOrEmpty("EntityNBT")));
               }
               summon = true;
            }
         }
         if (!summon) {
            Entity rayTraceEntity = Util.instance.getLookEntity(player, 4.0d, false);
            if (rayTraceEntity instanceof EntityNPCInterface) {
               CompoundTag compound = new CompoundTag();
               if (!noppes.npcs.util.Compat.saveEntity(rayTraceEntity, compound)) { return InteractionResult.FAIL; }
               ServerCloneController.Instance.cleanTags(compound);
               try {
                  Packets.sendServer(new SPacketCloneSet(compound));
                  NoppesUtil.openGUI(player, new GuiNpcMobSpawnerAdd(compound));
               } catch (Exception e) { LogWriter.error("Error send data:", e); }
               return InteractionResult.FAIL;
            }
            Packets.sendServer(new SPacketGuiOpen(EnumGuiType.MobSpawner, context.getClickedPos().above()));
         }
      }
      return InteractionResult.SUCCESS;
   }

   // New from Unofficial (BetaZavr)
   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext tooltipContext, net.minecraft.world.item.component.TooltipDisplay tooltipDisplay, java.util.function.Consumer<Component> tooltipAdder, net.minecraft.world.item.TooltipFlag flagIn) {
      Level worldIn = tooltipContext.level();
      List<Component> list = new java.util.ArrayList<>();
      try {
      list.add(Component.translatable("info.item.cloner"));
      CompoundTag nbt = noppes.npcs.util.Compat.getTag(stack);
      if (nbt == null || !NBTTags.has(nbt, "Settings", 10)) {
         list.add(Component.translatable("info.item.cloner.empty.0"));
         list.add(Component.translatable("info.item.cloner.empty.1"));
      } else {
         list.add(Component.translatable("info.item.cloner.set.0", nbt.getCompoundOrEmpty("Settings").getStringOr("Name", "")));
         list.add(Component.translatable("info.item.cloner.set.1"));
      }
   }
      finally { list.forEach(tooltipAdder); }
   }

   @Override
   public boolean isFoil(@Nonnull ItemStack stack) {
      CompoundTag nbt = noppes.npcs.util.Compat.getTag(stack);
      return super.isFoil(stack) || (nbt != null && NBTTags.has(nbt, "Settings", 10) &&
              !nbt.getCompoundOrEmpty("Settings").getStringOr("Name", "").isEmpty());
   }

}
