package noppes.npcs.items.custom;

import net.minecraft.world.item.equipment.ArmorType;

import net.minecraft.world.item.equipment.ArmorMaterials;

import net.minecraft.world.item.equipment.ArmorMaterial;

import noppes.npcs.NBTTags;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.neoforged.api.distmarker.Dist;
import noppes.npcs.CustomNpcs;
import noppes.npcs.NoppesUtilPlayer;
import noppes.npcs.api.ICustomElement;
import noppes.npcs.api.INbt;
import noppes.npcs.api.wrapper.NBTWrapper;
import noppes.npcs.constants.EnumParts;
import noppes.npcs.util.Util;
import org.joml.Vector3f;

import javax.annotation.Nonnull;
import java.util.*;

public class CustomArmor extends Item implements ICustomElement {

    public static @Nonnull ArmorMaterial getMaterialArmor(@Nonnull String materialName) {
        return switch (materialName.toLowerCase()) {
            case "diamond" -> ArmorMaterials.DIAMOND;
            case "chain" -> ArmorMaterials.CHAINMAIL;
            case "iron" -> ArmorMaterials.IRON;
            case "gold" -> ArmorMaterials.GOLD;
            case "turtle" -> ArmorMaterials.TURTLE_SCUTE;
            case "netherite" -> ArmorMaterials.NETHERITE;
            default -> ArmorMaterials.LEATHER;
        };
    }

    public static @Nonnull ArmorType getSlotEquipment(@Nonnull String slotName) {
        return switch (slotName.toLowerCase()) {
            case "head" -> ArmorType.HELMET;
            case "chest" -> ArmorType.CHESTPLATE;
            case "legs" -> ArmorType.LEGGINGS;
            default -> ArmorType.BOOTS;
        };
    }


    protected final ArmorType type;
    protected final Map<EnumParts, List<String>> parts = new HashMap<>();
    protected final Map<ItemDisplayContext, ItemTransform> cameraData = new HashMap<>();
    protected final @Nonnull CompoundTag nbtData;
    protected final int enchantability;

    public Identifier objModel = null;

