package noppes.npcs.controllers.data;

import java.util.*;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import noppes.npcs.CustomNpcs;
import noppes.npcs.NBTTags;
import noppes.npcs.NoppesUtilPlayer;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.api.INbt;
import noppes.npcs.api.NpcAPI;
import noppes.npcs.api.handler.data.IAvailability;
import noppes.npcs.api.handler.data.INpcRecipe;
import noppes.npcs.api.item.IItemStack;
import noppes.npcs.api.wrapper.ItemStackWrapper;
import noppes.npcs.api.wrapper.NBTWrapper;
import noppes.npcs.api.wrapper.gui.WrapperRecipe;
import noppes.npcs.controllers.RecipeController;
import noppes.npcs.util.CustomRecipeMatcher;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class RecipeCarpentry implements CraftingRecipe, INpcRecipe {

   static int MAX_WIDTH = 4;
   static int MAX_HEIGHT = 4;

   /** Never read from data packs: Custom NPCs keeps its recipes in recipes.dat, so the codecs carry its own NBT. */
   public static final RecipeSerializer<RecipeCarpentry> CARPENTRY_RECIPE = new RecipeSerializer<>(
           CompoundTag.CODEC.fieldOf("customnpcs").xmap(RecipeCarpentry::create, RecipeCarpentry::saveTo),
           net.minecraft.network.codec.ByteBufCodecs.COMPOUND_TAG.map(RecipeCarpentry::create, RecipeCarpentry::saveTo).cast());
   public final Availability availability = new Availability();
   public boolean isGlobal;
   public boolean ignoreDamage = false;
   public boolean ignoreNBT = false;
   public String name;

   // New from Unofficial (BetaZavr)
   /** Each slot's accepted stacks (an empty array is an empty slot). */
   protected @Nonnull NonNullList<ItemStack[]> ingredients;
   protected @Nonnull ItemStack result;
   protected @Nonnull Identifier id;
   protected @Nonnull String group;
   protected int width;
   protected int height;
   protected boolean isShaped;
   protected boolean isKnown = false;
   protected boolean showInRecipeBook = true;

   public RecipeCarpentry(@Nonnull Identifier idIn, @Nonnull String groupIn, int widthIn, int heightIn, boolean isGlobalIn, boolean isShapedIn, @Nonnull NonNullList<ItemStack[]> recipeItemsIn, @Nonnull ItemStack resultIn) {
      id = idIn;
      group = groupIn;
      width = widthIn;
      height = heightIn;
      ingredients = recipeItemsIn;
      if (ingredients.isEmpty()) {
         ingredients = NonNullList.create();
         ingredients.add(new ItemStack[] { new ItemStack(Blocks.COBBLESTONE) });
      }
      result = resultIn;
      if (result.isEmpty()) { result = new ItemStack(Blocks.COBBLESTONE); }

      name = idIn.getPath();
      isShaped = isShapedIn;
      isGlobal = isGlobalIn;
   }

   public static RecipeCarpentry create(CompoundTag compound) {
      RecipeCarpentry recipe = new RecipeCarpentry(Identifier.fromNamespaceAndPath(CustomNpcs.MODID, ""), "", 0, 0, true, true, NonNullList.create(), ItemStack.EMPTY);
      recipe.loadFrom(compound);
      return recipe;
   }

   public static RecipeCarpentry createRecipe(@Nonnull Identifier location, String group, boolean isGlobal, boolean isShaped, ItemStack result, Object... objects) {
      StringBuilder lineData = new StringBuilder();
      int size = 0;
      int width = 0;
      int height = 0;
      if (objects[size] instanceof String[]) {
         for (String line : (String[]) objects[size++]) {
            ++height;
            width = line.length();
            lineData.append(line);
         }
      }
      else {
         while(objects[size] instanceof String) {
            String line = (String) objects[size++];
            ++height;
            width = line.length();
            lineData.append(line);
         }
      }
      HashMap<Character, ItemStack> mapData;
      for(mapData = new HashMap<>(); size < objects.length; size += 2) {
         Character character = (Character) objects[size];
         ItemStack stack = ItemStack.EMPTY;
         if (objects[size + 1] instanceof Item item) { stack = new ItemStack(item); }
         else if (objects[size + 1] instanceof Block block) { stack = new ItemStack(block, 1); }
         else if (objects[size + 1] instanceof ItemStack stackIn) { stack = stackIn; }
         mapData.put(character, stack);
      }
      NonNullList<ItemStack[]> ingredients = NonNullList.create();
      for(int slotId = 0; slotId < width * height; ++slotId) {
         char c = lineData.charAt(slotId);
         if (mapData.containsKey(c)) {
            ingredients.add(slotId, new ItemStack[] { mapData.get(c).copy() });
         } else {
            ingredients.add(slotId, new ItemStack[0]);
         }
      }
      return new RecipeCarpentry(location, group, width, height, isGlobal, isShaped, ingredients, result);
   }

   /** The 26.3 crafting input as the grid 1.20 matched against (CraftingInput is trimmed to its filled area). */
   @Override
   public boolean matches(@Nonnull CraftingInput input, @Nullable Level world) { return matches(new Grid(input)); }

   /** A crafting grid: width, height and slot contents. */
   public interface IGrid {
      int getWidth();
      int getHeight();
      ItemStack getItem(int slot);
      default int getContainerSize() { return getWidth() * getHeight(); }
   }

   private record Grid(CraftingInput input) implements IGrid {
      public int getWidth() { return input.width(); }
      public int getHeight() { return input.height(); }
      public ItemStack getItem(int slot) { return input.getItem(slot); }
   }

   public boolean matches(@Nonnull IGrid inventoryCrafting) {
      if (isShaped) {
         int gridWidth = inventoryCrafting.getWidth();
         int gridHeight = inventoryCrafting.getHeight();
         for(int x = 0; x <= gridWidth - width; ++x) {
            for(int y = 0; y <= gridHeight - height; ++y) {
               if (checkMatch(inventoryCrafting, x, y, true)) { return true; }
               if (checkMatch(inventoryCrafting, x, y, false)) { return true; }
            }
         }
         return false;
      }
      List<ItemStack> inputs = new ArrayList<>();
      for(int slotId = 0; slotId < inventoryCrafting.getContainerSize(); ++slotId) {
         ItemStack stackInGrid = inventoryCrafting.getItem(slotId);
         if (!stackInGrid.isEmpty()) {
            inputs.add(stackInGrid);
         }
      }
      return CustomRecipeMatcher.findMatches(inputs, ingredients.stream().filter(ing -> ing.length > 0).toList(),
              ignoreDamage, ignoreNBT) != null;
   }

   @Override
   public @Nonnull ItemStack assemble(@Nonnull CraftingInput input) { return result.copy(); }

   public boolean canCraftInDimensions(int widthIn, int heightIn) {
      if (isShaped) { return widthIn >= width && heightIn >= height; }
      return widthIn * heightIn >= ingredients.stream().filter(ing -> ing.length > 0).toList().size();
   }

   public @Nonnull ItemStack getResultItem() {
      return result.isEmpty() ? ItemStack.EMPTY : result.copy();
   }

   @Override
   public boolean showNotification() { return showInRecipeBook; }

   @Override
   public @Nonnull String group() { return group; }

   /** Not placed by the recipe book: Custom NPCs matches stacks (counts, damage, data) that 26.3 ingredients can't express. */
   @Override
   public @Nonnull PlacementInfo placementInfo() { return PlacementInfo.NOT_PLACEABLE; }

   @Override
   public String getName() { return name; }

   @Override
   public IItemStack getResult() { return Objects.requireNonNull(NpcAPI.Instance()).getIItemStack(getResultItem()); }

   @Override
   public boolean isGlobal() { return isGlobal; }

   @Override
   public void setIsGlobal(boolean isGlobalIn) {
      if (isGlobal != isGlobalIn && CustomNpcs.Server != null) {
         isGlobal = isGlobalIn;
         RecipeController.getInstance().updateToAll();
      }
   }

   @Override
   public boolean getIgnoreNBT() { return ignoreNBT; }

   @Override
   public void setIgnoreNBT(boolean ignoreNBTIn) {
      if (ignoreNBT != ignoreNBTIn && CustomNpcs.Server != null) {
         ignoreNBT = ignoreNBTIn;
         RecipeController.getInstance().updateToAll();
      }
   }

   @Override
   public boolean getIgnoreDamage() { return ignoreDamage; }

   @Override
   public void setIgnoreDamage(boolean ignoreDamageIn) {
      if (ignoreDamage != ignoreDamageIn && CustomNpcs.Server != null) {
         ignoreDamage = ignoreDamageIn;
         RecipeController.getInstance().updateToAll();
      }
   }

   @Override
   public int getWidth() { return width; }

   @Override
   public int getHeight() { return height; }

   @Override
   public void save() {
      if (CustomNpcs.Server != null) { RecipeController.getInstance().addAndSaveRecipe(this); }
   }

   @Override
   public void delete() {
      if (CustomNpcs.Server != null) { RecipeController.getInstance().delete(id); }
   }

   @Override
   public boolean isKnown() { return isKnown; }

   @Override
   public void setIsKnown(boolean isKnownIn) {
      if (isKnown != isKnownIn && CustomNpcs.Server != null) {
         isKnown = isKnownIn;
         RecipeController.getInstance().updateToAll();
      }
   }

   @Override
   public boolean showInRecipeBook() { return showInRecipeBook; }

   @Override
   public void setShowInRecipeBook(boolean showInRecipeBookIn) {
      if (showInRecipeBook != showInRecipeBookIn && CustomNpcs.Server != null) {
         showInRecipeBook = showInRecipeBookIn;
         RecipeController.getInstance().updateToAll();
      }
   }

   @Override
   public IAvailability getAvailability() { return availability; }

   @Override
   public IItemStack[][] getRecipe() {
      IItemStack[][] array = new IItemStack[ingredients.size()][];
      for (int i = 0; i < ingredients.size(); i++) {
         if (ingredients.get(i).length > 0) {
            ItemStack[] items = ingredients.get(i);
            array[i] = new IItemStack[items.length];
            for (int j = 0; j < items.length; j++) {
               array[i][j] = Objects.requireNonNull(NpcAPI.Instance()).getIItemStack(items[j]);
            }
         }
         else { array[i] = new IItemStack[0]; }
      }
      return array;
   }

   @Override
   public boolean isSpecial() { return !showInRecipeBook; }

   public @Nonnull Identifier getId() { return id; }

   @Override
   public @Nonnull Identifier getMCId() { return id; }

   @Override
   public INbt getNbt() { return new NBTWrapper(saveTo()); }

   @Override
   public String getNpcGroup() { return getGroup(); }

   @Override
   public void setNbt(INbt nbt) {
      if (nbt != null && CustomNpcs.Server != null) {
         loadFrom(nbt.getMCNBT());
         RecipeController.getInstance().updateToAll();
      }
   }

   @Override
   public boolean isRecipeItemsEmpty() {
      for (ItemStack[] ingredient : ingredients) {
         for (ItemStack stack : ingredient) {
            if (!stack.isEmpty()) { return false; }
         }
      }
      return true;
   }

   @Override
   public @Nonnull RecipeSerializer<? extends CraftingRecipe> getSerializer() { return CARPENTRY_RECIPE; }

   /** Each slot's accepted stacks. */
   public @Nonnull NonNullList<ItemStack[]> getIngredients() { return ingredients; }

   @Override
   public @Nonnull RecipeType<CraftingRecipe> getType() { return RecipeType.CRAFTING; }

   @Override
   public @Nonnull CraftingBookCategory category() { return CraftingBookCategory.MISC; }

   public @Nonnull String getGroup() { return group; }

   @Override
   public boolean isShaped() { return isShaped; }

   @Override
   public void setIsShaped(boolean isShapedIn) {
      if (isShaped != isShapedIn && CustomNpcs.Server != null) {
         isShaped = isShapedIn;
         RecipeController.getInstance().updateToAll();
      }
   }

   @Override
   public void setResult(IItemStack newResult) {
      ItemStack resultIn = newResult == null ? ItemStack.EMPTY : newResult.getMCItemStack();
      if (!NoppesUtilPlayer.compareItems(result, resultIn, ignoreDamage, ignoreNBT) && CustomNpcs.Server != null) {
         result = resultIn;
         RecipeController.getInstance().updateToAll();
      }
   }

   public CompoundTag saveTo() {
      CompoundTag compound = new CompoundTag();
      compound.putString("Id", id.toString());
      compound.putString("Group", group);
      compound.putInt("Width", width);
      compound.putInt("Height", height);
      compound.put("Materials", NBTTags.nbtIngredientList(ingredients));
      compound.put("Item", noppes.npcs.util.Compat.saveStack(result));
      compound.put("Availability", availability.save(new CompoundTag()));
      compound.putBoolean("IgnoreDamage", ignoreDamage);
      compound.putBoolean("IgnoreNBT", ignoreNBT);
      compound.putBoolean("Global", isGlobal);
      compound.putBoolean("IsKnown", isKnown);
      compound.putBoolean("IsShaped", isShaped);
      compound.putBoolean("ShowInRecipeBook", showInRecipeBook);
      compound.putString("Name", name);
      return compound;
   }

   public void loadFrom(CompoundTag compound) {
      if (NBTTags.has(compound, "ID", 8)) { id = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, NoppesUtilServer.validPath(compound.getStringOr("ID", ""))); }
      else { id = Identifier.parse(NoppesUtilServer.validLocation(compound.getStringOr("Id", ""))); }
      group = compound.getStringOr("Group", "");
      width = compound.getIntOr("Width", 0);
      height = compound.getIntOr("Height", 0);
      ingredients = NBTTags.getIngredientList(compound.getListOrEmpty("Materials"));
      if (ingredients.isEmpty()) {
         ingredients = NonNullList.create();
         ingredients.add(new ItemStack[] { new ItemStack(Blocks.COBBLESTONE) });
      }
      result = NBTTags.has(compound, "Item", 10) ? noppes.npcs.util.Compat.loadStack(compound.getCompoundOrEmpty("Item")) : ItemStack.EMPTY;
      if (result.isEmpty()) { result = new ItemStack(Blocks.COBBLESTONE); }
      availability.load(compound.getCompoundOrEmpty("Availability"));

      ignoreDamage = compound.getBooleanOr("IgnoreDamage", false);
      ignoreNBT = compound.getBooleanOr("IgnoreNBT", false);
      isGlobal = compound.getBooleanOr("Global", false);
      isKnown = compound.getBooleanOr("IsKnown", false);
      isShaped = compound.getBooleanOr("IsShaped", false);
      showInRecipeBook = compound.getBooleanOr("ShowInRecipeBook", false);
      name = compound.getStringOr("Name", "");
   }

   private boolean checkMatch(IGrid inventoryCrafting, int x, int y, boolean isRevers) {
      int gridWidth = inventoryCrafting.getWidth();
      int gridHeight = inventoryCrafting.getHeight();
      for(int i = 0; i < gridWidth; ++i) {
         for(int j = 0; j < gridHeight; ++j) {
            int u = i - x;
            int v = j - y;
            ItemStack[] ingredient = new ItemStack[0];
            if (u >= 0 && v >= 0 && u < width && v < height) {
               int index = isRevers ? width - u - 1 + v * width : u + v * width;
               if (index < ingredients.size()) { ingredient = ingredients.get(index); }
            }
            ItemStack stackInGrid = inventoryCrafting.getItem(i + j * inventoryCrafting.getWidth());
            if (ingredient.length != 0) {
               if (stackInGrid.isEmpty()) { return false; }
               ItemStack[] items = ingredient;
               boolean found = false;
               for (int k = 0; k < items.length; k++) {
                  if (NoppesUtilPlayer.compareItems(items[0], stackInGrid, ignoreDamage, ignoreNBT) &&
                          items[0].getCount() <= stackInGrid.getCount()) {
                     found = true;
                     break;
                  }
               }
               if (!found) { return false; }
            }
            else if (!stackInGrid.isEmpty()) { return false; }
         }
      }
      return true;
   }

   @Override
   public boolean isValid() {
      return !name.isEmpty() && !getResult().isEmpty() && !isRecipeItemsEmpty();
   }

   @Override
   public WrapperRecipe getWrapperRecipe() {
      WrapperRecipe wrapper = new WrapperRecipe();
      wrapper.parent = this;
      wrapper.isShaped = isShaped;
      wrapper.isGlobal = isGlobal;
      wrapper.isKnown = isKnown;
      wrapper.ignoreDamage = ignoreDamage;
      wrapper.ignoreNBT = ignoreNBT;
      wrapper.id = id;
      wrapper.width = width;
      wrapper.height = height;
      wrapper.group = Component.literal(getGroup());
      wrapper.product = result.copy();
      wrapper.availability = availability;

      wrapper.ingredients.clear();
      int size = isGlobal ? 3 : 4;
      for (int slotId = 0; slotId < size * size; slotId++) {
         int x = slotId % size;
         int y = (int) Math.floor((double) slotId / (double) size);
         if (isShaped) {
            if (x < width && y < height) {
               int ingredient = x + y * width;
               if (ingredient < ingredients.size()) { wrapper.ingredients.put(slotId, ingredients.get(ingredient)); }
               else { wrapper.ingredients.put(slotId, new ItemStack[0]); }
            }
            else { wrapper.ingredients.put(slotId, new ItemStack[0]); }
         } else {
            if (slotId < ingredients.size()) { wrapper.ingredients.put(slotId, ingredients.get(slotId)); }
            else { wrapper.ingredients.put(slotId, new ItemStack[0]); }
         }
      }
      return wrapper;
   }

   @Override
   public void setItems(IItemStack[][] items) {
      if (CustomNpcs.Server != null && items != null && items.length > 0) {
         Map<Integer, List<IItemStack>> mapItems = new HashMap<>();
         for (int slotId = 0; slotId < items.length && (!isShaped || slotId < width * height); slotId++) {
            mapItems.put(slotId, new ArrayList<>());
            for (IItemStack stack : items[slotId]) {
               if (stack != null && stack.isEmpty()) { mapItems.get(slotId).add(stack); }
            }
            if (items[slotId].length > 0 && mapItems.get(slotId).isEmpty()) {
               mapItems.get(slotId).add(ItemStackWrapper.AIR);
            }
         }
         setItems(mapItems);
      }
   }

   @Override
   public void setItems(Map<Integer, List<IItemStack>> mapItems) {
      if (CustomNpcs.Server != null) {
         if (isShaped) {
            int size = width * height;
            for (int slotId = 0; slotId < size; slotId++) {
               if (!mapItems.containsKey(slotId)) {
                  mapItems.put(slotId, new ArrayList<>());
                  mapItems.get(slotId).add(ItemStackWrapper.AIR);
               }
            }
            for (int slotId : new ArrayList<>(mapItems.keySet())) {
               if (slotId > size) { mapItems.remove(slotId); }
            }
         }
         ingredients = NonNullList.create();
         for (List<IItemStack> list : new ArrayList<>(mapItems.values())) {
            ItemStack[] items = new ItemStack[list.size()];
            int i = 0;
            for (IItemStack iStack : list) { items[i++] = iStack.getMCItemStack(); }
            ingredients.add(items);
         }
         RecipeController.getInstance().updateToAll();
      }
   }

   public void setGroup(String newGroup) {
      if (newGroup != null && !group.equals(newGroup) && CustomNpcs.Server != null) {
         group = newGroup;
         RecipeController.getInstance().updateToAll();
      }
   }

   public void setId(Identifier newId) {
      if (newId != null && !id.equals(newId) && CustomNpcs.Server != null) {
         id = newId;
         RecipeController.getInstance().updateToAll();
      }
   }

}
