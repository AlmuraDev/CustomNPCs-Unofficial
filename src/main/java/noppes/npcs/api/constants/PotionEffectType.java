package noppes.npcs.api.constants;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;

public enum PotionEffectType {

   NONE(0),
   SPEED(1),
   SLOWNESS(2),
   HASTE(3),
   MINING_FATIGUE(4),
   STRENGTH(5),
   INSTANT_HEALTH(6),
   INSTANT_DAMAGE(7),
   JUMP_BOOST(8),
   NAUSEA(9),
   REGENERATION(10),
   RESISTANCE(11),
   FIRE_RESISTANCE(12),
   WATER_BREATHING(13),
   INVISIBILITY(14),
   BLINDNESS(15),
   NIGHT_VISION(16),
   HUNGER(17),
   WEAKNESS(18),
   POISON(19),
   WITHER(20),
   HEALTH_BOOST(21),
   ABSORPTION(22),
   SATURATION(23),
   GLOWING(24),
   LEVITATION(25),
   LUCK(26),
   UNLUCK(27),
   SLOW_FALLING(28),
   CONDUIT_POWER(29),
   DOLPHINS_GRACE(30),
   BAD_OMEN(31),
   HERO_OF_THE_VILLAGE(32),
   FIRE(666);

   /** 1.20 effect ids by number, as 1.12 and 1.20 numbered them (26.3 ids are registration order). */
   private static final String[] NAMES = { "", "speed", "slowness", "haste", "mining_fatigue", "strength", "instant_health",
           "instant_damage", "jump_boost", "nausea", "regeneration", "resistance", "fire_resistance", "water_breathing",
           "invisibility", "blindness", "night_vision", "hunger", "weakness", "poison", "wither", "health_boost", "absorption",
           "saturation", "glowing", "levitation", "luck", "unluck", "slow_falling", "conduit_power", "dolphins_grace", "bad_omen",
           "hero_of_the_village" };

   public static Holder<MobEffect> getMCHolder(int effect) {
      if (effect <= 0 || effect >= NAMES.length) { return null; }
      return BuiltInRegistries.MOB_EFFECT.get(Identifier.withDefaultNamespace(NAMES[effect])).map(h -> (Holder<MobEffect>) h).orElse(null);
   }

   public static MobEffect getMCType(int effect) {
      Holder<MobEffect> holder = getMCHolder(effect);
      return holder == null ? null : holder.value();
   }

   /** The 1.20 number of an effect, 0 for effects without one. */
   public static int getId(Holder<MobEffect> effect) {
      String path = effect.unwrapKey().map(k -> k.identifier().getPath()).orElse("");
      for (int i = 1; i < NAMES.length; i++) { if (NAMES[i].equals(path)) { return i; } }
      return 0;
   }

   final int type;

   PotionEffectType(int t) { type = t; }

   public int get() { return type; }

}
