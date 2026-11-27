package noppes.npcs;

import noppes.npcs.NBTTags;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.pathfinder.PathType;
import net.neoforged.neoforge.common.SoundAction;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import noppes.npcs.fluids.CustomFluidType;
import noppes.npcs.shared.common.util.LogWriter;
import noppes.npcs.util.Util;
import noppes.npcs.util.ValueUtil;
import org.joml.Vector3f;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.awt.*;
import java.io.File;
import java.util.*;

public class CustomFluidTypes {

    protected static final Map<String, CustomFluidType> fluidTypes = new HashMap<>();

    public static FluidType.Properties getFluidTypeProperty(CompoundTag nbtBlock) {
        CompoundTag nbtType = nbtBlock.getCompoundOrEmpty("FluidType");
        FluidType.Properties property = FluidType.Properties.create()
                .lightLevel(NBTTags.has(nbtType, "lightLevel", 3) ? ValueUtil.correctInt(nbtType.getIntOr("lightLevel", 0), 0, 15) : 0)
                .density(NBTTags.has(nbtType, "density", 3) ? nbtType.getIntOr("density", 0) : 15)
                .density(NBTTags.has(nbtType, "viscosity", 3) ? ValueUtil.correctInt(nbtType.getIntOr("viscosity", 0), 0, Integer.MAX_VALUE) : 5);

        if (NBTTags.has(nbtType, "canPushEntity", 1)) { property.canPushEntity(nbtType.getBooleanOr("canPushEntity", false)); }
        if (NBTTags.has(nbtType, "canSwim", 1)) { property.canSwim(nbtType.getBooleanOr("canSwim", false)); }
        if (NBTTags.has(nbtType, "canDrown", 1)) { property.canDrown(nbtType.getBooleanOr("canDrown", false)); }
        if (NBTTags.has(nbtType, "canExtinguish", 1)) { property.canExtinguish(nbtType.getBooleanOr("canExtinguish", false)); }
        if (NBTTags.has(nbtType, "canConvertToSource", 1)) { property.canConvertToSource(nbtType.getBooleanOr("canConvertToSource", false)); }
        if (NBTTags.has(nbtType, "supportsBoating", 1)) { property.canConvertToSource(nbtType.getBooleanOr("supportsBoating", false)); }
        if (NBTTags.has(nbtType, "canHydrate", 1)) { property.canConvertToSource(nbtType.getBooleanOr("canHydrate", false)); }

        if (NBTTags.has(nbtType, "temperature", 3)) { property.temperature(nbtType.getIntOr("temperature", 0)); }

        if (NBTTags.has(nbtType, "fallDistanceModifier", 5)) { property.fallDistanceModifier(nbtType.getFloatOr("fallDistanceModifier", 0.0F)); }

        if (NBTTags.has(nbtType, "motionScale", 6)) { property.motionScale(nbtType.getDoubleOr("motionScale", 0.0D)); }

        if (NBTTags.has(nbtType, "descriptionId", 8)) { property.descriptionId(nbtType.getStringOr("descriptionId", "")); }
        if (NBTTags.has(nbtType, "pathType", 8)) {
            property.pathType(getBlockPathType(nbtType.getStringOr("pathType", ""), PathType.WATER));
        }
        if (NBTTags.has(nbtType, "adjacentPathType", 8)) {
            property.adjacentPathType(getBlockPathType(nbtType.getStringOr("adjacentPathType", ""), PathType.WATER_BORDER));
        }
        if (NBTTags.has(nbtType, "drinkSound", 8)) {
            property.sound(SoundAction.get("drink"), Objects.requireNonNullElse(BuiltInRegistries.SOUND_EVENT
                    .getValue(Identifier.parse(nbtType.getStringOr("drinkSound", ""))), SoundEvents.GENERIC_DRINK.value()));
        }
        else { property.sound(SoundAction.get("drink"), SoundEvents.GENERIC_DRINK.value()); }
        if (NBTTags.has(nbtType, "bucket_fill", 8)) {
            @Nullable SoundEvent se = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(nbtType.getStringOr("bucket_fill", "")));
            if (se != null) { property.sound(SoundActions.BUCKET_FILL, se); }
        }
        if (NBTTags.has(nbtType, "bucket_empty", 8)) {
            @Nullable SoundEvent se = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(nbtType.getStringOr("bucket_empty", "")));
            if (se != null) { property.sound(SoundActions.BUCKET_EMPTY, se); }
        }
        if (NBTTags.has(nbtType, "fluid_vaporize", 8)) {
            @Nullable SoundEvent se = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(nbtType.getStringOr("fluid_vaporize", "")));
            if (se != null) { property.sound(SoundActions.FLUID_VAPORIZE, se); }
        }
        if (NBTTags.has(nbtType, "rarity", 8)) { property.rarity(CustomBlocks.getRrarity(nbtType.getStringOr("rarity", ""))); }
        return property;
    }

    private static @Nonnull PathType getBlockPathType(@Nonnull String pathType, @Nonnull PathType base) {
        return switch (pathType.toLowerCase()) {
            case "blocked" -> PathType.BLOCKED;
            case "open" -> PathType.OPEN;
            case "walkable" -> PathType.WALKABLE;
            case "walkable_door" -> PathType.WALKABLE_DOOR;
            case "trapdoor" -> PathType.TRAPDOOR;
            case "powder_snow" -> PathType.POWDER_SNOW;
            case "danger_powder_snow" -> PathType.POWDER_SNOW;
            case "fence" -> PathType.FENCE;
            case "lava" -> PathType.LAVA;
            case "water_border" -> PathType.WATER_BORDER;
            case "rail" -> PathType.RAIL;
            case "unpassable_rail" -> PathType.UNPASSABLE_RAIL;
            case "danger_fire" -> PathType.FIRE_IN_NEIGHBOR;
            case "damage_fire" -> PathType.FIRE;
            case "danger_other" -> PathType.DAMAGING_IN_NEIGHBOR;
            case "damage_other" -> PathType.DAMAGING;
            case "door_open" -> PathType.DOOR_OPEN;
            case "door_wood_closed" -> PathType.DOOR_WOOD_CLOSED;
            case "door_iron_closed" -> PathType.DOOR_IRON_CLOSED;
            case "breach" -> PathType.BREACH;
            case "leaves" -> PathType.LEAVES;
            case "sticky_honey" -> PathType.STICKY_HONEY;
            case "cocoa" -> PathType.COCOA;
            case "damage_cautious" -> PathType.DAMAGE_CAUTIOUS;
            case "water" -> PathType.WATER;
            default -> base;
        };
    }

    public static void registerFluidTypes(RegisterEvent event) {
        File blocksFile = new File(CustomNpcs.Dir, "custom_blocks.js");
        CompoundTag nbtBlocks = CustomBlocks.getBlocksNbt(blocksFile);
        boolean resave = nbtBlocks.getBooleanOr("resave", false);
        nbtBlocks.remove("resave");

        for (int i = 0; i < nbtBlocks.getListOrEmpty("Blocks").size(); i++) {
            CompoundTag nbtBlock = nbtBlocks.getListOrEmpty("Blocks").getCompoundOrEmpty(i);
            if (!NBTTags.has(nbtBlock, "RegistryName", 8) || !NBTTags.has(nbtBlock, "BlockType", 1)
                    || nbtBlock.getStringOr("RegistryName", "").isEmpty() || nbtBlock.getByteOr("BlockType", (byte) 0) < (byte) 0
                    || nbtBlock.getByteOr("BlockType", (byte) 0) > (byte) 6) {
                LogWriter.error("Attempt to load block pos: " + i + "; name: \"" + nbtBlock.getStringOr("RegistryName", "") + "\" - failed");
                continue;
            }
            if (nbtBlock.getByteOr("BlockType", (byte) 0) == (byte) 1) {
                String preName = "custom_fluid_" + nbtBlock.getStringOr("RegistryName", "");
                String name = NoppesUtilServer.validPath(preName);
                if (!preName.equals(name)) {
                    nbtBlock.putString("RegistryName", name);
                    resave = true;
                }
                if (!NBTTags.has(nbtBlock, "Properties", 10)) {
                    nbtBlock.put("Properties", new CompoundTag());
                    resave = true;
                }
                if (NBTTags.has(nbtBlock, "IsOBJModel", 1)) {
                    nbtBlock.remove("IsOBJModel");
                    resave = true;
                }
                CompoundTag propertyNbt = nbtBlock.getCompoundOrEmpty("Properties");
                if (!NBTTags.has(propertyNbt, "liquid", 1) || !propertyNbt.getBooleanOr("liquid", false)) {
                    propertyNbt.putBoolean("liquid", true);
                    resave = true;
                }
                if (!NBTTags.has(propertyNbt, "replaceable", 1) || !propertyNbt.getBooleanOr("replaceable", false)) {
                    propertyNbt.putBoolean("replaceable", true);
                    resave = true;
                }
                if (!NBTTags.has(propertyNbt, "noCollission", 1) || !propertyNbt.getBooleanOr("noCollission", false)) {
                    propertyNbt.putBoolean("noCollission", true);
                    resave = true;
                }
                if (!NBTTags.has(propertyNbt, "noLootTable", 1) || !propertyNbt.getBooleanOr("noLootTable", false)) {
                    propertyNbt.putBoolean("noLootTable", true);
                    resave = true;
                }
                if (!NBTTags.has(propertyNbt, "sound", 8)) {
                    propertyNbt.putString("sound", "empty");
                    resave = true;
                }
                if (!NBTTags.has(propertyNbt, "pushReaction", 8)) {
                    propertyNbt.putString("pushReaction", "DESTROY");
                    resave = true;
                }
                Identifier location = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, name);
                if (!fluidTypes.containsKey(location.getPath())) { // register fluid type
                    CompoundTag nbtType = nbtBlock.getCompoundOrEmpty("FluidType");
                    Color c = new Color(NBTTags.has(nbtType, "fogColor", 3) ? nbtType.getIntOr("fogColor", 0) : 0xFF822BD9, true);
                    String textureName = name.substring("custom_fluid_".length());
                    CustomFluidType fluidType = new CustomFluidType(Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "block/" + textureName + "_still"),
                            Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "block/" + textureName + "_flow"),
                            Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "block/" + textureName),
                            NBTTags.has(nbtType, "tintColor", 3) ? nbtType.getIntOr("tintColor", 0) : 0xFF822BD9,
                            new Vector3f((float) c.getRed() / 255.0F, (float) c.getGreen() / 255.0F, (float) c.getBlue() / 255.0F),
                            getFluidTypeProperty(nbtBlock), nbtBlock);
                    LogWriter.debug("Load Custom FluidType: " + location);
                    event.register(net.neoforged.neoforge.registries.NeoForgeRegistries.Keys.FLUID_TYPES, helper -> helper.register(location, fluidType));
                    fluidTypes.put(location.getPath(), fluidType);
                }
            } // Liquid
            if (nbtBlock.getBooleanOr("CreateDefaultFiles", false)) {
                nbtBlock.remove("CreateDefaultFiles");
                resave = true;
            }
        }
        if (resave) { Util.instance.saveFile(blocksFile, nbtBlocks); }
    }

    public static @Nullable CustomFluidType getFluidType(Identifier location) {
        return location == null || !location.getNamespace().equals(CustomNpcs.MODID) ? null : fluidTypes.get(location.getPath());
    }

}
