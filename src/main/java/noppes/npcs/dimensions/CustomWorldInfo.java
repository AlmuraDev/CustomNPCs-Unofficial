package noppes.npcs.dimensions;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import noppes.npcs.api.INbt;
import noppes.npcs.api.handler.data.IWorldInfo;
import noppes.npcs.api.wrapper.NBTWrapper;
import noppes.npcs.util.Compat;

import java.util.UUID;

/**
 * Settings of a Custom NPCs dimension, kept as the NBT the 1.20 build saved. 1.20 extended PrimaryLevelData, but
 * never created the dimension's level from it (that code is commented out upstream), and 26.3 reworked level data,
 * so this is a plain holder of the same keys.
 */
public class CustomWorldInfo implements IWorldInfo {

   private CompoundTag tag = new CompoundTag();
   private String dimensionId = "";

   public CustomWorldInfo(CompoundTag nbt) { load(nbt); }

   public void load(CompoundTag nbt) {
      tag = nbt == null ? new CompoundTag() : nbt.copy();
      dimensionId = tag.getStringOr("DimensionId", dimensionId);
   }

   public CompoundTag save() {
      CompoundTag nbt = tag.copy();
      nbt.putString("DimensionId", dimensionId);
      return nbt;
   }

   public void setDimensionId(String id) { dimensionId = id == null ? "" : id; }

   @Override
   public String getId() { return dimensionId; }

   @Override
   public INbt getNbt() { return new NBTWrapper(save()); }

   @Override
   public void setNbt(INbt nbt) { load(nbt == null ? null : nbt.getMCNBT()); }

   @Override
   public void setDifficulty(int diff) { tag.putInt("Difficulty", diff); }

   @Override
   public void update() { DimensionHandler.getInstance().setDirty(); }

   @Override
   public boolean getMCConfirmedExperimentalWarning() { return tag.getBooleanOr("confirmedExperimentalSettings", false); }

   @Override
   public void setMCConfirmedExperimentalWarning(boolean confirmedExperimentalSettings) { tag.putBoolean("confirmedExperimentalSettings", confirmedExperimentalSettings); }

   @Override
   public boolean getMCWasModded() { return tag.getBooleanOr("WasModded", false); }

   @Override
   public void setMCWasModded(boolean wasModded) { tag.putBoolean("WasModded", wasModded); }

   @Override
   public String[] getMCKnownServerBrands() { return tag.getListOrEmpty("ServerBrands").stream().map(t -> t.asString().orElse("")).toArray(String[]::new); }

   @Override
   public void setMCKnownServerBrands(String[] known) { ListTag list = new ListTag(); if (known != null) { for (String s : known) { list.add(StringTag.valueOf(s)); } } tag.put("ServerBrands", list); }

   @Override
   public String[] getMCRemovedFeatureFlags() { return tag.getListOrEmpty("removed_features").stream().map(t -> t.asString().orElse("")).toArray(String[]::new); }

   @Override
   public void setMCRemovedFeatureFlags(String[] flags) { ListTag list = new ListTag(); if (flags != null) { for (String s : flags) { list.add(StringTag.valueOf(s)); } } tag.put("removed_features", list); }

   @Override
   public UUID getMCWanderingTraderId() { return Compat.hasUUID(tag, "WanderingTraderId") ? Compat.getUUID(tag, "WanderingTraderId") : null; }

   @Override
   public void setMCWanderingTraderId(UUID uuid) { if (uuid == null) { tag.remove("WanderingTraderId"); } else { Compat.putUUID(tag, "WanderingTraderId", uuid); } }

   @Override
   public INbt getMCCustomBossEvents() { return new NBTWrapper(tag.getCompoundOrEmpty("customBossEvents"), () -> { }); }

   @Override
   public void setMCCustomBossEvents(INbt nbt) { if (nbt == null) { tag.remove("customBossEvents"); } else { tag.put("customBossEvents", nbt.getMCNBT().copy()); } }

   @Override
   public INbt getMCEndDragonFightData() { return new NBTWrapper(tag.getCompoundOrEmpty("DragonFight"), () -> { }); }

   @Override
   public void setMCEndDragonFightData(INbt data) { if (data == null) { tag.remove("DragonFight"); } else { tag.put("DragonFight", data.getMCNBT().copy()); } }

   @Override
   public INbt getMCWorldBorder() { return new NBTWrapper(tag.getCompoundOrEmpty("WorldBorderSettings"), () -> { }); }

   @Override
   public void setMCWorldBorder(INbt worldBorder) { if (worldBorder == null) { tag.remove("WorldBorderSettings"); } else { tag.put("WorldBorderSettings", worldBorder.getMCNBT().copy()); } }

   @Override
   public int getMCClearWeatherTime() { return tag.getIntOr("clearWeatherTime", 0); }

   @Override
   public void setMCClearWeatherTime(int time) { tag.putInt("clearWeatherTime", time); }

   @Override
   public String getMCWorldGenSettingsLifecycle() { return tag.getStringOr("worldGenSettingsLifecycle", "stable"); }

   @Override
   public void setMCWorldGenSettingsLifecycle(boolean isStable) { tag.putBoolean("worldGenSettingsLifecycle", isStable); }

   @Override
   public String getMCLifecycle() { return tag.getStringOr("forgeLifecycle", "stable"); }

   @Override
   public void setMCLifecycle(String lifecycle) { tag.putString("forgeLifecycle", lifecycle == null ? "" : lifecycle); }

   @Override
   public int getMCSpecialWorldProperty() { return tag.getIntOr("specialWorldProperty", 0); }

