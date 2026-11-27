package noppes.npcs.controllers;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.neoforged.fml.ModList;
import net.minecraft.core.registries.BuiltInRegistries;
import org.apache.logging.log4j.LogManager;

public class CobblemonHelper {

   public static boolean Enabled = ModList.get().isLoaded("cobblemon");

   public static boolean isPokemon(Entity entity) {
      if (entity == null) {
         return false;
      } else {
         Identifier typeResLoc = BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType());
         return typeResLoc != null && typeResLoc.equals(Identifier.fromNamespaceAndPath("cobblemon", "pokemon"));
      }
   }

   public static Identifier getType(Entity entity) {
      if (!isPokemon(entity)) {
         return null;
      } else {
         try {
            Object pokemon = entity.getClass().getMethod("getPokemon").invoke(entity);
            Object species = pokemon.getClass().getMethod("getSpecies").invoke(pokemon);
            return (Identifier)species.getClass().getField("resourceIdentifier").get(species);
         } catch (Exception var3) {
            return null;
         }
      }
   }

   public static void setType(Entity entity, Identifier resourceLocation) {
      if (isPokemon(entity)) {
         try {
            Object instance = Class.forName("com.cobblemon.mod.common.api.pokemon.PokemonSpecies").getField("INSTANCE").get(null);
            Object species = instance.getClass().getMethod("getByIdentifier", Identifier.class).invoke(instance, resourceLocation);
            Object pokemon = entity.getClass().getMethod("getPokemon").invoke(entity);
            pokemon.getClass().getMethod("setSpecies", species.getClass()).invoke(pokemon, species);
         }
         catch (Exception ignored) {}
      }
   }


   @SuppressWarnings("unchecked")
   public static List<String> getTypes() {
      HashSet<String> res = new HashSet<>();
      try {
         Object instance = Class.forName("com.cobblemon.mod.common.api.pokemon.PokemonSpecies").getField("INSTANCE").get(null);
         List<String> implementedSpecies = (List<String>)instance.getClass().getMethod("getImplemented").invoke(instance);
         for (Object obj : implementedSpecies) {
            res.add(obj.getClass().getMethod("getResourceIdentifier").invoke(obj).toString());
         }
      } catch (Exception e) {
         LogManager.getLogger().error(e);
      }
      return new ArrayList<>(res);
   }
}
