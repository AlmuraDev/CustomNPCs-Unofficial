package noppes.npcs;

import net.minecraft.core.registries.Registries;

import net.neoforged.fml.common.EventBusSubscriber;

import noppes.npcs.NBTTags;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.RegisterEvent;
import noppes.npcs.potions.PotionData;
import noppes.npcs.shared.common.util.LogWriter;
import noppes.npcs.util.Util;

import java.io.File;
import java.util.*;

@EventBusSubscriber(modid = CustomNpcs.MODID)
public class CustomPotions {

    public static final Map<String, PotionData> CUSTOMS = new HashMap<>();

    @SubscribeEvent
    public static void registers(RegisterEvent event) {
        
        if (event.getRegistryKey().equals(net.minecraft.core.registries.Registries.MOB_EFFECT)) {
            // Custom Items
            File itemsFile = new File(CustomNpcs.Dir, "custom_items.js");
            CompoundTag nbtItems = CustomItems.getItemsNbt(itemsFile);
            boolean resave = nbtItems.getBooleanOr("resave", false);
            nbtItems.remove("resave");

            for (int i = 0; i < nbtItems.getListOrEmpty("Potions").size(); i++) {
                CompoundTag nbtPotion = nbtItems.getListOrEmpty("Potions").getCompoundOrEmpty(i);
                if (!NBTTags.has(nbtPotion, "RegistryName", 8) || nbtPotion.getStringOr("RegistryName", "").isEmpty()) {
                    LogWriter.error("Attempt to load potion pos: " + i + "; name: \"" + nbtPotion.getStringOr("RegistryName", "") + "\" - failed");
                    continue;
                }
                String preName = nbtPotion.getStringOr("RegistryName", "");
                String name = NoppesUtilServer.validPath(preName);
                if (!preName.equals(name)) {
                    nbtPotion.putString("RegistryName", name);
                    resave = true;
                }
                Identifier location = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "custom_potion_" + name);
                if (BuiltInRegistries.MOB_EFFECT.get(location).isEmpty()) {
                    PotionData data = new PotionData(location, nbtPotion);
                    CUSTOMS.put(location.getPath(), data);
                    if (name.equals("potionexample") || nbtPotion.getBooleanOr("CreateAllFiles", false)) { CustomNpcs.proxy.createAllFiles(data); }
                    if (NBTTags.has(nbtPotion, "CreateAllFiles", 1)) {
                        nbtPotion.remove("CreateAllFiles");
                        resave = true;
                    }
                    LogWriter.info("Load Custom Potion MobEffect \"" + location + "\"");
                    noppes.npcs.util.Reg.register(event, data.location, () -> data.EFFECT);
                }
                else { LogWriter.error("Attempt to load a registered potion \"" + location + "\""); }
            }
            if (resave) { Util.instance.saveFile(itemsFile, nbtItems); }
        } // 4
        if (event.getRegistryKey().equals(net.minecraft.core.registries.Registries.POTION)) {
            for (PotionData data : CUSTOMS.values()) {
                data.createPotions();
                LogWriter.info("Load Custom Potion \"" + data.location + "\"");
                noppes.npcs.util.Reg.register(event, data.location, () -> data.POTION);
                noppes.npcs.util.Reg.register(event, Identifier.fromNamespaceAndPath(data.location.getNamespace(), data.location.getPath() + "_long"), () -> data.LONG);
                noppes.npcs.util.Reg.register(event, Identifier.fromNamespaceAndPath(data.location.getNamespace(), data.location.getPath() + "_strong"), () -> data.STRONG);
            }
        } // 10
    }

}
