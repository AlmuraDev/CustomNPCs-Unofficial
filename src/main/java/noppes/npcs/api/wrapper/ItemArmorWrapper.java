package noppes.npcs.api.wrapper;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.Equippable;
import noppes.npcs.api.constants.ItemType;
import noppes.npcs.api.item.IItemArmor;

/** 26.3 has no armor item class: the equippable component gives the slot and the equipment asset stands in for the material. */
public class ItemArmorWrapper extends ItemStackWrapper implements IItemArmor {

   protected ItemArmorWrapper(ItemStack item) {
      super(item);
   }

   @Override
   public int getType() { return ItemType.ARMOR.get(); }

   @Override
   public int getArmorSlot() {
      Equippable equippable = item.get(DataComponents.EQUIPPABLE);
      return equippable == null ? -1 : equippable.slot().getIndex();
   }

   @Override
   public String getArmorMaterial() {
      Equippable equippable = item.get(DataComponents.EQUIPPABLE);
      return equippable == null ? "" : equippable.assetId().map(key -> key.identifier().getPath()).orElse("");
   }

}
