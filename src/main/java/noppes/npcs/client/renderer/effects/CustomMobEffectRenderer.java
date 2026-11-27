package noppes.npcs.client.renderer.effects;

import noppes.npcs.NBTTags;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions;
import noppes.npcs.CustomNpcs;
import noppes.npcs.potions.CustomMobEffect;

import javax.annotation.Nonnull;

public class CustomMobEffectRenderer implements IClientMobEffectExtensions {

    protected final @Nonnull CustomMobEffect effect;
    protected final @Nonnull Minecraft mc;
    protected Identifier resource;
    protected boolean isLoad = false;
    protected boolean visibleInInventory;
    protected boolean visibleInGui;

    public CustomMobEffectRenderer(@Nonnull CustomMobEffect effectIn) {
        mc = Minecraft.getInstance();
        effect = effectIn;
    }

    @Override
    public boolean isVisibleInInventory(MobEffectInstance instance)  {
        if (!isLoad) { load(); }
        return visibleInInventory;
    }

    @Override
    public boolean isVisibleInGui(MobEffectInstance instance) {
        if (!isLoad) { load(); }
        return visibleInGui;
    }

    /** The effect's 256x256 icon drawn into the icon box. */
    private void drawIcon(GuiGraphicsExtractor graphics, int x, int y, int width, int height) {
        graphics.blit(resource, x, y, x + width, y + height, 0.0F, 1.0F, 0.0F, 1.0F);
    }

    @Override
    public boolean extractInventoryIcon(MobEffectInstance effect, net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> screen,
                                        GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        if (!isLoad) { load(); }
        drawIcon(graphics, x, y, width, height);
        return true;
    }

    @Override
    public boolean extractHudIcon(MobEffectInstance effect, net.minecraft.client.gui.Hud hud, GuiGraphicsExtractor graphics, int x, int y, int width, int height, int color) {
        if (!isLoad) { load(); }
        drawIcon(graphics, x, y, width, height);
        return true;
    }

    private void load() {
        if (isLoad) { return; }
        resource = Identifier.fromNamespaceAndPath(CustomNpcs.MODID, "textures/mob_effect/" + effect.getCustomName() + ".png");
        CompoundTag nbtData = effect.getCustomNbt().getMCNBT();
        visibleInInventory = !NBTTags.has(nbtData, "VisibleInInventory", 1) || nbtData.getBooleanOr("VisibleInInventory", false);
        visibleInGui = !NBTTags.has(nbtData, "VisibleInGui", 1) || nbtData.getBooleanOr("VisibleInGui", false);
        isLoad = true;
    }

}

