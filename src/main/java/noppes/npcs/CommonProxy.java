package noppes.npcs;

import java.util.ArrayList;

import java.util.List;

import net.minecraft.core.registries.Registries;

import net.minecraft.resources.ResourceKey;

import net.minecraft.world.item.crafting.RecipeMap;

import net.minecraft.world.item.crafting.RecipeHolder;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.RecipeBook;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.handler.data.INpcRecipe;
import noppes.npcs.client.model.animation.AnimationConfig;
import noppes.npcs.constants.EnumGuiType;
import noppes.npcs.controllers.RecipeController;
import noppes.npcs.controllers.data.RecipeCarpentry;
import noppes.npcs.entity.EntityNPCInterface;

import javax.annotation.Nullable;
import java.util.*;

public class CommonProxy {

   public void load() { }

   public void postload() { }

   public void openGui(Player player, Object guiscreen) { }

   public void openGui(EntityNPCInterface npc, EnumGuiType gui, @Nullable FriendlyByteBuf buffer) { }

   public void spawnParticle(LivingEntity player, String string, Object... ob) { }

   public @Nullable Player getPlayer() { return null; }

   public void spawnParticle(ParticleOptions type, double x, double y, double z, double motionX, double motionY, double motionZ, float scale) { }

   // New from Unofficial (BetaZavr)
   public String getTranslateLanguage(Player player) {
      String lang = getLanguage(player);
      if (lang.contains("_")) { lang = lang.substring(0, lang.indexOf("_")); }
      return lang;
   }

   public String getLanguage(Player entity) {
      if (entity instanceof ServerPlayer player) { return player.getLanguage(); }
      return "en_en";
   }

   public void init() { }

   public void updateKeys() { }

   public void loadAnimationModel(AnimationConfig animationConfig) { }

   public void createAllFiles(ICustomElement customElement) {
      if (customElement instanceof Block) { NoppesUtilServer.createAllBlockFiles(customElement); }
      if (customElement instanceof Item) { NoppesUtilServer.createAllItemFiles(customElement); }
   }

   public void playSound(SoundSource category, String sound, double x, double y, double z, float volume, float pitch, boolean streaming, boolean looping) {  }

   public void stopSound(int category, String sound) { }

   public @Nullable Level overworld() {
      if (CustomNpcs.Server != null) { return CustomNpcs.Server.overworld(); }
      return null;
   }

   public RecipeManager getRecipeManager() {
      if (CustomNpcs.Server != null) { return CustomNpcs.Server.getRecipeManager(); }
      return null;
   }

   /**
    * Puts Custom NPCs' recipes into the server's recipe map (vanilla crafting tables then craft the global ones),
    * replacing the ones it put there before. 26.3 recipe books show only datapack recipes' displays, so these
    * aren't listed in the recipe book.
    */
   public void syncRecipeManager() {
      RecipeManager manager = CustomNpcs.proxy.getRecipeManager();
      if (manager == null) { return; }
      List<RecipeHolder<?>> list = new ArrayList<>();
      for (RecipeHolder<?> holder : manager.recipeMap().values()) {
         if (!(holder.value() instanceof RecipeCarpentry)) { list.add(holder); }
      }
      RecipeController rData = RecipeController.getInstance();
      for (int i = 0; i < 2; i++) {
         for (INpcRecipe npcRecipe : (i == 0 ? rData.getAllGlobalRecipes() : rData.getAllAnvilRecipes())) {
            RecipeCarpentry recipe = (RecipeCarpentry) npcRecipe;
            list.add(new RecipeHolder<>(ResourceKey.create(Registries.RECIPE, recipe.getId()), recipe));
         }
      }
      manager.recipes = RecipeMap.createClient(list);
   }

   public @Nullable Level getOverWorld() {
      if (CustomNpcs.Server != null) { return CustomNpcs.Server.getLevel(Level.OVERWORLD); }
      return null;
   }

}
