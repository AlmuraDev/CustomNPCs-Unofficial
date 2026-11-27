package noppes.npcs.mixin.client.gui.screens.inventory;

import noppes.npcs.NBTTags;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Rarity;
import noppes.npcs.CustomNpcs;
import noppes.npcs.client.gui.util.GuiNpcUtil;
import noppes.npcs.shared.client.gui.GuiBasicContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AbstractContainerScreen.class, priority = 498)
public class AbstractContainerScreenMixin {

    @Unique
    private static final Identifier[] NPCS$RARITY_LOCATIONS = new Identifier[] {
            Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "textures/item/rarity/0.png"),
            Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "textures/item/rarity/1.png"),
            Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "textures/item/rarity/2.png"),
            Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "textures/item/rarity/3.png"),
            Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "textures/item/rarity/4.png")
    };

    @Inject(at = {@At("RETURN")}, method = {"getHoveredSlot(DD)Lnet/minecraft/world/inventory/Slot;"}, cancellable = true)
    private void npcs$findSlot(double mouseX, double mouseY, CallbackInfoReturnable<Slot> cir) {
        if ((Object) this instanceof GuiBasicContainer<?> modGui) {
            cir.setReturnValue(modGui.findSlot(mouseX, mouseY, cir.getReturnValue()));
        }
    }

    /**
     * @author BetaZavr
     * @reason Shows the rarity of the item in the inventory slot
     */
    @Inject(method = "extractSlot", at = @At("HEAD"))
    public void npcs$renderSlot(GuiGraphicsExtractor graphics, Slot slotIn, int mouseX, int mouseY, CallbackInfo ci) {
        if (CustomNpcs.ShowRarityItem && slotIn.hasItem()) {
            int type = 0;
            float[] color = null; // [ red, green, blue, alpha ]
            Rarity rarity = slotIn.getItem().getRarity();
            if (rarity != Rarity.COMMON) {
                TextColor textColor = slotIn.getItem().getRarity().getStyleModifier().apply(Style.EMPTY).getColor();
                if (textColor != null) {
                    int c = textColor.getValue();
                    color = new float[]{
                            (float) (c >> 16 & 255) / 255.0F, // red
                            (float) (c >> 8 & 255) / 255.0F, // green
                            (float) (c & 255) / 255.0F, // blue
                            1.0f // alpha
                    };
                }
            }
            if (noppes.npcs.util.Compat.getTag(slotIn.getItem()) != null && NBTTags.has(noppes.npcs.util.Compat.getTag(slotIn.getItem()), "RarityShow", 10)) {
                CompoundTag nbt = noppes.npcs.util.Compat.getTag(slotIn.getItem()).getCompoundOrEmpty("RarityShow");
                if (NBTTags.has(nbt, "color", 3) || NBTTags.has(nbt, "color", 4) ||
                        NBTTags.has(nbt, "color", 8)) {
                    int c;
                    if (NBTTags.has(nbt, "color", 4)) {
                        c = (int) nbt.getLongOr("color", 0L);
                        color = new float[] {
                                (float)(c >> 16 & 255) / 255.0F,
                                (float)(c >> 8 & 255) / 255.0F,
                                (float)(c & 255) / 255.0F,
                                (float)(c >> 24 & 255) / 255.0F
                        };
                    }
                    else {
                        c = -1;
                        if (NBTTags.has(nbt, "color", 3)) { c = nbt.getIntOr("color", 0); }
                        else if (NBTTags.has(nbt, "color", 4)) { c = (int) nbt.getLongOr("color", 0L); }
                        else {
                            try { c = Integer.getInteger(nbt.getStringOr("color", "")); } catch (Exception ignored) { }
                        }
                        color = new float[] {
                                (float)(c >> 16 & 255) / 255.0F,
                                (float)(c >> 8 & 255) / 255.0F,
                                (float)(c & 255) / 255.0F,
                                1.0f
                        };
                    }
                }
                else if (NBTTags.has(nbt, "rarity", 8)) {
                    String name = nbt.getStringOr("rarity", "");
                    for (Rarity r : Rarity.values()) {
                        if (r != Rarity.COMMON && r.name().equalsIgnoreCase(name)) {
                            TextColor textColor = r.getStyleModifier().apply(Style.EMPTY).getColor();
                            if (textColor != null) {
                                int c = textColor.getValue();
                                color = new float[]{
                                        (float) (c >> 16 & 255) / 255.0F, // red
                                        (float) (c >> 8 & 255) / 255.0F, // green
                                        (float) (c & 255) / 255.0F, // blue
                                        1.0f // alpha
                                };
                            }
                            break;
                        }
                    }
                }
                if (NBTTags.has(nbt, "type", 3)) { type = nbt.getIntOr("type", 0) % NPCS$RARITY_LOCATIONS.length; }
            }
            if (color != null) {
                com.mojang.blaze3d.vertex.PoseStack matrixStack = noppes.npcs.client.util.GuiPose.of(graphics);
                matrixStack.pushPose();
                // 26.3: GUI pipelines set this state: RenderSystem.enableBlend();
                matrixStack.translate(slotIn.x, slotIn.y, 1.0F);
                matrixStack.scale(0.0625f, 0.0625f, 0.0625f);
                noppes.npcs.client.util.GuiDraw.setColor(color[0], color[1], color[2], color[3]);
                GuiNpcUtil.drawTexturedModalRect(graphics, NPCS$RARITY_LOCATIONS[type], 0, 0, 256, 256, 256.0f);
                // 26.3: GUI pipelines set this state: RenderSystem.disableBlend();
                noppes.npcs.client.util.GuiDraw.setColor(1.0f, 1.0f, 1.0f, 1.0f);
                matrixStack.popPose();
            }
        }
    }

}
