package noppes.npcs.items;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.CustomItems;
import noppes.npcs.CustomNpcs;
import noppes.npcs.CustomNpcsPermissions;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.api.constants.RoleType;
import noppes.npcs.controllers.ServerCloneController;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.roles.RoleCompanion;
import noppes.npcs.roles.RoleFollower;
import noppes.npcs.shared.common.CommonUtil;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.List;

public class ItemSoulstoneEmpty extends Item {

   public ItemSoulstoneEmpty() { super((noppes.npcs.util.Reg.itemProps()).stacksTo(64)); }

   public void store(LivingEntity entity, ItemStack stack, ServerPlayer player) {
      if (hasPermission(entity, player) && !(entity instanceof Player)) {
         ItemStack stone = new ItemStack(CustomItems.soulstoneFull);
         CompoundTag compound = new CompoundTag();
         if (noppes.npcs.util.Compat.saveEntity(entity, compound)) {
            ServerCloneController.Instance.cleanTags(compound);
            noppes.npcs.util.Compat.updateTag(stone, t -> t.put("Entity", compound));
            String name = entity.getEncodeId();
            if (name == null) { name = "generic"; }
            noppes.npcs.util.Compat.updateTag(stone, t -> t.put("Name", StringTag.valueOf(entity.getEncodeId() == null ? "generic" : entity.getEncodeId())));
            if (entity instanceof EntityNPCInterface npc) {
               noppes.npcs.util.Compat.updateTag(stone, t -> t.put("DisplayName", StringTag.valueOf(noppes.npcs.util.Compat.componentToJson(entity.getName()))));
               if (npc.role.getEnumType() == RoleType.COMPANION) {
                  RoleCompanion role = (RoleCompanion) npc.role;
                  noppes.npcs.util.Compat.updateTag(stone, t -> t.put("ExtraText", StringTag.valueOf("companion.stage,: ," + role.stage.name)));
               }
            }
            else if (entity.hasCustomName() && entity.getCustomName() != null) {
               noppes.npcs.util.Compat.updateTag(stone, t -> t.put("DisplayName", StringTag.valueOf(noppes.npcs.util.Compat.componentToJson(entity.getCustomName()))));
            }
            NoppesUtilServer.givePlayerItem(player, player, stone);
            if (!player.isCreative()) {
               stack.split(1);
               if (stack.getCount() <= 0) { player.getInventory().removeItem(stack); }
            }
            entity.discard();
         }
      }
   }

   public boolean hasPermission(LivingEntity entity, ServerPlayer player) {
      if (player == null ||
              (CustomNpcs.OpsOnly && !CommonUtil.isOp(player)) ||
              !CustomNpcsPermissions.hasPermission(player, CustomNpcsPermissions.SOULSTONE_ALL)) {
         if (player != null) {
            player.sendSystemMessage(Component.translatable("availability.permission"));
         }
         return false;
      }

      if (entity instanceof EntityNPCInterface npc) {
         if (npc.role instanceof RoleCompanion role && role.getOwner() == player) { return true; }
         else if (npc.role instanceof RoleFollower role && role.getOwner() == player) { return !role.refuseSoulStone; }
         return CustomNpcs.SoulStoneNPCs;
      }
      return entity instanceof Animal && CustomNpcs.SoulStoneAnimals;
   }

   // New from Unofficial (BetaZavr)
   @Override
   public void appendHoverText(ItemStack stack, Item.TooltipContext tooltipContext, net.minecraft.world.item.component.TooltipDisplay tooltipDisplay, java.util.function.Consumer<Component> tooltipAdder, net.minecraft.world.item.TooltipFlag flagIn) {
      Level worldIn = tooltipContext.level();
      List<Component> list = new java.util.ArrayList<>();
      try {
      list.add(Component.translatable("info.item.soulstone.0"));
   }
      finally { list.forEach(tooltipAdder); }
   }

}