    public CustomArmor(@Nonnull ArmorMaterial armorMaterial, @Nonnull ArmorType itemType, @Nonnull Item.Properties properties,
                       int maxStDam, int damReAmt, int enchantabilityIn, float knockback, float tough, @Nonnull CompoundTag nbtItem) {
        super(armorProperties(CustomItem.applyCommon(properties, nbtItem, 0), armorMaterial, itemType, maxStDam, damReAmt, enchantabilityIn, knockback, tough));
        nbtData = nbtItem;
        type = itemType;
        enchantability = enchantabilityIn > 0 ? enchantabilityIn : armorMaterial.enchantmentValue();
        if (NBTTags.has(nbtData, "OBJData", 10)) {
            CompoundTag data = nbtData.getCompoundOrEmpty("OBJData");
            ListTag tagList = data.getListOrEmpty("Head Mesh Names");
            List<String> listHead = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listHead.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.HEAD, listHead);
            tagList = data.getListOrEmpty("Body Mesh Names");
            List<String> listBody = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listBody.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.BODY, listBody);
            tagList = data.getListOrEmpty("Arm Right Mesh Names");
            List<String> listArmRight = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listArmRight.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.ARM_RIGHT, listArmRight);
            tagList = data.getListOrEmpty("Wrist Right Mesh Names");
            List<String> listWristRight = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listWristRight.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.WRIST_RIGHT, listWristRight);
            tagList = data.getListOrEmpty("Arm Left Mesh Names");
            List<String> listArmLeft = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listArmLeft.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.ARM_LEFT, listArmLeft);
            tagList = data.getListOrEmpty("Wrist Left Mesh Names");
            List<String> listWristLeft = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listWristLeft.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.WRIST_LEFT, listWristLeft);
            tagList = data.getListOrEmpty("Belt Mesh Names");
            List<String> listBelt = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listBelt.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.BELT, listBelt);
            tagList = data.getListOrEmpty("Leg Right Mesh Names");
            List<String> listLegRight = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listLegRight.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.LEG_RIGHT, listLegRight);
            tagList = data.getListOrEmpty("Foot Right Mesh Names");
            List<String> listFootRight = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listFootRight.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.FOOT_RIGHT, listFootRight);
            tagList = data.getListOrEmpty("Leg Left Mesh Names");
            List<String> listLegLeft = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listLegLeft.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.LEG_LEFT, listLegLeft);
            tagList = data.getListOrEmpty("Foot Left Mesh Names");
            List<String> listFootLeft = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listFootLeft.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.FOOT_LEFT, listFootLeft);
            tagList = data.getListOrEmpty("Boot Right Mesh Names");
            List<String> listBootRight = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listBootRight.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.FEET_RIGHT, listBootRight);
            tagList = data.getListOrEmpty("Boot Left Mesh Names");
            List<String> listBootLeft = new ArrayList<>();
            for (int i = 0; i < tagList.size(); i++) { listBootLeft.add(tagList.getStringOr(i, "")); }
            parts.put(EnumParts.FEET_LEFT, listBootLeft);
            objModel = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "models/armor/" + nbtItem.getStringOr("RegistryName", "") + ".obj");
            if (Util.instance.getSide() == Dist.CLIENT) { createCameraData(); }
        }

    }

    /** 26.3 armor is an item with equipment properties: the material's, with this armor's own values over them. */
    private static Item.Properties armorProperties(Item.Properties properties, ArmorMaterial material, ArmorType type,
                                                   int maxStDam, int defense, int enchantability, float knockback, float toughness) {
        properties.humanoidArmor(material, type);
        if (maxStDam > 1) { properties.durability(maxStDam); }
        if (enchantability > 0) { properties.enchantable(enchantability); }
        if (defense > 0 || toughness > 0.0f || knockback > 0.0f) {
            net.minecraft.resources.Identifier id = net.minecraft.resources.Identifier.withDefaultNamespace("armor." + type.getName());
            net.minecraft.world.entity.EquipmentSlotGroup group = net.minecraft.world.entity.EquipmentSlotGroup.bySlot(type.getSlot());
            net.minecraft.world.item.component.ItemAttributeModifiers.Builder builder = net.minecraft.world.item.component.ItemAttributeModifiers.builder();
            builder.add(Attributes.ARMOR, new AttributeModifier(id, defense > 0 ? defense : material.defense().getOrDefault(type, 0), AttributeModifier.Operation.ADD_VALUE), group);
            builder.add(Attributes.ARMOR_TOUGHNESS, new AttributeModifier(id, toughness > 0.0f ? toughness : material.toughness(), AttributeModifier.Operation.ADD_VALUE), group);
            float kb = knockback > 0.0f ? knockback : material.knockbackResistance();
            if (kb > 0.0f) { builder.add(Attributes.KNOCKBACK_RESISTANCE, new AttributeModifier(id, kb, AttributeModifier.Operation.ADD_VALUE), group); }
            properties.attributes(builder.build());
        }
        return properties;
    }

    public ArmorType getType() { return type; }

    public List<String> getMeshNames(EnumParts slot) {
        if (parts.containsKey(slot)) { return parts.get(slot); }
        return new ArrayList<>();
    }

    private void createCameraData() {
        cameraData.clear();
        CompoundTag display = NBTTags.has(nbtData, "Display", 10) ? nbtData.getCompoundOrEmpty("Display") : new CompoundTag();
        CompoundTag head = NBTTags.has(display, "HEAD", 10) ? nbtData.getCompoundOrEmpty("HEAD") : new CompoundTag();
        CompoundTag chest = NBTTags.has(display, "CHEST", 10) ? nbtData.getCompoundOrEmpty("CHEST") : new CompoundTag();
        CompoundTag legs = NBTTags.has(display, "LEGS", 10) ? nbtData.getCompoundOrEmpty("LEGS") : new CompoundTag();
        CompoundTag feet = NBTTags.has(display, "FEET", 10) ? nbtData.getCompoundOrEmpty("FEET") : new CompoundTag();
        for (ItemDisplayContext transformType : ItemDisplayContext.values()) {
            Vector3f rotation = new Vector3f();
            Vector3f translation = new Vector3f();
            Vector3f scale = new Vector3f(1.0f, 1.0f, 1.0f);
            switch(transformType) {
                case THIRD_PERSON_LEFT_HAND: {
                    switch(getType()) {
                        case CHESTPLATE: {
                            if (!NBTTags.has(chest, "thirdperson_lefthand", 10)) {
                                translation.z = 0.5f;
                                scale.x = 0.5f;
                                scale.y = 0.5f;
                                scale.z = 0.5f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, chest.getCompoundOrEmpty("thirdperson_lefthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case LEGGINGS: {
                            if (!NBTTags.has(legs, "thirdperson_lefthand", 10)) {
                                translation.x = -0.15f;
                                translation.y = 0.35f;
                                translation.z = 0.5f;
                                scale.x = 0.65f;
                                scale.y = 0.65f;
                                scale.z = 0.65f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, legs.getCompoundOrEmpty("thirdperson_lefthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case BOOTS: {
                            if (!NBTTags.has(feet, "thirdperson_lefthand", 10)) {
                                rotation.x = 90.0f;
                                rotation.y = 180.0f;
                                translation.x = 1.15f;
                                translation.y = 0.5f;
                                translation.z = 0.5f;
                                scale.x = 0.65f;
                                scale.y = 0.65f;
                                scale.z = 0.65f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, feet.getCompoundOrEmpty("thirdperson_lefthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        default: {
                            if (!NBTTags.has(head, "thirdperson_lefthand", 10)) {
                                rotation.y = 180.0f;
                                translation.x = 1.0f;
                                translation.y = -0.375f;
                                translation.z = 0.5f;
                                scale.x = 0.5f;
                                scale.y = 0.5f;
                                scale.z = 0.5f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, head.getCompoundOrEmpty("thirdperson_lefthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                    }
                    break;
                }
                case THIRD_PERSON_RIGHT_HAND: {
                    switch(getType()) {
                        case CHESTPLATE: {
                            if (!NBTTags.has(chest, "thirdperson_righthand", 10)) {
                                translation.x = 0.5f;
                                translation.z = 0.5f;
                                scale.x = 0.5f;
                                scale.y = 0.5f;
                                scale.z = 0.5f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, chest.getCompoundOrEmpty("thirdperson_righthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case LEGGINGS: {
                            if (!NBTTags.has(legs, "thirdperson_righthand", 10)) {
                                translation.x = 0.5f;
                                translation.y = 0.35f;
                                translation.z = 0.5f;
                                scale.x = 0.65f;
                                scale.y = 0.65f;
                                scale.z = 0.65f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, legs.getCompoundOrEmpty("thirdperson_righthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case BOOTS: {
                            if (!NBTTags.has(feet, "firstperson_righthand", 10)) {
                                rotation.x = 90.0f;
                                rotation.y = 180.0f;
                                translation.x = 0.5f;
                                translation.y = 0.5f;
                                translation.z = 0.5f;
                                scale.x = 0.65f;
                                scale.y = 0.65f;
                                scale.z = 0.65f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, feet.getCompoundOrEmpty("firstperson_righthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        default: {
                            if (!NBTTags.has(head, "thirdperson_righthand", 10)) {
                                rotation.y = 180.0f;
                                translation.x = 0.5f;
                                translation.y = -0.375f;
                                translation.z = 0.5f;
                                scale.x = 0.5f;
                                scale.y = 0.5f;
                                scale.z = 0.5f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, head.getCompoundOrEmpty("thirdperson_righthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                    }
                    break;
                }
                case FIRST_PERSON_LEFT_HAND: {
                    switch(getType()) {
                        case CHESTPLATE: {
                            if (!NBTTags.has(chest, "firstperson_lefthand", 10)) {
                                rotation.y = 280.0f;
                                translation.x = 0.57f;
                                translation.y = 0.1f;
                                translation.z = -0.085f;
                                scale.x = 0.5f;
                                scale.y = 0.5f;
                                scale.z = 0.5f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, chest.getCompoundOrEmpty("firstperson_lefthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case LEGGINGS: {
                            if (!NBTTags.has(legs, "firstperson_lefthand", 10)) {
                                rotation.y = 280.0f;
                                translation.x = 0.65f;
                                translation.y = 0.4f;
                                translation.z = -0.085f;
                                scale.x = 0.5f;
                                scale.y = 0.5f;
                                scale.z = 0.5f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, legs.getCompoundOrEmpty("firstperson_lefthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case BOOTS: {
                            if (!NBTTags.has(feet, "firstperson_lefthand", 10)) {
                                rotation.y = 280.0f;
                                translation.x = 0.72f;
                                translation.y = 0.435f;
                                translation.z = -0.585f;
                                scale.x = 0.85f;
                                scale.y = 0.85f;
                                scale.z = 0.85f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, feet.getCompoundOrEmpty("firstperson_lefthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        default: {
                            if (!NBTTags.has(head, "firstperson_lefthand", 10)) {
                                rotation.y = 280.0f;
                                translation.x = 0.57f;
                                translation.y = -0.225f;
                                translation.z = -0.085f;
                                scale.x = 0.5f;
                                scale.y = 0.5f;
                                scale.z = 0.5f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, head.getCompoundOrEmpty("firstperson_lefthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                    }
                    break;
                }
                case FIRST_PERSON_RIGHT_HAND: {
                    switch(getType()) {
                        case CHESTPLATE: {
                            if (!NBTTags.has(chest, "firstperson_righthand", 10)) {
                                rotation.y = 280.0f;
                                translation.x = 0.85f;
                                translation.y = -0.1f;
                                translation.z = 0.2f;
                                scale.x = 0.6f;
                                scale.y = 0.6f;
                                scale.z = 0.6f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, chest.getCompoundOrEmpty("firstperson_righthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case LEGGINGS: {
                            if (!NBTTags.has(legs, "firstperson_righthand", 10)) {
                                rotation.y = 280.0f;
                                translation.x = 0.95f;
                                translation.y = 0.25f;
                                translation.z = 0.2f;
                                scale.x = 0.6f;
                                scale.y = 0.6f;
                                scale.z = 0.6f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, legs.getCompoundOrEmpty("firstperson_righthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case BOOTS: {
                            if (!NBTTags.has(feet, "firstperson_righthand", 10)) {
                                rotation.y = 280.0f;
                                translation.x = 0.95f;
                                translation.y = 0.4f;
                                translation.z = 0.2f;
                                scale.x = 0.85f;
                                scale.y = 0.85f;
                                scale.z = 0.85f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, feet.getCompoundOrEmpty("firstperson_righthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        default: {
                            if (!NBTTags.has(head, "firstperson_righthand", 10)) {
                                rotation.y = 280.0f;
                                translation.x = 0.85f;
                                translation.y = -0.5f;
                                translation.z = 0.2f;
                                scale.x = 0.6f;
                                scale.y = 0.6f;
                                scale.z = 0.6f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, head.getCompoundOrEmpty("firstperson_righthand"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                    }
                    break;
                }
                case HEAD: {
                    switch(getType()) {
                        case CHESTPLATE: {
                            if (!NBTTags.has(chest, "head", 10)) {
                                rotation.x = 270.0f;
                                translation.x = 0.5f;
                                translation.y = 1.0f;
                                translation.z = 1.65f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, chest.getCompoundOrEmpty("head"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case LEGGINGS: {
                            if (!NBTTags.has(legs, "head", 10)) {
                                rotation.x = 270.0f;
                                translation.x = 0.5f;
                                translation.y = 1.0f;
                                translation.z = 1.0f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, legs.getCompoundOrEmpty("head"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case BOOTS: {
                            if (!NBTTags.has(feet, "head", 10)) {
                                rotation.y = 180.0f;
                                translation.x = 0.5f;
                                translation.y = 0.925f;
                                translation.z = 0.4f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, feet.getCompoundOrEmpty("head"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        default: { break; }
                    }
                    break;
                }
                case GUI: {
                    switch(getType()) {
                        case CHESTPLATE: {
                            if (!NBTTags.has(chest, "gui", 10)) {
                                rotation.x = 30.0f;
                                rotation.y = 45.0f;
                                translation.x = 0.49f;
                                translation.y = -0.41f;
                                scale.x = 0.9f;
                                scale.y = 0.9f;
                                scale.z = 0.9f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, chest.getCompoundOrEmpty("gui"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case LEGGINGS: {
                            if (!NBTTags.has(legs, "gui", 10)) {
                                rotation.x = 30.0f;
                                rotation.y = 45.0f;
                                translation.x = 0.5f;
                                translation.y = 0.05f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, legs.getCompoundOrEmpty("gui"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case BOOTS: {
                            if (!NBTTags.has(feet, "gui", 10)) {
                                rotation.x = 30.0f;
                                rotation.y = 45.0f;
                                translation.x = 0.5f;
                                translation.y = 0.3f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, feet.getCompoundOrEmpty("gui"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        default: {
                            if (!NBTTags.has(head, "gui", 10)) {
                                rotation.x = 30.0f;
                                rotation.y = 45.0f;
                                translation.x = 0.5f;
                                translation.y = -1.0f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, head.getCompoundOrEmpty("gui"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                    }
                    break;
                }
                case GROUND: {
                    switch(getType()) {
                        case CHESTPLATE: {
                            if (!NBTTags.has(chest, "ground", 10)) {
                                translation.x = 0.5f;
                                translation.z = 0.5f;
                                scale.x = 0.5f;
                                scale.y = 0.5f;
                                scale.z = 0.5f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, chest.getCompoundOrEmpty("ground"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case LEGGINGS: {
                            if (!NBTTags.has(legs, "ground", 10)) {
                                translation.x = 0.5f;
                                translation.y = 0.25f;
                                translation.z = 0.5f;
                                scale.x = 0.6f;
                                scale.y = 0.6f;
                                scale.z = 0.6f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, legs.getCompoundOrEmpty("ground"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case BOOTS: {
                            if (!NBTTags.has(feet, "ground", 10)) {
                                translation.x = 0.5f;
                                translation.y = 0.35f;
                                translation.z = 0.5f;
                                scale.x = 0.65f;
                                scale.y = 0.65f;
                                scale.z = 0.65f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, feet.getCompoundOrEmpty("ground"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        default: {
                            if (!NBTTags.has(head, "ground", 10)) {
                                translation.x = 0.5f;
                                translation.y = -0.375f;
                                translation.z = 0.5f;
                                scale.x = 0.5f;
                                scale.y = 0.5f;
                                scale.z = 0.5f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, head.getCompoundOrEmpty("ground"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                    }
                    break;
                }
                case FIXED: {
                    switch(getType()) {
                        case CHESTPLATE: {
                            if (!NBTTags.has(chest, "fixed", 10)) {
                                rotation.y = 180.0f;
                                translation.x = 0.5f;
                                translation.y = -0.65f;
                                translation.z = 0.45f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, chest.getCompoundOrEmpty("fixed"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case LEGGINGS: {
                            if (!NBTTags.has(legs, "fixed", 10)) {
                                rotation.y = 180.0f;
                                translation.x = 0.5f;
                                translation.y = 0.05f;
                                translation.z = 0.475f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, legs.getCompoundOrEmpty("fixed"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        case BOOTS: {
                            if (!NBTTags.has(feet, "fixed", 10)) {
                                rotation.y = 180.0f;
                                translation.x = 0.5f;
                                translation.y = 0.2f;
                                translation.z = 0.475f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, feet.getCompoundOrEmpty("fixed"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                        default: {
                            if (!NBTTags.has(head, "fixed", 10)) {
                                rotation.y = 180.0f;
                                translation.x = 0.5f;
                                translation.y = -0.85f;
                                translation.z = 0.4f;
                                scale.x = 0.75f;
                                scale.y = 0.75f;
                                scale.z = 0.75f;
                            } else {
                                Vector3f[] data = setOptional(rotation, translation, scale, head.getCompoundOrEmpty("fixed"));
                                rotation = data[0];
                                translation = data[1];
                                scale = data[2];
                            }
                            break;
                        }
                    }
                    break;
                }
                default: { break; } // NONE
            }
            cameraData.put(transformType, new ItemTransform(rotation, translation, scale));
        }
    }

    private Vector3f[] setOptional(Vector3f rotation, Vector3f translation, Vector3f scale, CompoundTag compound) {
        if (NBTTags.has(compound, "rotation", 9)) {
            ListTag list = compound.getListOrEmpty("rotation");
            if (!list.isEmpty()) { rotation.x = list.getFloatOr(0, 0.0F); }
            if (list.size() > 1) { rotation.y = list.getFloatOr(1, 0.0F); }
            if (list.size() > 2) { rotation.z = list.getFloatOr(2, 0.0F); }
        }
        if (NBTTags.has(compound, "translation", 9)) {
            ListTag list = compound.getListOrEmpty("translation");
            if (!list.isEmpty()) { translation.x = list.getFloatOr(0, 0.0F); }
            if (list.size() > 1) { translation.y = list.getFloatOr(1, 0.0F); }
            if (list.size() > 2) { translation.z = list.getFloatOr(2, 0.0F); }
        }
        if (NBTTags.has(compound, "scale", 9)) {
            ListTag list = compound.getListOrEmpty("scale");
            if (!list.isEmpty()) { scale.x = list.getFloatOr(0, 0.0F); }
            if (list.size() > 1) { scale.y = list.getFloatOr(1, 0.0F); }
            if (list.size() > 2) { scale.z = list.getFloatOr(2, 0.0F); }
        }
        return new Vector3f[] { rotation, translation, scale };
    }

    public ItemTransform getOptional(ItemDisplayContext transformType) { return cameraData.get(transformType); }

    @Override
    public String getCustomName() { return nbtData.getStringOr("RegistryName", ""); }

    @Override
    public INbt getCustomNbt() { return new NBTWrapper(nbtData); }

    @Override
    public int getElementType() {
        if (NBTTags.has(nbtData, "ItemType", 1)) { return nbtData.getByteOr("ItemType", (byte) 0); }
        return 3;
    }

    @Override
    public boolean showInCreative() { return !NBTTags.has(nbtData, "ShowInCreative", 1) || nbtData.getBooleanOr("ShowInCreative", false); }

}
