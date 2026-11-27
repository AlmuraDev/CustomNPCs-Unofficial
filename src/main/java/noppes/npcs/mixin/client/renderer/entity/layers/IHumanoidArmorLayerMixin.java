package noppes.npcs.mixin.client.renderer.entity.layers;

import net.minecraft.client.renderer.entity.ArmorModelSet;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** 26.3 armor layers have a model per armor slot (1.20 had an inner and an outer model). */
@Mixin(value = HumanoidArmorLayer.class, priority = 499)
public interface IHumanoidArmorLayerMixin {

   @Accessor ArmorModelSet<?> getModelSet();

}
