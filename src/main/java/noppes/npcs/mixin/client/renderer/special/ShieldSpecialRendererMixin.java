package noppes.npcs.mixin.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.special.ShieldSpecialRenderer;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.TypedEntityData;
import noppes.npcs.NBTTags;
import noppes.npcs.NoppesUtilServer;
import noppes.npcs.client.model.custom.CustomCube;
import noppes.npcs.controllers.FactionController;
import noppes.npcs.controllers.data.Faction;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.HashMap;

/** Shields with a faction ID or flag texture in their block entity data show that flag on the plate. */
@Mixin(value = ShieldSpecialRenderer.class, priority = 498)
public class ShieldSpecialRendererMixin {

    @Unique private static ModelPart npcs$faction_flag;

    @Inject(at = @At("TAIL"), method = "submit(Lnet/minecraft/core/component/DataComponentMap;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IIZI)V")
    private void npcs$submit(@Nullable DataComponentMap components, PoseStack poseStack, SubmitNodeCollector collector,
                             int lightCoords, int overlayCoords, boolean hasFoil, int outlineColor, CallbackInfo ci) {
        if (components == null) { return; }
        CompoundTag compound = null;
        TypedEntityData<?> blockData = components.get(DataComponents.BLOCK_ENTITY_DATA);
        if (blockData != null) { compound = blockData.copyTagWithoutId(); }
        else {
            CustomData custom = components.get(DataComponents.CUSTOM_DATA);
            if (custom != null) { compound = custom.copyTag().getCompoundOrEmpty("BlockEntityTag"); }
        }
        if (compound == null || compound.isEmpty()) { return; }
        Identifier resource = null;
        if (NBTTags.has(compound, "FlagResource", 8)) { resource = Identifier.parse(NoppesUtilServer.validLocation(compound.getStringOr("FlagResource", ""))); }
        else if (NBTTags.has(compound, "FactionID", 3)) {
            Faction faction = FactionController.instance.getFaction(compound.getIntOr("FactionID", 0));
            if (faction != null) { resource = faction.flag; }
        }
        if (resource == null) { return; }
        if (npcs$faction_flag == null) { npcs$faction_flag = new ModelPart(Collections.singletonList(CustomCube.createShieldFlag()), new HashMap<>()); }
        collector.submitModelPart(npcs$faction_flag, poseStack, RenderTypes.entityCutoutCull(resource), lightCoords, overlayCoords, null);
    }

}
