package noppes.npcs.containers;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.level.Level;
import noppes.npcs.CustomBlocks;
import noppes.npcs.CustomContainer;
import noppes.npcs.api.handler.data.INpcRecipe;
import noppes.npcs.controllers.RecipeController;
import noppes.npcs.controllers.data.RecipeCarpentry;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The carpentry bench: a 4x4 grid crafting Custom NPCs' anvil recipes. 1.20 built this on the vanilla recipe book
 * menu; 26.3's recipe book can't place these recipes (they match exact stacks), so this matches them itself.
 */
public class ContainerCarpentryBench extends AbstractContainerMenu {

   public static final int RESULT_SLOT = 0;
   public static final int CRAFT_SLOT_START = 1;
   public static final int CRAFT_SLOT_END = CRAFT_SLOT_START + 4 * 4; // 17
   public static final int INV_SLOT_START = CRAFT_SLOT_END; // 17
   public static final int INV_SLOT_END = INV_SLOT_START + 27; // 44
   public static final int USE_ROW_SLOT_START = INV_SLOT_END; // 44
   public static final int USE_ROW_SLOT_END = USE_ROW_SLOT_START + 9; // 53
   private final CraftingContainer craftSlots = new TransientCraftingContainer(this, 4, 4);
   private final ResultContainer resultSlots = new ResultContainer();
   public final boolean active = true;
   private final Player player;
   private final ContainerLevelAccess access;

   public ContainerCarpentryBench(int id, Inventory inv, BlockPos pos) {
      super(CustomContainer.container_carpentrybench, id);
      access = ContainerLevelAccess.create(inv.player.level(), pos);
      player = inv.player;
      addSlot(new CarpentryResultSlot(resultSlots, 0, 140, 41));
      for(int y = 0; y < 4; ++y) {
         for(int x = 0; x < 4; ++x) {
            addSlot(new Slot(craftSlots, x + y * 4, 30 + x * 18, 14 + y * 18));
         }
      }
      for(int y = 0; y < 3; ++y) {
         for(int x = 0; x < 9; ++x) {
            addSlot(new Slot(inv, x + y * 9 + 9, 8 + x * 18, 98 + y * 18));
         }
      }
      for(int x = 0; x < 9; ++x) { addSlot(new Slot(inv, x, 8 + x * 18, 156)); }
   }

   /** The grid as recipes see it. */
   private RecipeCarpentry.IGrid grid() {
      return new RecipeCarpentry.IGrid() {
         public int getWidth() { return craftSlots.getWidth(); }
         public int getHeight() { return craftSlots.getHeight(); }
         public ItemStack getItem(int slot) { return craftSlots.getItem(slot); }
      };
   }

   /** The anvil recipe the grid makes, or null. */
   private @Nullable RecipeCarpentry findRecipe(Player playerIn) {
      for (INpcRecipe npcRecipe : RecipeController.getInstance().getAllAnvilRecipes()) {
         if (npcRecipe instanceof RecipeCarpentry recipe && !recipe.isGlobal() && recipe.matches(grid())
                 && (!(playerIn instanceof ServerPlayer sp) || recipe.availability.isAvailable(sp))) { return recipe; }
      }
      return null;
   }

   protected void slotChangedCraftingGrid(Level level) {
      if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
         RecipeCarpentry recipe = findRecipe(serverPlayer);
         ItemStack itemstack = recipe == null ? ItemStack.EMPTY : recipe.getResultItem();
         if (!itemstack.isItemEnabled(level.enabledFeatures())) { itemstack = ItemStack.EMPTY; }
         resultSlots.setItem(0, itemstack);
         setRemoteSlot(0, itemstack);
         serverPlayer.connection.send(new ClientboundContainerSetSlotPacket(containerId, incrementStateId(), 0, itemstack));
      }
   }

   @Override
   public void slotsChanged(@Nonnull Container container) {
      access.execute((level, blockPos) -> slotChangedCraftingGrid(level));
   }

   @Override
   public void removed(@Nonnull Player playerIn) {
      super.removed(playerIn);
      access.execute((level, blockPos) -> clearContainer(playerIn, craftSlots));
   }

   @Override
   public boolean stillValid(@Nonnull Player playerIn) { return stillValid(access, playerIn, CustomBlocks.carpenty); }

   @Override
   public @Nonnull ItemStack quickMoveStack(@Nonnull Player playerIn, int slotIn) {
      ItemStack itemstack = ItemStack.EMPTY;
      Slot slot = slots.get(slotIn);
      if (slot.hasItem()) {
         ItemStack itemstack1 = slot.getItem();
         itemstack = itemstack1.copy();
         if (slotIn == RESULT_SLOT) {
            access.execute((level, blockPos) -> itemstack1.getItem().onCraftedBy(itemstack1, playerIn));
            if (!moveItemStackTo(itemstack1, INV_SLOT_START, USE_ROW_SLOT_END, true)) { return ItemStack.EMPTY; }
            slot.onQuickCraft(itemstack1, itemstack);
         }
         else if (slotIn >= INV_SLOT_START && slotIn < USE_ROW_SLOT_END) {
            if (!moveItemStackTo(itemstack1, CRAFT_SLOT_START, CRAFT_SLOT_END, false)) {
               if (slotIn < USE_ROW_SLOT_START) {
                  if (!moveItemStackTo(itemstack1, USE_ROW_SLOT_START, USE_ROW_SLOT_END, false)) { return ItemStack.EMPTY; }
               }
               else if (!moveItemStackTo(itemstack1, INV_SLOT_START, USE_ROW_SLOT_START, false)) { return ItemStack.EMPTY; }
            }
         }
         else if (!moveItemStackTo(itemstack1, INV_SLOT_START, USE_ROW_SLOT_END, false)) { return ItemStack.EMPTY; }
         if (itemstack1.isEmpty()) { slot.setByPlayer(ItemStack.EMPTY); }
         else { slot.setChanged(); }
         if (itemstack1.getCount() == itemstack.getCount()) { return ItemStack.EMPTY; }
         slot.onTake(playerIn, itemstack1);
         if (slotIn == RESULT_SLOT) { playerIn.drop(itemstack1, false, net.minecraft.util.Prediction.SERVER_ONLY); }
      }
      return itemstack;
   }

   @Override
   public boolean canTakeItemForPickAll(@Nonnull ItemStack stack, Slot slotIn) {
      return slotIn.container != resultSlots && super.canTakeItemForPickAll(stack, slotIn);
   }

   /** Taking the result uses one of each grid stack and leaves their crafting remainders, as vanilla crafting does. */
   private class CarpentryResultSlot extends Slot {

      CarpentryResultSlot(Container container, int slot, int x, int y) { super(container, slot, x, y); }

      @Override
      public boolean mayPlace(@Nonnull ItemStack stack) { return false; }

      @Override
      public void onTake(@Nonnull Player playerIn, @Nonnull ItemStack stack) {
         stack.onCraftedBy(playerIn, stack.getCount());
         for (int i = 0; i < craftSlots.getContainerSize(); i++) {
            ItemStack inGrid = craftSlots.getItem(i);
            if (inGrid.isEmpty()) { continue; }
            ItemStackTemplate remainder = inGrid.getItem().getCraftingRemainder();
            craftSlots.removeItem(i, 1);
            if (remainder != null) {
               ItemStack left = remainder.create();
               if (craftSlots.getItem(i).isEmpty()) { craftSlots.setItem(i, left); }
               else if (!playerIn.getInventory().add(left)) { playerIn.drop(left, false, net.minecraft.util.Prediction.SERVER_ONLY); }
            }
         }
         slotsChanged(craftSlots);
      }

   }

}