   @Override
   public void setMCSpecialWorldProperty(int type) { tag.putInt("specialWorldProperty", type); }

   @Override
   public int getMCPlayerDataVersion() { return tag.getIntOr("playerDataVersion", 0); }

   @Override
   public void setMCPlayerDataVersion(int id) { tag.putInt("playerDataVersion", id); }

   @Override
   public int getMCWanderingTraderSpawnDelay() { return tag.getIntOr("WanderingTraderSpawnDelay", 0); }

   @Override
   public void setMCWanderingTraderSpawnDelay(int delay) { tag.putInt("WanderingTraderSpawnDelay", delay); }

   @Override
   public int getMCWanderingTraderSpawnChance() { return tag.getIntOr("WanderingTraderSpawnChance", 0); }

   @Override
   public void setMCWanderingTraderSpawnChance(int chance) { tag.putInt("WanderingTraderSpawnChance", chance); }

   @Override
   public INbt getMCGameRules() { return new NBTWrapper(tag.getCompoundOrEmpty("GameRules"), () -> { }); }

   @Override
   public long getMCSeed() { return tag.getLongOr("RandomSeed", 0L); }

   @Override
   public void setMCSeed(long seed) { tag.putLong("RandomSeed", seed); }

   @Override
   public String getMCLevelName() { return tag.getStringOr("LevelName", "custom_dimension"); }

   @Override
   public void setMCLevelName(String name) { tag.putString("LevelName", name == null ? "" : name); }

   @Override
   public int getMCSpawnX() { return tag.getIntOr("SpawnX", 0); }

   @Override
   public void setMCSpawnX(int x) { tag.putInt("SpawnX", x); }

   @Override
   public int getMCSpawnY() { return tag.getIntOr("SpawnY", 0); }

   @Override
   public void setMCSpawnY(int y) { tag.putInt("SpawnY", y); }

   @Override
   public int getMCSpawnZ() { return tag.getIntOr("SpawnZ", 0); }

   @Override
   public void setMCSpawnZ(int z) { tag.putInt("SpawnZ", z); }

   @Override
   public float getMCSpawnAngle() { return tag.getFloatOr("SpawnAngle", 0.0F); }

   @Override
   public void setMCSpawnAngle(float angle) { tag.putFloat("SpawnAngle", angle); }

   @Override
   public GameType getMCGameType() { return GameType.byId(tag.getIntOr("GameType", 0)); }

   @Override
   public void setMCGameType(GameType type) { tag.putInt("GameType", type == null ? 0 : type.getId()); }

   @Override
   public void setMCGameType(int type) { tag.putInt("GameType", type); }

   @Override
   public boolean isMCMapFeaturesEnabled() { return tag.getBooleanOr("MapFeatures", true); }

   @Override
   public void setMCMapFeaturesEnabled(boolean enabled) { tag.putBoolean("MapFeatures", enabled); }

   @Override
   public boolean isMCHardcore() { return tag.getBooleanOr("hardcore", false); }

   @Override
   public void setMCHardcore(boolean hardcore) { tag.putBoolean("hardcore", hardcore); }

   @Override
   public boolean isMCAllowCommands() { return tag.getBooleanOr("allowCommands", false); }

   @Override
   public void setMCAllowCommands(boolean allow) { tag.putBoolean("allowCommands", allow); }

   @Override
   public boolean isMCInitialized() { return tag.getBooleanOr("initialized", false); }

   @Override
   public void setMCInitialized(boolean init) { tag.putBoolean("initialized", init); }

   @Override
   public Difficulty getMCDifficulty() { return Difficulty.byId(tag.getIntOr("Difficulty", 2)); }

   @Override
   public void setMCDifficulty(Difficulty diff) { tag.putInt("Difficulty", diff == null ? 2 : diff.getId()); }

   @Override
   public boolean isMCDifficultyLocked() { return tag.getBooleanOr("difficultyLocked", false); }

   @Override
   public void setMCDifficultyLocked(boolean locked) { tag.putBoolean("difficultyLocked", locked); }

   @Override
   public boolean isMCRaining() { return tag.getBooleanOr("raining", false); }

   @Override
   public void setMCRaining(boolean raining) { tag.putBoolean("raining", raining); }

   @Override
   public int getMCRainTime() { return tag.getIntOr("rainTime", 0); }

   @Override
   public void setMCRainTime(int time) { tag.putInt("rainTime", time); }

   @Override
   public boolean getMCThundering() { return tag.getBooleanOr("thundering", false); }

   @Override
   public void setMCThundering(boolean thundering) { tag.putBoolean("thundering", thundering); }

   @Override
   public int getMCThunderTime() { return tag.getIntOr("thunderTime", 0); }

   @Override
   public void setMCThunderTime(int time) { tag.putInt("thunderTime", time); }

   @Override
   public long getMCGameTime() { return tag.getLongOr("Time", 0L); }

   @Override
   public void setMCGameTime(long time) { tag.putLong("Time", time); }

   @Override
   public long getMCDayTime() { return tag.getLongOr("DayTime", 0L); }

   @Override
   public void setMCDayTime(long time) { tag.putLong("DayTime", time); }

   @Override
   public int getMCVersionId() { return tag.getIntOr("version", 0); }

   @Override
   public void setMCVersionId(int versionId) { tag.putInt("version", versionId); }

   @Override
   public String getMCGeneratorType() { return tag.getStringOr("GeneratorType", "default"); }

   @Override
   public void setMCGeneratorType(String type) { tag.putString("GeneratorType", type == null ? "" : type); }

}
